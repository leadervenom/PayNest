
package com.paynest.paynest.reinvest.controller;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.reinvest.model.Policy;
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.service.ReinvestmentService;

@Controller
@RequestMapping("/policies")
public class PolicyController {

    private final ReinvestmentService reinvestmentService;

    public PolicyController(
            ReinvestmentService reinvestmentService) {

        this.reinvestmentService = reinvestmentService;
    }

    // PAYN-38: My Policies

    @GetMapping
    public String myPolicies(
            @SessionAttribute(CurrentUser.SESSION_KEY)
            CurrentUser me,
            Model model) {

        List<Policy> policies =
                reinvestmentService.findPoliciesByCustomerId(
                        me.getId());

        Map<Long, Product> products = new HashMap<>();

        Map<Long, Long> daysUntilExpiry = new HashMap<>();

        Map<Long, Boolean> renewablePolicies = new HashMap<>();

        LocalDate today = LocalDate.now();

        for (Policy policy : policies) {

            Product product = reinvestmentService
                    .findProductById(policy.getProductId())
                    .orElse(null);

            if (product != null) {
                products.put(policy.getProductId(), product);
            }

            long days = ChronoUnit.DAYS.between(
                    today, policy.getEndDate());

            daysUntilExpiry.put(policy.getId(), days);

            boolean renewable =
                    product != null
                    && product.isActive()
                    && ("ACTIVE".equals(policy.getStatus())
                    || "EXPIRED".equals(policy.getStatus()));

            renewablePolicies.put(
                    policy.getId(), renewable);
        }

        long activeCount = policies.stream()
                .filter(p -> "ACTIVE".equals(p.getStatus()))
                .count();

        long expiringCount = policies.stream()
                .filter(p -> "ACTIVE".equals(p.getStatus()))
                .filter(p -> {
                    long days = daysUntilExpiry.get(p.getId());
                    return days >= 0 && days <= 30;
                })
                .count();

        long expiredCount = policies.stream()
                .filter(p -> "EXPIRED".equals(p.getStatus()))
                .count();

        model.addAttribute("policies", policies);
        model.addAttribute("products", products);
        model.addAttribute("daysUntilExpiry", daysUntilExpiry);
        model.addAttribute("renewablePolicies", renewablePolicies);

        model.addAttribute("totalPolicies", policies.size());
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("expiringCount", expiringCount);
        model.addAttribute("expiredCount", expiredCount);

        return "policy/my-policies";
    }
}
