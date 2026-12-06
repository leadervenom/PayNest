package com.paynest.paynest.payout.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.util.Mask;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.notification.service.NotificationService;
import com.paynest.paynest.payout.model.Payout;
import com.paynest.paynest.payout.model.Payout.Channel;
import com.paynest.paynest.payout.model.Payout.Policy;
import com.paynest.paynest.payout.model.Payout.Status;
import com.paynest.paynest.payout.model.Payout.Type;
import com.paynest.paynest.payout.model.PayoutForm;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.service.WalletService;

@Service
public class PayoutServiceImpl implements PayoutService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kuala_Lumpur");

    private final WalletService wallets;
    private final NotificationService notifications;
    private final AuditService audit;
    private final BigDecimal walletLimit;
    private final List<Policy> policies = List.of(
            policy("PN-POL-000001", DemoData.AMINAH_ID),
            policy("PN-POL-000002", DemoData.DANIEL_ID));
    private final Map<String, Payout> payouts = new LinkedHashMap<>();
    private long nextNumber = 126;

    public PayoutServiceImpl(WalletService wallets, NotificationService notifications, AuditService audit,
            @Value("${paynest.wallet.max-balance}") BigDecimal walletLimit) {
        this.wallets = wallets;
        this.notifications = notifications;
        this.audit = audit;
        this.walletLimit = walletLimit;

        seedCredit("PN-PO-000118", Type.CASHBACK);
        seedCredit(DemoData.GOLDEN_PAYOUT_NO, Type.CLAIM);
        seedPending("PN-PO-000124", policies.get(0), Type.SURRENDER, "4000.00", DemoData.FARID_ID);
        seedPending("PN-PO-000125", policies.get(1), Type.REFUND, "275.00", DemoData.SARA_ID);
    }

    private static Policy policy(String number, Long userId) {
        var user = DemoData.findUserById(userId).orElseThrow();
        return new Policy(number, userId, user.getFullName(), Mask.nric(user.getNric()));
    }

    private void seedCredit(String no, Type type) {
        var tx = DemoData.WALLET_TRANSACTIONS.stream()
                .filter(entry -> no.equals(entry.getReferenceId())).findFirst().orElseThrow();
        payouts.put(no, new Payout(no, policies.get(0), type, tx.getAmount(), Channel.WALLET, "",
                Status.CREDITED, DemoData.FARID_ID, tx.getCreatedAt().minusHours(1),
                DemoData.SARA_ID, tx.getCreatedAt(), tx.getTxNo(), null));
    }

    private void seedPending(String no, Policy policy, Type type, String amount, Long makerId) {
        payouts.put(no, new Payout(no, policy, type, new BigDecimal(amount), Channel.WALLET, "",
                Status.PENDING_APPROVAL, makerId, now().minusHours(2), null, null, null, null));
    }

    @Override
    public Optional<Policy> findPolicy(String number) {
        return policies.stream().filter(policy -> policy.number().equalsIgnoreCase(number == null ? "" : number.strip()))
                .findFirst();
    }

    @Override
    public synchronized List<Payout> findAll() {
        return payouts.values().stream()
                .sorted(Comparator.comparing(Payout::createdAt).thenComparing(Payout::no).reversed()).toList();
    }

    @Override
    public synchronized Payout find(String no) {
        return Optional.ofNullable(payouts.get(no)).orElseThrow(() -> new NotFoundException("Payout " + no));
    }

    @Override
    public Payout findForCustomer(String no, Long customerId) {
        Payout payout = find(no);
        if (!payout.policy().customerId().equals(customerId)) {
            throw new NotFoundException("Payout " + no);
        }
        return payout;
    }

    @Override
    public synchronized Payout save(String no, Long makerId, PayoutForm form) {
        Policy policy = findPolicy(form.policyNumber())
                .orElseThrow(() -> new IllegalArgumentException("Enter a valid policy number."));
        LocalDateTime createdAt = now();
        boolean editing = no != null;
        if (editing) {
            Payout existing = requirePending(no);
            if (!existing.makerId().equals(makerId)) {
                throw new IllegalStateException("Only the maker can edit this payout.");
            }
            createdAt = existing.createdAt();
        } else {
            no = "PN-PO-%06d".formatted(nextNumber++);
        }

        Payout payout = new Payout(no, policy, form.type(), form.amount().setScale(2), form.channel(),
                form.remarks(), Status.PENDING_APPROVAL, makerId, createdAt, null, null, null, null);
        payouts.put(no, payout);
        audit.log(makerId, editing ? "PAYOUT_UPDATED" : "PAYOUT_CREATED", "PAYOUT", no, payout.type().name());
        return payout;
    }

    @Override
    public synchronized Payout decide(String no, Long checkerId, boolean approve, String reason) {
        Payout pending = requirePending(no);
        if (pending.makerId().equals(checkerId)) {
            throw new IllegalStateException("A different officer must review this payout.");
        }
        if (!approve && (reason == null || reason.isBlank() || reason.length() > 500)) {
            throw new IllegalArgumentException("Enter a rejection reason of up to 500 characters.");
        }

        Status status = Status.REJECTED;
        String reference = null;
        if (approve) {
            // The in-memory wallet service uses this monitor for ledger updates and activation.
            synchronized (wallets) {
                boolean bank = pending.channel() == Channel.BANK || exceedsWalletLimit(pending);
                status = bank ? Status.SENT_TO_BANK : Status.CREDITED;
                reference = bank ? "BANK-" + no
                        : wallets.credit(pending.policy().customerId(), pending.amount(), "PAYOUT", no);
            }
        }

        Payout result = new Payout(no, pending.policy(), pending.type(), pending.amount(), pending.channel(),
                pending.remarks(), status, pending.makerId(), pending.createdAt(), checkerId,
                now(), reference, approve ? null : reason.strip());
        payouts.put(no, result);
        audit.log(checkerId, approve ? "PAYOUT_APPROVED" : "PAYOUT_REJECTED", "PAYOUT", no, status.name());
        String message = switch (status) {
            case CREDITED -> "Payout " + no + " was credited to your wallet. If activation is pending, the funds are held.";
            case SENT_TO_BANK -> "Payout " + no + " was routed to a simulated bank transfer.";
            case REJECTED -> "Payout " + no + " was rejected.";
            default -> throw new IllegalStateException("Unexpected payout decision.");
        };
        notifications.notify(pending.policy().customerId(), "PAYOUT", "Payout update", message, "/payouts/" + no);
        return result;
    }

    private boolean exceedsWalletLimit(Payout payout) {
        Long customerId = payout.policy().customerId();
        BigDecimal held = wallets.findWallet(customerId).map(Wallet::getHeldBalance).orElse(BigDecimal.ZERO);
        return wallets.getBalance(customerId).add(held).add(payout.amount()).compareTo(walletLimit) > 0;
    }

    private Payout requirePending(String no) {
        Payout payout = find(no);
        if (payout.status() != Status.PENDING_APPROVAL) {
            throw new IllegalStateException("This payout has already been reviewed.");
        }
        return payout;
    }

    @Override
    public long failedWithdrawals() {
        return DemoData.WALLETS.stream().flatMap(wallet -> wallets.findTransactions(wallet.getUserId()).stream())
                .filter(tx -> Objects.equals("WITHDRAWAL", tx.getReferenceType())
                        && Objects.equals("REVERSAL", tx.getCategory()))
                .map(tx -> tx.getReferenceId()).distinct().count();
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(BUSINESS_ZONE);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BUSINESS_ZONE);
    }
}
