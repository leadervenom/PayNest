package com.paynest.paynest.withdrawal.controller;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.service.WalletService;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.Withdrawal;
import com.paynest.paynest.withdrawal.model.WithdrawalForm;
import com.paynest.paynest.withdrawal.service.BankAccountService;
import com.paynest.paynest.withdrawal.service.WithdrawalService;

@Controller
@RequestMapping("/withdrawals")
public class WithdrawalController {
	private static final String PENDING_WITHDRAWAL = "pendingWithdrawal";
	private static final String WITHDRAWAL_TOKEN = "withdrawalToken";

	private final WalletService walletService;
	private final BankAccountService bankAccountService;
	private final WithdrawalService withdrawalService;

	public WithdrawalController(WalletService walletService, BankAccountService bankAccountService,
			WithdrawalService withdrawalService) {
		this.walletService = walletService;
		this.bankAccountService = bankAccountService;
		this.withdrawalService = withdrawalService;
	}

	@GetMapping
	public String history(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@RequestParam(value = "status", defaultValue = "") String status,
			@RequestParam(value = "q", defaultValue = "") String query, Model model) {
		String selectedStatus = status.toUpperCase(Locale.ROOT);
		if (!List.of("PENDING", "PROCESSING", "COMPLETED", "FAILED").contains(selectedStatus)) {
			selectedStatus = "";
		}
		List<Withdrawal> allWithdrawals = withdrawalService.findByUser(me.getId(), "", "");
		List<Withdrawal> withdrawals = withdrawalService.findByUser(me.getId(), selectedStatus, query);
		Map<Long, BankAccount> accountsById = new HashMap<>();
		for (BankAccount account : bankAccountService.findByUser(me.getId())) {
			accountsById.put(account.getId(), account);
		}
		model.addAttribute("withdrawals", withdrawals);
		model.addAttribute("hasWithdrawals", !allWithdrawals.isEmpty());
		model.addAttribute("accountsById", accountsById);
		model.addAttribute("selectedStatus", selectedStatus);
		model.addAttribute("query", query);
		return "withdrawal/history";
	}

	@GetMapping("/new")
	public String newRequest(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
		Wallet wallet = populateRequestModel(me, model);
		List<BankAccount> accounts = bankAccountService.findByUser(me.getId());
		WithdrawalForm form = new WithdrawalForm();
		if (!accounts.isEmpty()) {
			form.setBankAccountId(accounts.get(0).getId());
		}
		model.addAttribute("withdrawalForm", form);
		return "withdrawal/request";
	}

	@PostMapping("/review")
	public String review(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("withdrawalForm") WithdrawalForm form, BindingResult result,
			HttpSession session, Model model, RedirectAttributes ra) {
		Wallet wallet = loadWallet(me);
		if (!wallet.isActive()) {
			ra.addFlashAttribute("error", "Your wallet must be active to withdraw.");
			return "redirect:/withdrawals/new";
		}
		BankAccount account = form.getBankAccountId() == null ? null
				: bankAccountService.findByIdForUser(me.getId(), form.getBankAccountId()).orElse(null);
		if (account == null) {
			result.rejectValue("bankAccountId", "invalid", "Choose one of your saved bank accounts.");
		}
		BigDecimal amount = null;
		if (!result.hasFieldErrors("amount")) {
			try {
				amount = new BigDecimal(form.getAmount());
				if (amount.signum() <= 0) {
					result.rejectValue("amount", "positive", "Enter an amount greater than zero.");
				} else if (amount.compareTo(wallet.getBalance()) > 0) {
					result.rejectValue("amount", "balance", "That is more than your available balance.");
				}
			} catch (NumberFormatException ex) {
				result.rejectValue("amount", "invalid", "Enter an amount like 300 or 300.50.");
			}
		}
		if (result.hasErrors()) {
			populateRequestModel(me, model);
			return "withdrawal/request";
		}
		String token = UUID.randomUUID().toString();
		session.setAttribute(PENDING_WITHDRAWAL, new PendingWithdrawal(me.getId(), account.getId(), amount));
		session.setAttribute(WITHDRAWAL_TOKEN, token);
		model.addAttribute("amount", amount);
		model.addAttribute("account", account);
		model.addAttribute("balance", wallet.getBalance());
		model.addAttribute("remaining", wallet.getBalance().subtract(amount));
		model.addAttribute("token", token);
		return "withdrawal/review";
	}

	@PostMapping("/confirm")
	public String confirm(@RequestParam("token") String token,
			@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, HttpSession session, RedirectAttributes ra) {
		synchronized (session) {
			Object stored = session.getAttribute(PENDING_WITHDRAWAL);
			Object expectedToken = session.getAttribute(WITHDRAWAL_TOKEN);
			session.removeAttribute(PENDING_WITHDRAWAL);
			session.removeAttribute(WITHDRAWAL_TOKEN);
			if (!(stored instanceof PendingWithdrawal)) {
				ra.addFlashAttribute("error", "This review has expired. Please start the withdrawal again.");
				return "redirect:/withdrawals/new";
			}
			PendingWithdrawal pending = (PendingWithdrawal) stored;
			if (!pending.userId().equals(me.getId()) || !token.equals(expectedToken)) {
				ra.addFlashAttribute("error", "This review has expired. Please start the withdrawal again.");
				return "redirect:/withdrawals/new";
			}
			try {
				Withdrawal withdrawal = withdrawalService.request(me.getId(), pending.bankAccountId(), pending.amount());
				ra.addFlashAttribute("success", "Withdrawal " + withdrawal.getWithdrawalNo()
						+ " submitted. An officer will process it shortly.");
				return "redirect:/withdrawals/" + withdrawal.getWithdrawalNo();
			} catch (IllegalStateException | IllegalArgumentException ex) {
				ra.addFlashAttribute("error", ex.getMessage());
				return "redirect:/withdrawals/new";
			}
		}
	}

	@GetMapping("/{no}")
	public String receipt(@PathVariable("no") String no,
			@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
		Withdrawal withdrawal = withdrawalService.findByNoForUser(me.getId(), no)
				.orElseThrow(() -> new NotFoundException("Withdrawal " + no + " not found"));
		model.addAttribute("withdrawal", withdrawal);
		model.addAttribute("account", bankAccountService.findByIdForUser(me.getId(), withdrawal.getBankAccountId())
				.orElse(null));
		return "withdrawal/receipt";
	}

	private Wallet populateRequestModel(CurrentUser me, Model model) {
		Wallet wallet = loadWallet(me);
		model.addAttribute("wallet", wallet);
		model.addAttribute("accounts", bankAccountService.findByUser(me.getId()));
		return wallet;
	}

	private Wallet loadWallet(CurrentUser me) {
		return walletService.findWallet(me.getId())
				.orElseThrow(() -> new NotFoundException("Wallet not found"));
	}

	private record PendingWithdrawal(Long userId, Long bankAccountId, BigDecimal amount) implements Serializable {
		private static final long serialVersionUID = 1L;
	}
}
