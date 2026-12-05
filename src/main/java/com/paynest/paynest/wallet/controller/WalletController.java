package com.paynest.paynest.wallet.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.model.WalletTransaction;
import com.paynest.paynest.wallet.service.WalletService;

/**
 * Customer wallet pages. Owner: Member B (Heba), M2.
 *
 * GET /wallet dashboard: balance, last 5 transactions, latest payout - CUSTOMER
 * GET /wallet/activate eMoney disclosure + consent checkbox - CUSTOMER
 * POST /wallet/activate accept the terms, activate the wallet - CUSTOMER
 * GET /wallet/transactions history with type and month filters - CUSTOMER
 * GET /wallet/transactions/{txNo} receipt - CUSTOMER
 * GET /wallet/statement monthly statement - CUSTOMER
 * (GET /wallet/disclosure is the public read-only terms page, see
 * disclosure.jsp)
 */
@Controller
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/wallet")
    public String dashboard(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        Wallet wallet = myWallet(me);
        List<WalletTransaction> all = walletService.findTransactions(me.getId());

        model.addAttribute("wallet", wallet);
        model.addAttribute("recent", all.stream().limit(5).toList());
        model.addAttribute("latestPayout", all.stream()
                .filter(t -> "PAYOUT".equals(t.getCategory())).findFirst().orElse(null));
        return "wallet/dashboard";
    }

    @GetMapping("/wallet/activate")
    public String activatePage(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        Wallet wallet = myWallet(me);
        if (!"PENDING_ACTIVATION".equals(wallet.getStatus())) {
            return "redirect:/wallet"; // already active or frozen: nothing to activate
        }
        model.addAttribute("wallet", wallet);
        return "wallet/activate";
    }

    @PostMapping("/wallet/activate")
    public String activate(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @RequestParam(defaultValue = "false") boolean accepted, RedirectAttributes ra) {
        if (!"PENDING_ACTIVATION".equals(myWallet(me).getStatus())) {
            return "redirect:/wallet";
        }
        // The browser also blocks an unticked box, but the server must check too.
        if (!accepted) {
            ra.addFlashAttribute("error", "Please tick the box to accept the eMoney terms before activating.");
            return "redirect:/wallet/activate";
        }
        walletService.activate(me.getId());
        ra.addFlashAttribute("success", "Your wallet is now active.");
        return "redirect:/wallet";
    }

    @GetMapping("/wallet/disclosure")
    public String disclosure() {
        return "wallet/disclosure";
    }

    @GetMapping("/wallet/transactions")
    public String transactions(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String month,
            Model model) {
        myWallet(me); // BR-06: 404 if this user has no wallet

        List<WalletTransaction> filtered = walletService.findTransactions(me.getId()).stream()
                .filter(t -> type == null || type.isBlank() || type.equals(t.getCategory()))
                .filter(t -> month == null || month.isBlank()
                        || YearMonth.from(t.getCreatedAt()).toString().equals(month))
                .toList();

        model.addAttribute("transactions", filtered);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedMonth", month);
        return "wallet/transactions";
    }

    @GetMapping("/wallet/transactions/{txNo}")
    public String transactionDetail(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @PathVariable String txNo, Model model) {
        myWallet(me);
        WalletTransaction tx = walletService.findTransactions(me.getId()).stream()
                .filter(t -> t.getTxNo().equals(txNo))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Transaction " + txNo + " not found"));
        model.addAttribute("tx", tx);
        return "wallet/transaction-detail";
    }

    @GetMapping("/wallet/statement")
    public String statement(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @RequestParam(required = false) String month, Model model) {
        myWallet(me);
        List<WalletTransaction> all = walletService.findTransactions(me.getId()); // newest first

        YearMonth ym = chooseMonth(month, all);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();

        List<WalletTransaction> inMonth = all.stream()
                .filter(t -> !t.getCreatedAt().isBefore(start) && t.getCreatedAt().isBefore(end))
                .toList();

        // Opening balance = balance after the newest transaction before this month.
        BigDecimal opening = all.stream()
                .filter(t -> t.getCreatedAt().isBefore(start))
                .findFirst().map(WalletTransaction::getBalanceAfter).orElse(BigDecimal.ZERO);
        BigDecimal credits = inMonth.stream().filter(WalletTransaction::isCredit)
                .map(WalletTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal debits = inMonth.stream().filter(t -> !t.isCredit())
                .map(WalletTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal closing = inMonth.isEmpty() ? opening : inMonth.get(0).getBalanceAfter();

        model.addAttribute("month", ym.toString());
        model.addAttribute("transactions", inMonth);
        model.addAttribute("opening", opening);
        model.addAttribute("credits", credits);
        model.addAttribute("debits", debits);
        model.addAttribute("closing", closing);
        return "wallet/statement";
    }

    /** BR-06: we only ever look up the wallet of the logged-in user. */
    private Wallet myWallet(CurrentUser me) {
        return walletService.findWallet(me.getId())
                .orElseThrow(() -> new NotFoundException("No wallet found for this account"));
    }

    private YearMonth chooseMonth(String month, List<WalletTransaction> all) {
        if (month != null && !month.isBlank()) {
            try {
                return YearMonth.parse(month);
            } catch (DateTimeParseException e) {
                // bad text in the URL: fall through to the default
            }
        }
        return all.isEmpty() ? YearMonth.now() : YearMonth.from(all.get(0).getCreatedAt());
    }
}