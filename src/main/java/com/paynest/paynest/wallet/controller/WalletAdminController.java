package com.paynest.paynest.wallet.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.service.WalletService;

/**
 * Admin wallet pages. Owner: Member B (Heba), M2. AuthFilter makes /admin/**
 * ADMIN only.
 *
 * GET /admin/wallets list with status filter
 * GET /admin/wallets/{id} detail and recent transactions
 * POST /admin/wallets/{id}/freeze freeze with a reason (audit logged, BR-10)
 * POST /admin/wallets/{id}/unfreeze unfreeze (audit logged, BR-10)
 */
@Controller
public class WalletAdminController {

    private final WalletService walletService;
    private final AuditService auditService;

    public WalletAdminController(WalletService walletService, AuditService auditService) {
        this.walletService = walletService;
        this.auditService = auditService;
    }

    @GetMapping("/admin/wallets")
    public String list(@RequestParam(required = false) String status, Model model) {
        List<Wallet> wallets = walletService.findAllWallets().stream()
                .filter(w -> status == null || status.isBlank() || status.equals(w.getStatus()))
                .toList();
        model.addAttribute("wallets", wallets);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("names", customerNames());
        return "admin/wallets/list";
    }

    @GetMapping("/admin/wallets/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Wallet wallet = findOrThrow(id);
        model.addAttribute("wallet", wallet);
        model.addAttribute("customerName", customerNames().get(wallet.getUserId()));
        model.addAttribute("recent", walletService.findTransactionsByWalletId(id).stream().limit(10).toList());
        return "admin/wallets/detail";
    }

    @PostMapping("/admin/wallets/{id}/freeze")
    public String freeze(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @PathVariable Long id, @RequestParam(defaultValue = "") String reason, RedirectAttributes ra) {
        Wallet wallet = findOrThrow(id);
        if (reason.isBlank()) {
            ra.addFlashAttribute("error", "Please give a reason before freezing a wallet.");
        } else if (!wallet.isActive()) {
            ra.addFlashAttribute("error", "Only an active wallet can be frozen.");
        } else {
            walletService.freeze(id);
            auditService.log(me.getId(), "WALLET_FROZEN", "WALLET", String.valueOf(id), reason.trim());
            ra.addFlashAttribute("success", "Wallet " + id + " is now frozen.");
        }
        return "redirect:/admin/wallets/" + id;
    }

    @PostMapping("/admin/wallets/{id}/unfreeze")
    public String unfreeze(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @PathVariable Long id, @RequestParam(defaultValue = "") String reason, RedirectAttributes ra) {
        Wallet wallet = findOrThrow(id);
        if (!"FROZEN".equals(wallet.getStatus())) {
            ra.addFlashAttribute("error", "Only a frozen wallet can be unfrozen.");
        } else {
            walletService.unfreeze(id);
            auditService.log(me.getId(), "WALLET_UNFROZEN", "WALLET", String.valueOf(id),
                    reason.isBlank() ? "No reason given" : reason.trim());
            ra.addFlashAttribute("success", "Wallet " + id + " is active again.");
        }
        return "redirect:/admin/wallets/" + id;
    }

    private Wallet findOrThrow(Long id) {
        return walletService.findWalletById(id)
                .orElseThrow(() -> new NotFoundException("Wallet " + id + " not found"));
    }

    /** userId to full name, so the pages can show who owns each wallet. */
    private Map<Long, String> customerNames() {
        Map<Long, String> names = new HashMap<>();
        DemoData.USERS.forEach(u -> names.put(u.getId(), u.getFullName()));
        return names;
    }
}