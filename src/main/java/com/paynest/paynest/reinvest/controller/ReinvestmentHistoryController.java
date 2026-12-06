
package com.paynest.paynest.reinvest.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.model.Reinvestment;
import com.paynest.paynest.reinvest.service.ReinvestmentService;

@Controller
@RequestMapping("/reinvest")
public class ReinvestmentHistoryController {

    private final ReinvestmentService reinvestmentService;

    public ReinvestmentHistoryController(
            ReinvestmentService reinvestmentService) {

        this.reinvestmentService = reinvestmentService;
    }

    // PAYN-39: Reinvestment History

    @GetMapping("/history")
    public String history(
            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,
            HttpSession session,
            Model model) {

        List<Reinvestment> transactions = new ArrayList<>(
                reinvestmentService.findReinvestmentsByUserId(
                        me.getId()));

        // Include the latest Phase 1 demo transaction

        Object storedReceipt =
                session.getAttribute("reinvestmentReceipt");

        if (storedReceipt instanceof Reinvestment receipt
                && receipt.getUserId().equals(me.getId())) {

            boolean alreadyExists = transactions.stream()
                    .anyMatch(r -> r.getRefNo()
                            .equalsIgnoreCase(receipt.getRefNo()));

            if (!alreadyExists) {
                transactions.add(receipt);
            }
        }

        // Sort newest transactions first

        transactions.sort(
                Comparator.comparing(
                        Reinvestment::getCreatedAt)
                        .reversed());

        // Find product details

        Map<Long, Product> products = new HashMap<>();

        for (Reinvestment transaction : transactions) {

            reinvestmentService
                    .findProductById(transaction.getProductId())
                    .ifPresent(product ->
                            products.put(product.getId(), product));
        }

        // Calculate summary information

        BigDecimal totalAmount = transactions.stream()
                .map(Reinvestment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long newPurchases = transactions.stream()
                .filter(r -> "NEW".equals(r.getType()))
                .count();

        long renewals = transactions.stream()
                .filter(r -> "RENEWAL".equals(r.getType()))
                .count();

        // Send data to JSP

        model.addAttribute("transactions", transactions);
        model.addAttribute("products", products);
        model.addAttribute("totalTransactions",
                transactions.size());

        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("newPurchases", newPurchases);
        model.addAttribute("renewals", renewals);

        return "reinvest/history";
    }
}
