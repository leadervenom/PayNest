package com.paynest.paynest.withdrawal.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.util.Money;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.notification.service.NotificationService;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.service.WalletService;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.Withdrawal;

@Service
public class WithdrawalServiceImpl implements WithdrawalService {
	private final WalletService walletService;
	private final BankAccountService bankAccountService;
	private final AuditService auditService;
	private final NotificationService notificationService;
	private final PaymentGateway paymentGateway;
	private final List<Withdrawal> withdrawals = new ArrayList<>();
	private long nextId;
	private long nextNumber;

	public WithdrawalServiceImpl(WalletService walletService, BankAccountService bankAccountService,
			AuditService auditService, NotificationService notificationService, PaymentGateway paymentGateway) {
		this.walletService = walletService;
		this.bankAccountService = bankAccountService;
		this.auditService = auditService;
		this.notificationService = notificationService;
		this.paymentGateway = paymentGateway;
		for (Withdrawal withdrawal : DemoData.WITHDRAWALS) {
			withdrawals.add(copy(withdrawal));
		}
		nextId = withdrawals.stream().mapToLong(Withdrawal::getId).max().orElse(0L) + 1;
		nextNumber = withdrawals.stream().map(Withdrawal::getWithdrawalNo)
				.mapToLong(number -> Long.parseLong(number.substring("PN-WD-".length())))
				.max().orElse(0L) + 1;
	}

	@Override
	public synchronized Withdrawal request(Long userId, Long bankAccountId, BigDecimal amount) {
		BankAccount account = bankAccountService.findByIdForUser(userId, bankAccountId)
				.orElseThrow(() -> new IllegalArgumentException("Choose one of your saved bank accounts."));
		Wallet wallet = walletService.findWallet(userId)
				.orElseThrow(() -> new IllegalStateException("No wallet found for this account."));
		if (!wallet.isActive()) {
			throw new IllegalStateException("Your wallet must be active to withdraw.");
		}
		String number = String.format(Locale.ROOT, "PN-WD-%06d", nextNumber);
		walletService.debit(userId, amount, "WITHDRAWAL", number);
		nextNumber++;
		Withdrawal withdrawal = new Withdrawal(nextId++, number, wallet.getId(), bankAccountId, amount, "PENDING",
				null, null, LocalDateTime.now(), null, null);
		withdrawals.add(withdrawal);
		String details = Money.format(amount) + " to " + account.getBankName() + " " + account.getMaskedAccountNo();
		auditService.log(userId, "WITHDRAWAL_REQUESTED", "WITHDRAWAL", number, details);
		notificationService.notify(userId, "WITHDRAWAL", "Withdrawal requested",
				details + " is waiting to be processed.", "/withdrawals/" + number);
		return withdrawal;
	}

	@Override
	public synchronized Optional<Withdrawal> findByNoForUser(Long userId, String withdrawalNo) {
		Optional<Wallet> wallet = walletService.findWallet(userId);
		if (wallet.isEmpty()) {
			return Optional.empty();
		}
		return withdrawals.stream().filter(w -> Objects.equals(w.getWalletId(), wallet.get().getId())
				&& Objects.equals(w.getWithdrawalNo(), withdrawalNo)).findFirst();
	}

	@Override
	public synchronized List<Withdrawal> findByUser(Long userId, String status, String query) {
		Optional<Wallet> wallet = walletService.findWallet(userId);
		if (wallet.isEmpty()) {
			return List.of();
		}
		String normalizedQuery = query == null || query.isBlank() ? null : query.trim().toLowerCase(Locale.ROOT);
		return withdrawals.stream()
				.filter(w -> Objects.equals(w.getWalletId(), wallet.get().getId()))
				.filter(w -> status == null || status.isBlank() || w.getStatus().equalsIgnoreCase(status))
				.filter(w -> normalizedQuery == null
						|| w.getWithdrawalNo().toLowerCase(Locale.ROOT).contains(normalizedQuery))
				.sorted(Comparator.comparing(Withdrawal::getRequestedAt).reversed()
						.thenComparing(Withdrawal::getId, Comparator.reverseOrder()))
				.toList();
	}

	@Override
	public synchronized List<Withdrawal> findOpen() {
		return withdrawals.stream()
				.filter(w -> "PENDING".equals(w.getStatus()) || "PROCESSING".equals(w.getStatus()))
				.sorted(Comparator.comparing(Withdrawal::getRequestedAt)
						.thenComparing(Withdrawal::getId))
				.toList();
	}

