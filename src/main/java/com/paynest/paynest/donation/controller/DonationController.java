package com.paynest.paynest.donation.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.service.DonationService;
import com.paynest.paynest.wallet.service.WalletService;

@Controller
@RequestMapping("/donate")
public class DonationController {

    private final DonationService donationService;
    private final WalletService walletService;

    public DonationController(
            DonationService donationService,
            WalletService walletService) {

        this.donationService = donationService;
        this.walletService = walletService;
    }

    @GetMapping
    public String campaigns(Model model) {

        List<Charity> charities =
                donationService.findAllActiveCharities();

        Map<Long, BigDecimal> raisedAmounts = new HashMap<>();
        Map<Long, Integer> progress = new HashMap<>();

        for (Charity charity : charities) {

            raisedAmounts.put(
                    charity.getId(),
                    donationService.getRaisedAmount(charity.getId()));

            progress.put(
                    charity.getId(),
                    donationService.getProgressPercentage(charity.getId()));
        }

        model.addAttribute("charities", charities);
        model.addAttribute("raisedAmounts", raisedAmounts);
        model.addAttribute("progress", progress);

        return "donation/campaigns";
    }

    @GetMapping("/{id}")
    public String campaignDetail(
            @PathVariable("id") Long id,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            Model model) {

        Charity charity = donationService.findCharityById(id)
                .filter(Charity::isActive)
                .orElseThrow(() ->
                        new NotFoundException("Charity campaign not found"));

        BigDecimal balance = walletService.getBalance(me.getId());

        model.addAttribute("charity", charity);

        model.addAttribute(
                "raisedAmount",
                donationService.getRaisedAmount(id));

        model.addAttribute(
                "progress",
                donationService.getProgressPercentage(id));

        model.addAttribute("balance", balance);

        return "donation/campaign-detail";
    }
}
