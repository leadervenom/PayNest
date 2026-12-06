package com.paynest.paynest.donation.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;
import com.paynest.paynest.donation.service.DonationService;

@Controller
@RequestMapping("/donations")
public class DonationReceiptController {

    private final DonationService donationService;

    public DonationReceiptController(
            DonationService donationService) {

        this.donationService = donationService;
    }

    @GetMapping("/{ref}")
    public String receipt(
            @PathVariable("ref") String ref,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            HttpSession session,
            Model model) {

        Donation donation = null;

        Object stored =
                session.getAttribute("donationReceipt");

        if (stored instanceof Donation demoReceipt &&
                demoReceipt.getRefNo().equalsIgnoreCase(ref) &&
                demoReceipt.getUserId().equals(me.getId())) {

            donation = demoReceipt;
        }

        if (donation == null) {

            donation = donationService
                    .findDonationByRefNo(ref, me.getId())
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Donation receipt not found"));
        }

        Charity charity = donationService
                .findCharityById(donation.getCharityId())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Charity campaign not found"));

        model.addAttribute("donation", donation);
        model.addAttribute("charity", charity);

        return "donation/receipt";
    }
}