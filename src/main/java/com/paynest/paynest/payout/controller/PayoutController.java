package com.paynest.paynest.payout.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.payout.model.Payout;
import com.paynest.paynest.payout.model.Payout.Channel;
import com.paynest.paynest.payout.model.Payout.Status;
import com.paynest.paynest.payout.model.Payout.Type;
import com.paynest.paynest.payout.model.PayoutForm;
import com.paynest.paynest.payout.service.PayoutService;

@Controller
public class PayoutController {
    private final PayoutService payouts;

    public PayoutController(PayoutService payouts) {
        this.payouts = payouts;
    }

    @ModelAttribute
    public void navigation(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        if (me.hasRole(Role.OFFICER)) {
            model.addAttribute("navApprovalCount", payouts.findAll().stream()
                    .filter(p -> p.status() == Status.PENDING_APPROVAL && !p.makerId().equals(me.getId())).count());
        }
    }

    @GetMapping("/officer/dashboard")
    public String dashboard(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        List<Payout> all = payouts.findAll();
        LocalDate today = payouts.today();
        model.addAttribute("awaitingApproval", all.stream().filter(p -> p.status() == Status.PENDING_APPROVAL).count());
        model.addAttribute("createdByMe", all.stream().filter(p -> p.makerId().equals(me.getId())).count());
        model.addAttribute("creditedToday", all.stream().filter(p -> p.status() == Status.CREDITED
                && today.equals(p.decidedAt().toLocalDate())).count());
        model.addAttribute("failedWithdrawals", payouts.failedWithdrawals());
        model.addAttribute("payouts", all.stream().limit(5).toList());
        return "officer/dashboard";
    }

    @GetMapping("/officer/payouts")
    public String officerList(@ModelAttribute PayoutFilter filter, BindingResult errors,
            @RequestParam(defaultValue = "false") boolean mine,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model, HttpServletResponse response) {
        list(model, mine ? me.getId() : null, true, filter, errors, response);
        model.addAttribute("mine", mine);
        return "payout/officer-list";
    }

    @GetMapping("/payouts")
    public String customerList(@ModelAttribute PayoutFilter filter, BindingResult errors,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model, HttpServletResponse response) {
        list(model, me.getId(), false, filter, errors, response);
        return "payout/customer-list";
    }

    private void list(Model model, Long userId, boolean officer, PayoutFilter filter, BindingResult errors,
            HttpServletResponse response) {
        model.addAttribute("types", Type.values());
        model.addAttribute("statuses", Status.values());
        if (errors.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", "Choose a valid payout type and status, and enter dates as YYYY-MM-DD.");
            model.addAttribute("payouts", List.of());
            return;
        }

        model.addAttribute("payouts", payouts.findAll().stream()
                .filter(p -> userId == null || userId.equals(officer ? p.makerId() : p.policy().customerId()))
                .filter(p -> filter.type() == null || p.type() == filter.type())
                .filter(p -> filter.status() == null || p.status() == filter.status())
                .filter(p -> filter.from() == null || !p.createdAt().toLocalDate().isBefore(filter.from()))
                .filter(p -> filter.to() == null || !p.createdAt().toLocalDate().isAfter(filter.to()))
                .toList());
    }

    @GetMapping("/officer/approvals")
    public String approvals(Model model) {
        model.addAttribute("payouts", payouts.findAll().stream()
                .filter(p -> p.status() == Status.PENDING_APPROVAL).toList());
        return "payout/approvals";
    }

    @GetMapping("/officer/payouts/{no}")
    public String officerDetail(@PathVariable String no,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        Payout payout = payouts.find(no);
        boolean own = payout.makerId().equals(me.getId());
        model.addAttribute("payout", payout);
        model.addAttribute("canEdit", own && payout.status() == Status.PENDING_APPROVAL);
        model.addAttribute("canReview", !own && payout.status() == Status.PENDING_APPROVAL);
        return "payout/officer-detail";
    }

