package com.paynest.paynest.compliance.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.model.BnmReport;
import com.paynest.paynest.compliance.model.DiscrepancyCase;
import com.paynest.paynest.compliance.model.Mismatch;
import com.paynest.paynest.compliance.model.ReconciliationRun;
import com.paynest.paynest.compliance.model.UnclaimedFund;
import com.paynest.paynest.notification.service.NotificationService;
import com.paynest.paynest.payout.model.Payout;
import com.paynest.paynest.payout.service.PayoutService;
import com.paynest.paynest.wallet.model.WalletTransaction;
import com.paynest.paynest.wallet.service.WalletService;

@Service
public class ComplianceServiceImpl implements ComplianceService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kuala_Lumpur");
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final LocalDate DEMO_RUN_DATE = LocalDate.of(2026, 11, 30);

    private final PayoutService payouts;
    private final WalletService wallets;
    private final AuditService audit;
    private final NotificationService notifications;
    private final List<ReconciliationRun> runs = new ArrayList<>();
    private final LinkedHashMap<Long, DiscrepancyCase> cases = new LinkedHashMap<>();
    private final Map<Long, UnclaimedFund> funds = new LinkedHashMap<>();
    private long nextCaseId = 1;

    public ComplianceServiceImpl(PayoutService payouts, WalletService wallets, AuditService audit,
            NotificationService notifications) {
        this.payouts = payouts;
        this.wallets = wallets;
        this.audit = audit;
        this.notifications = notifications;
        runs.add(reconcile(1, DEMO_RUN_DATE.atTime(17, 0)));
        addFund(1, DemoData.DANIEL_ID, "PN-UF-000001", "150.00", LocalDate.of(2026, 7, 10));
        addFund(2, DemoData.AMINAH_ID, "PN-UF-000002", "240.00", LocalDate.of(2026, 10, 5));
        addFund(3, DemoData.DANIEL_ID, "PN-UF-000003", "85.50", LocalDate.of(2026, 11, 26));
    }

    private void addFund(long id, Long customerId, String reference, String amount, LocalDate since) {
        String name = DemoData.findUserById(customerId).orElseThrow().getFullName();
        funds.put(id, new UnclaimedFund(id, customerId, name, reference, new BigDecimal(amount), since, null));
    }

    @Override
    public synchronized List<ReconciliationRun> runs() {
        return List.copyOf(runs.reversed());
    }

    @Override
    public synchronized ReconciliationRun run(long id) {
        return runs.stream().filter(run -> run.id() == id).findFirst()
                .orElseThrow(() -> new NotFoundException("Reconciliation run " + id));
    }

    @Override
    public synchronized ReconciliationRun runToday(Long actorId) {
        ReconciliationRun run = reconcile(runs.size() + 1L, now());
        runs.add(run);
        audit.log(actorId, "RECONCILIATION_RUN", "RECONCILIATION", Long.toString(run.id()),
                run.mismatches().size() + " mismatches");
        return run;
    }

    private ReconciliationRun reconcile(long id, LocalDateTime cutoff) {
        Snapshot snapshot = snapshot();
        Map<SettlementKey, BigDecimal> expected = new LinkedHashMap<>();
        snapshot.payouts().stream().filter(p -> p.status() == Payout.Status.CREDITED)
                .filter(p -> !p.decidedAt().isAfter(cutoff))
                .forEach(p -> expected.put(new SettlementKey(p.no(), p.policy().customerId()), p.amount()));

        // The demo clearing register includes a legacy credit that is missing from the wallet ledger.
        if (!LocalDate.of(2026, 11, 21).isAfter(cutoff.toLocalDate())) {
            expected.put(new SettlementKey("PN-PO-000122", DemoData.DANIEL_ID), new BigDecimal("320.00"));
        }

        Map<SettlementKey, BigDecimal> actual = new LinkedHashMap<>();
        List<LedgerEntry> credits = snapshot.ledger().stream()
                .filter(entry -> !entry.transaction().getCreatedAt().isAfter(cutoff))
                .filter(entry -> entry.transaction().isCredit() && "PAYOUT".equals(entry.transaction().getReferenceType()))
                .toList();
        for (LedgerEntry entry : credits) {
            WalletTransaction tx = entry.transaction();
            actual.merge(new SettlementKey(tx.getReferenceId(), entry.customerId()), tx.getAmount(), BigDecimal::add);
        }

        var keys = new LinkedHashSet<>(expected.keySet());
        keys.addAll(actual.keySet());
        List<Mismatch> mismatches = new ArrayList<>();
        for (SettlementKey key : keys) {
            BigDecimal expectedAmount = expected.getOrDefault(key, ZERO);
            BigDecimal actualAmount = actual.getOrDefault(key, ZERO);
            if (expectedAmount.compareTo(actualAmount) != 0) {
                String issue = !actual.containsKey(key) ? "Missing wallet credit"
                        : !expected.containsKey(key) ? "Unexpected wallet credit" : "Amount differs";
                mismatches.add(new Mismatch(key.payoutNo(), expectedAmount, actualAmount,
                        issue + " (customer " + key.customerId() + ")"));
            }
        }
        return new ReconciliationRun(id, cutoff, credits.size(), expected.size(),
                sum(expected.values()), sum(actual.values()), List.copyOf(mismatches));
    }

    @Override
    public synchronized List<DiscrepancyCase> cases() {
        return List.copyOf(cases.sequencedValues().reversed());
    }

    @Override
    public synchronized DiscrepancyCase findCase(long id) {
        DiscrepancyCase record = cases.get(id);
        if (record == null) throw new NotFoundException("Discrepancy case " + id);
        return record;
    }

    @Override
    public synchronized DiscrepancyCase createCase(long runId, String payoutNo, String description, Long actorId) {
        ReconciliationRun run = run(runId);
        if (run.mismatches().stream().noneMatch(m -> m.payoutNo().equals(payoutNo))) {
            throw new IllegalArgumentException("Select a discrepancy from this reconciliation run.");
        }
        if (cases.values().stream().anyMatch(c -> c.runId() == runId && c.payoutNo().equals(payoutNo))) {
            throw new IllegalArgumentException("A case already exists for this payout in this run.");
        }
        String text = requiredText(description, "Description");
        long id = nextCaseId++;
        return storeCase(new DiscrepancyCase(id, runId, payoutNo, text, "OPEN", null, now()),
                actorId, "CASE_CREATED");
    }

    @Override
    public synchronized DiscrepancyCase updateCase(long id, String description, String resolution, Long actorId) {
        DiscrepancyCase existing = findCase(id);
        if ("RESOLVED".equals(existing.status())) {
            throw new IllegalArgumentException("This case is already resolved.");
        }
        String text = requiredText(description, "Description");
        boolean resolving = resolution != null;
        String outcome = resolving ? requiredText(resolution, "Resolution") : null;
        return storeCase(new DiscrepancyCase(id, existing.runId(), existing.payoutNo(), text,
                resolving ? "RESOLVED" : "OPEN", outcome, now()),
                actorId, resolving ? "CASE_RESOLVED" : "CASE_UPDATED");
    }

    private DiscrepancyCase storeCase(DiscrepancyCase record, Long actorId, String action) {
        cases.put(record.id(), record);
        audit.log(actorId, action, "CASE", Long.toString(record.id()), record.payoutNo());
        return record;
    }

    private String requiredText(String value, String label) {
        if (value == null || value.isBlank() || value.length() > 500) {
            throw new IllegalArgumentException(label + " must contain 1 to 500 characters.");
        }
        return value.strip();
    }

    @Override
    public synchronized List<UnclaimedFund> unclaimed() {
        return List.copyOf(funds.values());
    }

    @Override
    public synchronized void remind(long id, Long actorId) {
        UnclaimedFund fund = funds.get(id);
        if (fund == null) throw new NotFoundException("Unclaimed fund " + id);
        LocalDate date = today();
        if (!fund.isUnclaimedOn(date)) throw new IllegalArgumentException("Funds become unclaimed after 30 days.");
        if (date.equals(fund.lastReminder())) throw new IllegalArgumentException("A reminder was already sent today.");
        notifications.notify(fund.customerId(), "SYSTEM", "Unclaimed funds reminder",
                "Funds under " + fund.reference() + " are awaiting claim. Open your wallet to review your account.",
                "/wallet");
        funds.put(id, new UnclaimedFund(id, fund.customerId(), fund.customerName(), fund.reference(),
                fund.amount(), fund.outstandingSince(), date));
        audit.log(actorId, "UNCLAIMED_REMINDER_SENT", "UNCLAIMED_FUND", fund.reference(), "In-app reminder");
    }

    @Override
    public synchronized BnmReport report(YearMonth month) {
        Snapshot snapshot = snapshot();
        Map<Payout.Type, BigDecimal> totals = new EnumMap<>(Payout.Type.class);
        for (Payout.Type type : Payout.Type.values()) totals.put(type, ZERO);
        snapshot.payouts().stream()
                .filter(p -> p.status() == Payout.Status.CREDITED || p.status() == Payout.Status.SENT_TO_BANK)
                .filter(p -> month.equals(YearMonth.from(p.decidedAt())))
                .forEach(p -> totals.merge(p.type(), p.amount(), BigDecimal::add));

        List<WalletTransaction> transactions = snapshot.ledger().stream().map(LedgerEntry::transaction).toList();
        BigDecimal withdrawals = sum(transactions.stream()
                .filter(tx -> month.equals(YearMonth.from(tx.getCreatedAt())))
                .filter(tx -> !tx.isCredit() && "WITHDRAWAL".equals(tx.getCategory()))
                .map(WalletTransaction::getAmount).toList());
        BigDecimal reversals = sum(transactions.stream()
                .filter(tx -> month.equals(YearMonth.from(tx.getCreatedAt())))
                .filter(tx -> tx.isCredit() && "WITHDRAWAL".equals(tx.getReferenceType())
                        && "REVERSAL".equals(tx.getCategory()))
                .map(WalletTransaction::getAmount).toList());

        LocalDate cutoff = month.atEndOfMonth().isAfter(today()) ? today() : month.atEndOfMonth();
        // Daniel's opening held balance predates the demo ledger.
        BigDecimal opening = cutoff.isBefore(LocalDate.of(2026, 11, 2)) ? ZERO : new BigDecimal("150.00");
        BigDecimal walletFloat = opening.add(sum(transactions.stream()
                .filter(tx -> !tx.getCreatedAt().toLocalDate().isAfter(cutoff))
                .map(tx -> tx.isCredit() ? tx.getAmount() : tx.getAmount().negate()).toList()));
        BigDecimal unclaimed = sum(funds.values().stream().filter(fund -> fund.isUnclaimedOn(cutoff))
                .map(UnclaimedFund::amount).toList());
        return new BnmReport(month, Collections.unmodifiableMap(totals), walletFloat, withdrawals, reversals, unclaimed);
    }

    private Snapshot snapshot() {
        // Follow M3's lock order so approvals cannot split the payout and wallet snapshots.
        synchronized (payouts) {
            synchronized (wallets) {
                List<LedgerEntry> ledger = DemoData.WALLETS.stream()
                        .flatMap(wallet -> wallets.findTransactions(wallet.getUserId()).stream()
                                .map(tx -> new LedgerEntry(wallet.getUserId(), tx)))
                        .toList();
                return new Snapshot(payouts.findAll(), ledger);
            }
        }
    }

    private static BigDecimal sum(Iterable<BigDecimal> values) {
        BigDecimal total = ZERO;
        for (BigDecimal value : values) total = total.add(value);
        return total;
    }

    @Override
    public LocalDate today() {
        return now().toLocalDate();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BUSINESS_ZONE);
    }

    private record SettlementKey(String payoutNo, Long customerId) { }
    private record LedgerEntry(Long customerId, WalletTransaction transaction) { }
    private record Snapshot(List<Payout> payouts, List<LedgerEntry> ledger) { }
}
