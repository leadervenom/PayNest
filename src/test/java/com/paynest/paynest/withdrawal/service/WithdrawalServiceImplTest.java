package com.paynest.paynest.withdrawal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.util.Money;
import com.paynest.paynest.compliance.model.AuditEntry;
import com.paynest.paynest.compliance.service.AuditServiceImpl;
import com.paynest.paynest.notification.service.NotificationServiceImpl;
import com.paynest.paynest.notification.model.Notification;
import com.paynest.paynest.wallet.service.WalletServiceImpl;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.BankAccountForm;
import com.paynest.paynest.withdrawal.model.Withdrawal;

class WithdrawalServiceImplTest {
	private WalletServiceImpl walletService;
	private BankAccountServiceImpl bankAccountService;
	private AuditServiceImpl auditService;
	private NotificationServiceImpl notificationService;
	private WithdrawalServiceImpl withdrawalService;

	@BeforeEach
	void setUp() {
		walletService = new WalletServiceImpl();
		bankAccountService = new BankAccountServiceImpl();
		auditService = new AuditServiceImpl();
		notificationService = new NotificationServiceImpl();
		withdrawalService = new WithdrawalServiceImpl(walletService, bankAccountService, auditService,
				notificationService, new MockPaymentGateway());
	}

	@Test
	void seededWithdrawalsMatchTheLedger() {
		Withdrawal completed = withdrawalService.findByNoForUser(DemoData.AMINAH_ID, "PN-WD-000040").orElseThrow();
		Withdrawal failed = withdrawalService.findByNoForUser(DemoData.AMINAH_ID, "PN-WD-000041").orElseThrow();
		assertEquals("COMPLETED", completed.getStatus());
		assertEquals(Money.of("100.00"), completed.getAmount());
		assertEquals("FAILED", failed.getStatus());
		assertEquals(Money.of("300.00"), failed.getAmount());
	}

