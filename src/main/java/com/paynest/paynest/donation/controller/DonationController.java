package com.paynest.paynest.donation.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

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
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;
import com.paynest.paynest.donation.service.DonationService;
import com.paynest.paynest.wallet.service.WalletService;

@Controller
@RequestMapping("/donate")
public class DonationController {

    private final DonationService donationService;
    private final WalletService walletService;

    private static final AtomicLong REFERENCE_SEQUENCE =
            new AtomicLong(1000);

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

        Charity charity = findActiveCharity(id);

        BigDecimal balance =
                walletService.getBalance(me.getId());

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

    @PostMapping("/review")
    public String review(
            @RequestParam("charityId") Long charityId,
            @RequestParam(value = "quickAmount",
                    required = false) String quickAmount,
            @RequestParam(value = "customAmount",
                    required = false) String customAmount,
            @RequestParam(value = "anonymous",
                    defaultValue = "false") boolean anonymous,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            HttpSession session,
            Model model,
            RedirectAttributes ra) {

        Charity charity = findActiveCharity(charityId);

        session.removeAttribute("pendingDonation");
        session.removeAttribute("donationToken");

        BigDecimal amount;

        try {
            String selectedAmount =
                    customAmount != null &&
                    !customAmount.isBlank()
                    ? customAmount
                    : quickAmount;

            if (selectedAmount == null ||
                    selectedAmount.isBlank()) {
                throw new IllegalArgumentException();
            }

            amount = new BigDecimal(selectedAmount.trim());

            if (amount.signum() <= 0 || amount.scale() > 2) {
                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "error",
                    "Please enter a valid donation amount.");

            return "redirect:/donate/" + charityId;
        }

        BigDecimal balance =
                walletService.getBalance(me.getId());

        if (balance.compareTo(amount) < 0) {

            ra.addFlashAttribute(
                    "error",
                    "Insufficient wallet balance.");

            return "redirect:/donate/" + charityId;
        }

        Donation pending = new Donation(
                null,
                null,
                me.getId(),
                charityId,
                amount,
                anonymous,
                LocalDateTime.now());

        String token = UUID.randomUUID().toString();

        session.setAttribute("pendingDonation", pending);
        session.setAttribute("donationToken", token);

        model.addAttribute("charity", charity);
        model.addAttribute("donation", pending);
        model.addAttribute("balance", balance);
        model.addAttribute(
                "remainingBalance",
                balance.subtract(amount));

        model.addAttribute("donationToken", token);

        return "donation/review";
    }

    @PostMapping("/confirm")
    public String confirm(
            @RequestParam(value = "confirmed",
                    defaultValue = "false") boolean confirmed,
            @RequestParam("token") String token,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            HttpSession session,
            RedirectAttributes ra) {

        synchronized (session) {

            Object stored =
                    session.getAttribute("pendingDonation");

            Object expectedToken =
                    session.getAttribute("donationToken");

            if (!(stored instanceof Donation pending) ||
                    !pending.getUserId().equals(me.getId()) ||
                    !token.equals(expectedToken)) {

                ra.addFlashAttribute(
                        "error",
                        "Donation review expired. Please try again.");

                return "redirect:/donate";
            }

            if (!confirmed) {

                ra.addFlashAttribute(
                        "error",
                        "Please confirm the donation details.");

                return "redirect:/donate/" +
                        pending.getCharityId();
            }

            findActiveCharity(pending.getCharityId());

            BigDecimal balance =
                    walletService.getBalance(me.getId());

            if (balance.compareTo(pending.getAmount()) < 0) {

                session.removeAttribute("pendingDonation");
                session.removeAttribute("donationToken");

                ra.addFlashAttribute(
                        "error",
                        "Insufficient wallet balance.");

                return "redirect:/donate/" +
                        pending.getCharityId();
            }

            String reference = String.format(
                    Locale.ROOT,
                    "PN-DN-%06d",
                    REFERENCE_SEQUENCE.incrementAndGet());

            Donation receipt = new Donation(
                    null,
                    reference,
                    me.getId(),
                    pending.getCharityId(),
                    pending.getAmount(),
                    pending.isAnonymous(),
                    LocalDateTime.now());

            session.setAttribute("donationReceipt", receipt);

            session.removeAttribute("pendingDonation");
            session.removeAttribute("donationToken");

            ra.addFlashAttribute(
                    "success",
                    "Demo donation confirmed successfully.");

            return "redirect:/donations/" + reference;
        }
    }

    private Charity findActiveCharity(Long id) {

        return donationService.findCharityById(id)
                .filter(Charity::isActive)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Charity campaign not found"));
    }
}