    @GetMapping("/payouts/{no}")
    public String customerDetail(@PathVariable String no,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        model.addAttribute("payout", payouts.findForCustomer(no, me.getId()));
        return "payout/customer-detail";
    }

    @GetMapping({"/officer/payouts/new", "/officer/payouts/{no}/edit"})
    public String form(@PathVariable(required = false) String no, @RequestParam(required = false) String policyNumber,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model, RedirectAttributes flash) {
        Payout existing = no == null ? null : payouts.find(no);
        if (existing != null && (!existing.makerId().equals(me.getId())
                || existing.status() != Status.PENDING_APPROVAL)) {
            flash.addFlashAttribute("error", "Only the maker can edit a payout awaiting approval.");
            return "redirect:/officer/payouts/" + no;
        }

        if (!model.containsAttribute("fields")) {
            model.addAttribute("fields", existing == null ? Map.of() : fields(PayoutForm.from(existing)));
        }
        Map<?, ?> formFields = (Map<?, ?>) model.getAttribute("fields");
        String policyKey = policyNumber == null ? (String) formFields.get("policyNumber") : policyNumber;
        model.addAttribute("policyNumber", policyKey);
        model.addAttribute("policy", payouts.findPolicy(policyKey).orElse(null));
        model.addAttribute("types", Type.values());
        model.addAttribute("channels", Channel.values());
        model.addAttribute("no", no);
        return "payout/form";
    }

    @PostMapping({"/officer/payouts/new", "/officer/payouts/{no}/edit"})
    public String save(@PathVariable(required = false) String no, @Valid @ModelAttribute PayoutForm form,
            BindingResult errors, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            HttpServletRequest request, RedirectAttributes flash) {
        if (!errors.hasErrors()) {
            try {
                Payout payout = payouts.save(no, me.getId(), form);
                flash.addFlashAttribute("success", payout.no() + " submitted for approval.");
                return "redirect:/officer/payouts/" + payout.no();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                flash.addFlashAttribute("error", ex.getMessage());
            }
        } else {
            flash.addFlashAttribute("error", "Choose a valid policy, type and channel, enter a positive amount with up to "
                    + "two decimal places and ten whole digits, and limit remarks to 500 characters.");
        }
        Map<String, String> entered = new LinkedHashMap<>();
        for (String name : List.of("policyNumber", "type", "amount", "channel", "remarks")) {
            entered.put(name, request.getParameter(name));
        }
        flash.addFlashAttribute("fields", entered);
        return "redirect:/officer/payouts/" + (no == null ? "new" : no + "/edit");
    }

    @PostMapping("/officer/payouts/{no}/approve")
    public String approve(@PathVariable String no, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            RedirectAttributes flash) {
        return decide(no, me.getId(), true, null, flash);
    }

    @PostMapping("/officer/payouts/{no}/reject")
    public String reject(@PathVariable String no, @RequestParam(required = false) String reason,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, RedirectAttributes flash) {
        return decide(no, me.getId(), false, reason, flash);
    }

    private String decide(String no, Long checkerId, boolean approve, String reason, RedirectAttributes flash) {
        try {
            Payout payout = payouts.decide(no, checkerId, approve, reason);
            String message = switch (payout.status()) {
                case CREDITED -> "Payout credited to the wallet.";
                case SENT_TO_BANK -> "Payout sent to the bank in simulation.";
                case REJECTED -> "Payout rejected.";
                default -> throw new IllegalStateException("Unexpected payout decision.");
            };
            flash.addFlashAttribute("success", message);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/officer/payouts/" + no;
    }

    private Map<String, String> fields(PayoutForm form) {
        return Map.of("policyNumber", form.policyNumber(), "type", form.type().name(),
                "amount", form.amount().toPlainString(), "channel", form.channel().name(),
                "remarks", form.remarks() == null ? "" : form.remarks());
    }

    public record PayoutFilter(Type type, Status status, LocalDate from, LocalDate to) { }
}
