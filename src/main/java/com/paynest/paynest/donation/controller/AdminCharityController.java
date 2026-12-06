package com.paynest.paynest.donation.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;
import com.paynest.paynest.donation.service.DonationService;

@Controller
@RequestMapping("/admin/charities")
public class AdminCharityController {

    private final DonationService donationService;

    private static final List<String> CATEGORIES = List.of(
            "EDUCATION",
            "COMMUNITY",
            "HEALTHCARE",
            "ENVIRONMENT",
            "DISASTER_RELIEF",
            "OTHER");

    public AdminCharityController(
            DonationService donationService) {

        this.donationService = donationService;
    }

    @GetMapping
    public String list(
            @RequestParam(value = "search",
                    defaultValue = "") String search,
            @RequestParam(value = "category",
                    defaultValue = "") String category,
            @RequestParam(value = "status",
                    defaultValue = "") String status,
            Model model) {

        List<Charity> all =
                donationService.findAllCharities();

        String keyword =
                search.trim().toLowerCase(Locale.ROOT);

        List<Charity> charities = all.stream()

                .filter(c ->
                        keyword.isEmpty() ||
                        c.getName()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword))

                .filter(c ->
                        category.isEmpty() ||
                        c.getCategory().equals(category))

                .filter(c ->
                        status.isEmpty() ||
                        ("ACTIVE".equals(status) && c.isActive()) ||
                        ("INACTIVE".equals(status) && !c.isActive()))

                .toList();

        Map<Long, BigDecimal> raisedAmounts = new HashMap<>();
        Map<Long, Integer> progress = new HashMap<>();

        for (Charity charity : charities) {

            raisedAmounts.put(
                    charity.getId(),
                    donationService.getRaisedAmount(
                            charity.getId()));

            progress.put(
                    charity.getId(),
                    donationService.getProgressPercentage(
                            charity.getId()));
        }

        long activeCount = all.stream()
                .filter(Charity::isActive)
                .count();

