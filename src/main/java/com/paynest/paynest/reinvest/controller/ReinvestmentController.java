
package com.paynest.paynest.reinvest.controller;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.Locale;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.model.Policy;
import com.paynest.paynest.reinvest.model.Reinvestment;
import com.paynest.paynest.reinvest.service.ReinvestmentService;
import com.paynest.paynest.wallet.service.WalletService;

@Controller
@RequestMapping("/reinvest")
public class ReinvestmentController {

    private final ReinvestmentService reinvestmentService;
    private final WalletService walletService;

    public ReinvestmentController(
            ReinvestmentService reinvestmentService,
            WalletService walletService) {

        this.reinvestmentService = reinvestmentService;
        this.walletService = walletService;
    }

    // PAYN-36: Product catalogue

    @GetMapping
    public String catalogue(Model model) {

        model.addAttribute("products",
                reinvestmentService.findAllActiveProducts());

        return "reinvest/catalogue";
    }

    // PAYN-36: Product details

    @GetMapping("/products/{code}")
    public String productDetail(
            @PathVariable("code") String code,
            Model model) {

        Product product = reinvestmentService
                .findProductByCode(code)
                .orElseThrow(() ->
                        new NotFoundException("Product not found"));

        model.addAttribute("product", product);

        return "reinvest/product-detail";
    }

    // PAYN-37: Checkout

    @GetMapping("/checkout")
    public String checkout(
            @RequestParam(value = "product", required = false)
            String code,

            @RequestParam(value = "policy", required = false)
            Long policyId,

            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,

            Model model) {

        CheckoutDetails details =
                resolveCheckout(code, policyId, me.getId());

        BigDecimal balance =
                walletService.getBalance(me.getId());

        populateCheckoutModel(model, details, balance);

        return "reinvest/checkout";
    }

    // PAYN-37: Review

    @PostMapping("/review")
    public String review(
            @RequestParam(value = "product", required = false)
            String code,

            @RequestParam(value = "policy", required = false)
            Long policyId,

            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,

            Model model,
            RedirectAttributes ra) {

        CheckoutDetails details =
                resolveCheckout(code, policyId, me.getId());

        BigDecimal balance =
                walletService.getBalance(me.getId());

        if (balance.compareTo(details.amount()) < 0) {

            ra.addFlashAttribute(
                    "error", "Insufficient wallet balance.");

            return redirectToCheckout(code, policyId, ra);
        }

        populateCheckoutModel(model, details, balance);

        return "reinvest/review";
    }

    // PAYN-37: Confirm purchase or renewal

    @PostMapping("/confirm")
    public String confirm(
            @RequestParam(value = "product", required = false)
            String code,

            @RequestParam(value = "policy", required = false)
            Long policyId,

            @RequestParam(value = "confirmed", defaultValue = "false")
            boolean confirmed,

            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,

            HttpSession session,
            RedirectAttributes ra) {

        CheckoutDetails details =
                resolveCheckout(code, policyId, me.getId());

        if (!confirmed) {

            ra.addFlashAttribute(
                    "error", "Please confirm the transaction details.");

            return redirectToCheckout(code, policyId, ra);
        }

        BigDecimal balance =
                walletService.getBalance(me.getId());

        if (balance.compareTo(details.amount()) < 0) {

            ra.addFlashAttribute(
                    "error", "Insufficient wallet balance.");

            return redirectToCheckout(code, policyId, ra);
        }

        String ref = "PN-RI-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase(Locale.ROOT);

        Reinvestment reinvestment = new Reinvestment(
                null,
                ref,
                me.getId(),
                details.product().getId(),
                details.policy() == null
                        ? null
                        : details.policy().getId(),
                details.type(),
                details.amount(),
                LocalDateTime.now());

        // Phase 1: Demo receipt only.
        // No wallet deduction or database update.

        session.setAttribute(
                "reinvestmentReceipt", reinvestment);

        if ("RENEWAL".equals(details.type())) {

            ra.addFlashAttribute(
                    "success",
                    "Demo policy renewal confirmed successfully.");

        } else {

            ra.addFlashAttribute(
                    "success",
                    "Demo purchase confirmed successfully.");
        }

        return "redirect:/reinvest/receipts/" + ref;
    }

