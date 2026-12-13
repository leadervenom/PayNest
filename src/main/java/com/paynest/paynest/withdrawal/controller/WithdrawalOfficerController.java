package com.paynest.paynest.withdrawal.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.util.Money;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.service.WalletService;
import com.paynest.paynest.user.service.UserService;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.Withdrawal;
import com.paynest.paynest.withdrawal.service.BankAccountService;
import com.paynest.paynest.withdrawal.service.WithdrawalService;

@Controller
@RequestMapping("/officer/withdrawals")
public class WithdrawalOfficerController {
	private final WithdrawalService withdrawalService;
	private final WalletService walletService;
	private final BankAccountService bankAccountService;
	private final UserService userService;

	public WithdrawalOfficerController(WithdrawalService withdrawalService, WalletService walletService,
			BankAccountService bankAccountService, UserService userService) {
		this.withdrawalService = withdrawalService;
		this.walletService = walletService;
		this.bankAccountService = bankAccountService;
		this.userService = userService;
	}

	@GetMapping
	public String queue(@RequestParam(value = "tab", defaultValue = "pending") String requestedTab, Model model) {
		String tab = "failed".equals(requestedTab) ? "failed" : "pending";
		List<Withdrawal> pending = withdrawalService.findOpen();
		List<Withdrawal> failed = withdrawalService.findFailed();
		List<Withdrawal> withdrawals = "failed".equals(tab) ? failed : pending;
		Map<String, String> customerNames = new HashMap<>();
		Map<String, BankAccount> accounts = new HashMap<>();
		for (Withdrawal withdrawal : withdrawals) {
			Long customerUserId = customerUserId(withdrawal.getWalletId());
			customerNames.put(withdrawal.getWithdrawalNo(), customerName(customerUserId));
			if (customerUserId != null) {
				bankAccountService.findByIdForUser(customerUserId, withdrawal.getBankAccountId())
						.ifPresent(account -> accounts.put(withdrawal.getWithdrawalNo(), account));
			}
		}
		model.addAttribute("tab", tab);
		model.addAttribute("withdrawals", withdrawals);
		model.addAttribute("pendingCount", pending.size());
		model.addAttribute("failedCount", failed.size());
		model.addAttribute("customerNames", customerNames);
		model.addAttribute("accounts", accounts);
		return "officer/withdrawals/queue";
	}

	@GetMapping("/{no}")
	public String processView(@PathVariable("no") String no, Model model) {
		Withdrawal withdrawal = loadWithdrawal(no);
		Long customerUserId = customerUserId(withdrawal.getWalletId());
		model.addAttribute("withdrawal", withdrawal);
		model.addAttribute("customerName", customerName(customerUserId));
		model.addAttribute("account", customerUserId == null ? null
				: bankAccountService.findByIdForUser(customerUserId, withdrawal.getBankAccountId()).orElse(null));
		model.addAttribute("processedByName", withdrawal.getProcessedBy() == null ? null
				: userService.findById(withdrawal.getProcessedBy()).map(user -> user.getFullName()).orElse(null));
		return "officer/withdrawals/process";
	}

	@PostMapping("/{no}")
	public String process(@PathVariable("no") String no,
			@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@RequestParam("action") String action,
			@RequestParam(value = "reason", defaultValue = "") String reason,
			RedirectAttributes ra) {
		Withdrawal withdrawal = loadWithdrawal(no);
		try {
			switch (action) {
				case "start" -> {
					withdrawalService.startProcessing(me.getId(), no);
					ra.addFlashAttribute("success", no + " is now processing.");
				}
				case "complete" -> {
					withdrawalService.complete(me.getId(), no);
					ra.addFlashAttribute("success", no + " marked as completed.");
				}
				case "fail" -> {
					withdrawal = withdrawalService.fail(me.getId(), no, reason);
					ra.addFlashAttribute("success", no + " marked as failed. "
							+ Money.format(withdrawal.getAmount()) + " was returned to the customer's wallet.");
				}
				default -> ra.addFlashAttribute("error", "Choose a valid action.");
			}
		} catch (IllegalStateException | IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/officer/withdrawals/" + no;
	}

	private Withdrawal loadWithdrawal(String no) {
		return withdrawalService.findByNo(no)
				.orElseThrow(() -> new NotFoundException("Withdrawal " + no + " not found"));
	}

	private Long customerUserId(Long walletId) {
		return walletService.findWalletById(walletId).map(Wallet::getUserId).orElse(null);
	}

	private String customerName(Long userId) {
		if (userId == null) {
			return "Unknown customer";
		}
		return userService.findById(userId).map(user -> user.getFullName()).orElse("Unknown customer");
	}
}