        BigDecimal totalRaised = all.stream()
                .map(c -> donationService.getRaisedAmount(c.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("charities", charities);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("raisedAmounts", raisedAmounts);
        model.addAttribute("progress", progress);

        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("status", status);

        model.addAttribute("totalCharities", all.size());
        model.addAttribute("activeCount", activeCount);
        model.addAttribute(
                "inactiveCount",
                all.size() - activeCount);

        model.addAttribute("totalRaised", totalRaised);

        return "admin/charities/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {

        Charity charity = new Charity();
        charity.setActive(true);

        model.addAttribute("charity", charity);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("editing", false);

        return "admin/charities/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable("id") Long id,
            Model model) {

        Charity charity = findCharity(id);

        model.addAttribute("charity", charity);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("editing", true);

        return "admin/charities/form";
    }

    @PostMapping("/new")
    public String create(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("description") String description,
            @RequestParam("targetAmount") String targetAmount,
            @RequestParam(value = "active",
                    defaultValue = "false") boolean active,
            RedirectAttributes ra) {

        String error = validate(
                null,
                name,
                category,
                description,
                targetAmount);

        if (error != null) {

            ra.addFlashAttribute("error", error);

            return "redirect:/admin/charities/new";
        }

        ra.addFlashAttribute(
                "success",
                "Demo charity created successfully: " +
                name.trim() +
                ". No permanent changes were made.");

        return "redirect:/admin/charities";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable("id") Long id,
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("description") String description,
            @RequestParam("targetAmount") String targetAmount,
            @RequestParam(value = "active",
                    defaultValue = "false") boolean active,
            RedirectAttributes ra) {

        findCharity(id);

        String error = validate(
                id,
                name,
                category,
                description,
                targetAmount);

        if (error != null) {

            ra.addFlashAttribute("error", error);

            return "redirect:/admin/charities/" +
                    id + "/edit";
        }

        ra.addFlashAttribute(
                "success",
                "Demo charity updated successfully: " +
                name.trim() +
                ". No permanent changes were made.");

        return "redirect:/admin/charities";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(
            @PathVariable("id") Long id,
            RedirectAttributes ra) {

        Charity charity = findCharity(id);

        String newStatus =
                charity.isActive() ? "INACTIVE" : "ACTIVE";

        ra.addFlashAttribute(
                "success",
                "Demo status change for " +
                charity.getName() +
                ": " + newStatus +
                ". No permanent changes were made.");

        return "redirect:/admin/charities";
    }

    @GetMapping("/report")
    public String report(Model model) {

        List<Charity> charities =
                donationService.findAllCharities();

        List<Donation> donations =
                donationService.findAllDonations();

        Map<Long, BigDecimal> raisedAmounts = new HashMap<>();
        Map<Long, BigDecimal> recordedTotals = new HashMap<>();
        Map<Long, Integer> progress = new HashMap<>();
        Map<Long, Long> donorCounts = new HashMap<>();
        Map<Long, Long> donationCounts = new HashMap<>();

        for (Charity charity : charities) {

            Long id = charity.getId();

            raisedAmounts.put(
                    id,
                    donationService.getRaisedAmount(id));

            recordedTotals.put(
                    id,
                    donationService.getRecordedDonationTotal(id));

            progress.put(
                    id,
                    donationService.getProgressPercentage(id));

            donorCounts.put(
                    id,
                    donationService.getDonorCount(id));

            donationCounts.put(
                    id,
                    donationService.getDonationCount(id));
        }

        BigDecimal totalRaised = raisedAmounts.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTarget = charities.stream()
                .map(Charity::getTargetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal recordedTotal = donations.stream()
                .map(Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long uniqueDonors = donations.stream()
                .map(Donation::getUserId)
                .distinct()
                .count();

        long anonymousCount = donations.stream()
                .filter(Donation::isAnonymous)
                .count();

        model.addAttribute("charities", charities);
        model.addAttribute("raisedAmounts", raisedAmounts);
        model.addAttribute("recordedTotals", recordedTotals);
        model.addAttribute("progress", progress);
        model.addAttribute("donorCounts", donorCounts);
        model.addAttribute("donationCounts", donationCounts);

        model.addAttribute("totalRaised", totalRaised);
        model.addAttribute("totalTarget", totalTarget);
        model.addAttribute("recordedTotal", recordedTotal);
        model.addAttribute("uniqueDonors", uniqueDonors);
        model.addAttribute("totalDonations", donations.size());
        model.addAttribute("anonymousCount", anonymousCount);

        return "admin/charities/report";
    }

    private Charity findCharity(Long id) {

        return donationService.findCharityById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Charity campaign not found"));
    }

    private String validate(
            Long existingId,
            String name,
            String category,
            String description,
            String targetAmount) {

        if (name == null ||
                name.isBlank() ||
                name.trim().length() > 150) {

            return "Enter a valid charity name.";
        }

        if (!CATEGORIES.contains(category)) {
            return "Select a valid category.";
        }

        if (description == null ||
                description.isBlank() ||
                description.trim().length() > 1000) {

            return "Enter a valid campaign description.";
        }

        try {

            BigDecimal target =
                    new BigDecimal(targetAmount.trim());

            if (target.signum() <= 0 ||
                    target.scale() > 2 ||
                    target.compareTo(
                            new BigDecimal("999999999.99")) > 0) {

                return "Enter a valid positive target amount.";
            }

        } catch (NumberFormatException ex) {

            return "Enter a valid target amount.";
        }

        boolean duplicate = donationService
                .findAllCharities()
                .stream()
                .filter(c ->
                        existingId == null ||
                        !c.getId().equals(existingId))
                .anyMatch(c ->
                        c.getName().equalsIgnoreCase(name.trim()));

        if (duplicate) {
            return "A campaign with this name already exists.";
        }

        return null;
    }
}