    // PAYN-37: Receipt

    @GetMapping("/receipts/{ref}")
    public String receipt(
            @PathVariable("ref") String ref,

            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,

            HttpSession session,
            Model model) {

        Reinvestment reinvestment = null;

        Object storedReceipt =
                session.getAttribute("reinvestmentReceipt");

        if (storedReceipt instanceof Reinvestment demoReceipt
                && demoReceipt.getRefNo().equalsIgnoreCase(ref)
                && demoReceipt.getUserId().equals(me.getId())) {

            reinvestment = demoReceipt;
        }

        if (reinvestment == null) {

            reinvestment = reinvestmentService
                    .findReinvestmentByRefNo(ref, me.getId())
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Reinvestment receipt not found"));
        }

        Product product = reinvestmentService
                .findProductById(reinvestment.getProductId())
                .orElseThrow(() ->
                        new NotFoundException("Product not found"));

        if (reinvestment.getPolicyId() != null) {

            Policy policy = reinvestmentService
                    .findPolicyById(
                            reinvestment.getPolicyId(),
                            me.getId())
                    .orElseThrow(() ->
                            new NotFoundException("Policy not found"));

            model.addAttribute("policy", policy);
        }

        model.addAttribute("reinvestment", reinvestment);
        model.addAttribute("product", product);

        return "reinvest/receipt";
    }

    // Helper: Resolve new purchase or policy renewal

    private CheckoutDetails resolveCheckout(
            String code,
            Long policyId,
            Long customerId) {

        if ((code == null && policyId == null)
                || (code != null && policyId != null)) {

            throw new NotFoundException(
                    "Select one product or policy.");
        }

        if (policyId != null) {

            Policy policy = reinvestmentService
                    .findPolicyById(policyId, customerId)
                    .orElseThrow(() ->
                            new NotFoundException("Policy not found"));

            if (!"ACTIVE".equals(policy.getStatus())
                    && !"EXPIRED".equals(policy.getStatus())) {

                throw new NotFoundException(
                        "Policy is not eligible for renewal.");
            }

            Product product = reinvestmentService
                    .findProductById(policy.getProductId())
                    .orElseThrow(() ->
                            new NotFoundException("Product not found"));

            if (!product.isActive()) {

                throw new NotFoundException(
                        "Product is no longer available.");
            }

            return new CheckoutDetails(
                    product,
                    policy,
                    "RENEWAL",
                    policy.getPremium());
        }

        Product product = reinvestmentService
                .findProductByCode(code)
                .orElseThrow(() ->
                        new NotFoundException("Product not found"));

        return new CheckoutDetails(
                product,
                null,
                "NEW",
                product.getAnnualPremium());
    }

    // Helper: Prepare checkout and review page data

    private void populateCheckoutModel(
            Model model,
            CheckoutDetails details,
            BigDecimal balance) {

        model.addAttribute("product", details.product());
        model.addAttribute("policy", details.policy());
        model.addAttribute("type", details.type());
        model.addAttribute("amount", details.amount());
        model.addAttribute("balance", balance);

        model.addAttribute(
                "sufficientBalance",
                balance.compareTo(details.amount()) >= 0);

        model.addAttribute(
                "remainingBalance",
                balance.subtract(details.amount()));
    }

    // Helper: Preserve transaction type when redirecting

    private String redirectToCheckout(
            String code,
            Long policyId,
            RedirectAttributes ra) {

        if (policyId != null) {

            ra.addAttribute("policy", policyId);

        } else {

            ra.addAttribute("product", code);
        }

        return "redirect:/reinvest/checkout";
    }

    // Internal checkout data

    private record CheckoutDetails(
            Product product,
            Policy policy,
            String type,
            BigDecimal amount) {
    }
}
