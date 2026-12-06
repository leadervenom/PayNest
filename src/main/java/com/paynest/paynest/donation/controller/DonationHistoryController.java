package com.paynest.paynest.donation.controller;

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
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;
import com.paynest.paynest.donation.service.DonationService;

@Controller
@RequestMapping("/donations")
public class DonationHistoryController {

    private final DonationService donationService;

    public DonationHistoryController(
            DonationService donationService) {

        this.donationService = donationService;
    }

    @GetMapping
    public String history(
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            HttpSession session,
            Model model) {

        List<Donation> donations = new ArrayList<>(
                donationService.findDonationsByUserId(me.getId()));

        Object storedReceipt =
                session.getAttribute("donationReceipt");

        if (storedReceipt instanceof Donation demoReceipt &&
                demoReceipt.getUserId().equals(me.getId())) {

            boolean alreadyExists = donations.stream()
                    .anyMatch(d ->
                            d.getRefNo().equalsIgnoreCase(
                                    demoReceipt.getRefNo()));

            if (!alreadyExists) {
                donations.add(demoReceipt);
            }
        }

        donations.sort(
                Comparator.comparing(Donation::getCreatedAt)
                        .reversed());

        Map<Long, Charity> charities = new HashMap<>();

        for (Donation donation : donations) {

            donationService
                    .findCharityById(donation.getCharityId())
                    .ifPresent(charity ->
                            charities.put(
                                    charity.getId(),
                                    charity));
        }

        BigDecimal totalDonated = donations.stream()
                .map(Donation::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);

        long anonymousCount = donations.stream()
                .filter(Donation::isAnonymous)
                .count();

        long namedCount =
                donations.size() - anonymousCount;

        model.addAttribute("donations", donations);
        model.addAttribute("charities", charities);
        model.addAttribute("totalDonated", totalDonated);
        model.addAttribute("totalDonations", donations.size());
        model.addAttribute("anonymousCount", anonymousCount);
        model.addAttribute("namedCount", namedCount);

        return "donation/history";
    }
}