	@Test
	void requestDebitsWalletAndCreatesPendingWithdrawal() {
		Withdrawal withdrawal = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("300.00"));
		assertEquals("PN-WD-000042", withdrawal.getWithdrawalNo());
		assertEquals("PENDING", withdrawal.getStatus());
		assertEquals(Money.of("950.00"), walletService.getBalance(DemoData.AMINAH_ID));
	}

	@Test
	void numbersIncrease() {
		assertEquals("PN-WD-000042", withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00")).getWithdrawalNo());
		assertEquals("PN-WD-000043", withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00")).getWithdrawalNo());
	}

	@Test
	void amountAboveBalanceIsRejected() {
		assertThrows(IllegalStateException.class,
				() -> withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("1250.01")));
		assertEquals(Money.of("1250.00"), walletService.getBalance(DemoData.AMINAH_ID));
		assertFalse(withdrawalService.findByNoForUser(DemoData.AMINAH_ID, "PN-WD-000042").isPresent());
	}

	@Test
	void inactiveWalletCannotWithdraw() {
		BankAccountForm form = new BankAccountForm();
		form.setBankName("Maybank");
		form.setAccountNo("1234567890");
		form.setHolderName("Daniel Tan Wei Ming");
		BankAccount account = bankAccountService.add(DemoData.DANIEL_ID, form);
		assertThrows(IllegalStateException.class,
				() -> withdrawalService.request(DemoData.DANIEL_ID, account.getId(), Money.of("10.00")));
	}

	@Test
	void cannotUseSomeoneElsesBankAccount() {
		assertThrows(IllegalArgumentException.class,
				() -> withdrawalService.request(DemoData.AMINAH_ID, 3L, Money.of("10.00")));
	}

	@Test
	void customerSeesOnlyOwnWithdrawals() {
		assertFalse(withdrawalService.findByNoForUser(DemoData.DANIEL_ID, "PN-WD-000040").isPresent());
	}

	@Test
	void requestWritesAuditAndNotification() {
		long before = notificationService.countUnread(DemoData.AMINAH_ID);
		Withdrawal withdrawal = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("20.00"));
		List<AuditEntry> entries = auditService.findAll();
		AuditEntry entry = entries.stream().filter(e -> "WITHDRAWAL_REQUESTED".equals(e.getAction())).findFirst().orElseThrow();
		assertEquals(withdrawal.getWithdrawalNo(), entry.getEntityId());
		assertEquals(true, entry.getDetails().contains("****5678"));
		assertEquals(false, entry.getDetails().contains("1122334455678"));
		assertEquals(before + 1, notificationService.countUnread(DemoData.AMINAH_ID));
	}

	@Test
	void historyListsNewestFirst() {
		List<Withdrawal> history = withdrawalService.findByUser(DemoData.AMINAH_ID, "", "");
		assertEquals("PN-WD-000041", history.get(0).getWithdrawalNo());
		assertEquals("PN-WD-000040", history.get(1).getWithdrawalNo());
	}

	@Test
	void newRequestAppearsFirstInHistory() {
		withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		List<Withdrawal> history = withdrawalService.findByUser(DemoData.AMINAH_ID, "", "");
		assertEquals(3, history.size());
		assertEquals("PN-WD-000042", history.get(0).getWithdrawalNo());
	}

	@Test
	void historyShowsOnlyOwnWithdrawals() {
		assertEquals(List.of(), withdrawalService.findByUser(DemoData.DANIEL_ID, "", ""));
	}

	@Test
	void historyFiltersByStatus() {
		List<Withdrawal> failed = withdrawalService.findByUser(DemoData.AMINAH_ID, "FAILED", "");
		assertEquals(1, failed.size());
		assertEquals("PN-WD-000041", failed.get(0).getWithdrawalNo());
		assertEquals(2, withdrawalService.findByUser(DemoData.AMINAH_ID, "", "").size());
	}

	@Test
	void historySearchMatchesReferenceIgnoringCase() {
		assertEquals("PN-WD-000040",
				withdrawalService.findByUser(DemoData.AMINAH_ID, "", "000040").get(0).getWithdrawalNo());
		assertEquals("PN-WD-000041",
				withdrawalService.findByUser(DemoData.AMINAH_ID, "", "pn-wd-000041").get(0).getWithdrawalNo());
		assertEquals(List.of(), withdrawalService.findByUser(DemoData.AMINAH_ID, "", "zzz"));
	}

	@Test
	void startProcessingMovesPendingToProcessing() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		Withdrawal processing = withdrawalService.startProcessing(DemoData.FARID_ID, requested.getWithdrawalNo());
		assertEquals("PROCESSING", processing.getStatus());
		assertEquals("WITHDRAWAL_PROCESSING", auditService.findAll().stream()
				.filter(entry -> requested.getWithdrawalNo().equals(entry.getEntityId()))
				.findFirst().orElseThrow().getAction());
	}

	@Test
	void completeSetsGatewayReferenceAndKeepsBalance() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		withdrawalService.startProcessing(DemoData.FARID_ID, requested.getWithdrawalNo());
		Withdrawal completed = withdrawalService.complete(DemoData.FARID_ID, requested.getWithdrawalNo());
		assertEquals("COMPLETED", completed.getStatus());
		assertEquals("GW-MBB-000042", completed.getGatewayRef());
		assertEquals(0, walletService.getBalance(DemoData.AMINAH_ID).compareTo(new BigDecimal("1240.00")));
	}

	@Test
	void failReturnsMoneyToWallet() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		withdrawalService.startProcessing(DemoData.FARID_ID, requested.getWithdrawalNo());
		Withdrawal failed = withdrawalService.fail(DemoData.FARID_ID, requested.getWithdrawalNo(), "Bank rejected transfer");
		assertEquals("FAILED", failed.getStatus());
		assertEquals("Bank rejected transfer", failed.getFailureReason());
		assertEquals(0, walletService.getBalance(DemoData.AMINAH_ID).compareTo(new BigDecimal("1250.00")));
		Notification newest = notificationService.findForUser(DemoData.AMINAH_ID).get(0);
		assertEquals("/withdrawals/PN-WD-000042", newest.getLinkUrl());
	}

	@Test
	void failNeedsReasonAndChangesNothing() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		withdrawalService.startProcessing(DemoData.FARID_ID, requested.getWithdrawalNo());
		assertThrows(IllegalArgumentException.class,
				() -> withdrawalService.fail(DemoData.FARID_ID, requested.getWithdrawalNo(), "   "));
		assertEquals("PROCESSING", requested.getStatus());
		assertEquals(0, walletService.getBalance(DemoData.AMINAH_ID).compareTo(new BigDecimal("1240.00")));
	}

	@Test
	void cannotCompleteAPendingWithdrawal() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		assertThrows(IllegalStateException.class,
				() -> withdrawalService.complete(DemoData.FARID_ID, requested.getWithdrawalNo()));
	}

	@Test
	void cannotFailTwice() {
		Withdrawal requested = withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		withdrawalService.startProcessing(DemoData.FARID_ID, requested.getWithdrawalNo());
		withdrawalService.fail(DemoData.FARID_ID, requested.getWithdrawalNo(), "Bank rejected transfer");
		assertEquals(0, walletService.getBalance(DemoData.AMINAH_ID).compareTo(new BigDecimal("1250.00")));
		assertThrows(IllegalStateException.class,
				() -> withdrawalService.fail(DemoData.FARID_ID, requested.getWithdrawalNo(), "Repeated failure"));
		assertEquals(0, walletService.getBalance(DemoData.AMINAH_ID).compareTo(new BigDecimal("1250.00")));
	}

	@Test
	void officerListsPendingAndFailed() {
		assertEquals(List.of(), withdrawalService.findOpen());
		assertEquals("PN-WD-000041", withdrawalService.findFailed().get(0).getWithdrawalNo());
		withdrawalService.request(DemoData.AMINAH_ID, 1L, Money.of("10.00"));
		assertEquals(1, withdrawalService.findOpen().size());
	}
}
