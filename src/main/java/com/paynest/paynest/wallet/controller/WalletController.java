package com.paynest.paynest.wallet.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.model.WalletTransaction;
import com.paynest.paynest.wallet.service.WalletService;

/**
 * Customer wallet pages. Owner: Member B (Heba), M2.
 *
 * GET /wallet dashboard: balance, last 5 transactions, latest payout - CUSTOMER
 * only (AuthFilter)
 */
@Controller
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/wallet")
    public String dashboard(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        // BR-06: we only ever look up the wallet of the logged-in user.
        Wallet wallet = walletService.findWallet(me.getId())
                .orElseThrow(() -> new NotFoundException("No wallet found for this account"));
        List<WalletTransaction> all = walletService.findTransactions(me.getId());

        model.addAttribute("wallet", wallet);
        model.addAttribute("recent", all.stream().limit(5).toList());
        model.addAttribute("latestPayout", all.stream()
                .filter(t -> "PAYOUT".equals(t.getCategory())).findFirst().orElse(null));
        return "wallet/dashboard";
    }
}