	@Override
	public synchronized List<Withdrawal> findFailed() {
		return withdrawals.stream()
				.filter(w -> "FAILED".equals(w.getStatus()))
				.sorted(Comparator.comparing(Withdrawal::getRequestedAt).reversed()
						.thenComparing(Withdrawal::getId, Comparator.reverseOrder()))
				.toList();
	}

	@Override
	public synchronized Optional<Withdrawal> findByNo(String withdrawalNo) {
		return withdrawals.stream().filter(w -> Objects.equals(w.getWithdrawalNo(), withdrawalNo)).findFirst();
	}

	@Override
	public synchronized Withdrawal startProcessing(Long officerId, String no) {
		Withdrawal withdrawal = findOrThrow(no);
		if (!"PENDING".equals(withdrawal.getStatus())) {
			throw new IllegalStateException("Only a pending withdrawal can be started.");
		}
		Long customerUserId = customerUserId(withdrawal);
		withdrawal.setStatus("PROCESSING");
		String money = Money.format(withdrawal.getAmount());
		auditService.log(officerId, "WITHDRAWAL_PROCESSING", "WITHDRAWAL", no, money);
		notificationService.notify(customerUserId, "WITHDRAWAL", "Withdrawal being processed",
				money + " (" + no + ") is being processed.", "/withdrawals/" + no);
		return withdrawal;
	}

	@Override
	public synchronized Withdrawal complete(Long officerId, String no) {
		Withdrawal withdrawal = findOrThrow(no);
		if (!"PROCESSING".equals(withdrawal.getStatus())) {
			throw new IllegalStateException("Only a withdrawal that is being processed can be completed.");
		}
		Long customerUserId = customerUserId(withdrawal);
		String gatewayRef = paymentGateway.send(withdrawal);
		LocalDateTime processedAt = LocalDateTime.now();
		withdrawal.setGatewayRef(gatewayRef);
		withdrawal.setStatus("COMPLETED");
		withdrawal.setProcessedBy(officerId);
		withdrawal.setProcessedAt(processedAt);
		String money = Money.format(withdrawal.getAmount());
		auditService.log(officerId, "WITHDRAWAL_COMPLETED", "WITHDRAWAL", no,
				money + ", bank reference " + gatewayRef);
		notificationService.notify(customerUserId, "WITHDRAWAL", "Withdrawal completed",
				money + " (" + no + ") was sent to your bank account.", "/withdrawals/" + no);
		return withdrawal;
	}

	@Override
	public synchronized Withdrawal fail(Long officerId, String no, String reason) {
		Withdrawal withdrawal = findOrThrow(no);
		if (!"PROCESSING".equals(withdrawal.getStatus())) {
			throw new IllegalStateException("Only a withdrawal that is being processed can be marked failed.");
		}
		String trimmedReason = reason == null ? "" : reason.trim();
		if (trimmedReason.isBlank()) {
			throw new IllegalArgumentException("Enter a reason for the failure.");
		}
		if (trimmedReason.length() > 200) {
			throw new IllegalArgumentException("The reason must be 200 characters or fewer.");
		}
		Long customerUserId = customerUserId(withdrawal);
		walletService.credit(customerUserId, withdrawal.getAmount(), "WITHDRAWAL", no);
		LocalDateTime processedAt = LocalDateTime.now();
		withdrawal.setStatus("FAILED");
		withdrawal.setFailureReason(trimmedReason);
		withdrawal.setProcessedBy(officerId);
		withdrawal.setProcessedAt(processedAt);
		String money = Money.format(withdrawal.getAmount());
		auditService.log(officerId, "WITHDRAWAL_FAILED", "WITHDRAWAL", no,
				money + " returned to wallet. Reason: " + trimmedReason);
		notificationService.notify(customerUserId, "WITHDRAWAL", "Withdrawal failed",
				money + " was returned to your wallet. Reason: " + trimmedReason, "/withdrawals/" + no);
		return withdrawal;
	}

	private Withdrawal findOrThrow(String no) {
		return findByNo(no).orElseThrow(() -> new IllegalArgumentException("Withdrawal not found."));
	}

	private Long customerUserId(Withdrawal withdrawal) {
		return walletService.findWalletById(withdrawal.getWalletId())
				.map(Wallet::getUserId)
				.orElseThrow(() -> new IllegalArgumentException("Withdrawal not found."));
	}

	private Withdrawal copy(Withdrawal w) {
		return new Withdrawal(w.getId(), w.getWithdrawalNo(), w.getWalletId(), w.getBankAccountId(), w.getAmount(),
				w.getStatus(), w.getGatewayRef(), w.getFailureReason(), w.getRequestedAt(), w.getProcessedBy(),
				w.getProcessedAt());
	}
}
