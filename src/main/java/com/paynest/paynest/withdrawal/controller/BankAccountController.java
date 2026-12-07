package com.paynest.paynest.withdrawal.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.BankAccountForm;
import com.paynest.paynest.withdrawal.service.BankAccountService;

import jakarta.validation.Valid;

/**
 * Customer bank accounts. CUSTOMER only (AuthFilter). Owner: Member B (Heba),
 * M4.
 *
 * GET /bank-accounts list
 * GET /bank-accounts/new empty form POST: save
 * GET /bank-accounts/{id}/edit edit form POST: save (bank and holder name only)
 * POST /bank-accounts/{id}/default make it the default account
 * POST /bank-accounts/{id}/delete remove it (confirmed in a modal on the list
 * page)
 */
@Controller
@RequestMapping("/bank-accounts")
public class BankAccountController {

    private static final String FORM_VIEW = "withdrawal/bank-account-form";

    private final BankAccountService bankAccountService;
    private final AuditService auditService;

    public BankAccountController(BankAccountService bankAccountService, AuditService auditService) {
        this.bankAccountService = bankAccountService;
        this.auditService = auditService;
    }

    /** Available to every page of this controller as ${banks} (the drop-down). */
    @ModelAttribute("banks")
    public List<String> banks() {
        return BankAccountForm.BANKS;
    }

    @GetMapping
    public String list(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
        model.addAttribute("accounts", bankAccountService.findByUser(me.getId()));
        return "withdrawal/bank-accounts";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("bankAccountForm", new BankAccountForm());
        return FORM_VIEW;
    }

    @PostMapping("/new")
    public String create(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @Valid @ModelAttribute("bankAccountForm") BankAccountForm form, BindingResult result,
            RedirectAttributes ra) {
        form.setId(null);
        if (!result.hasFieldErrors("accountNo")
                && (form.getAccountNo() == null || form.getAccountNo().isBlank())) {
            result.rejectValue("accountNo", "required", "Enter the account number.");
        }
        checkBank(form, result);
        if (!result.hasFieldErrors("accountNo")
                && bankAccountService.isDuplicate(me.getId(), null, form.getBankName(), form.getAccountNo())) {
            result.rejectValue("accountNo", "duplicate", "You have already saved this account.");
        }
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        BankAccount a = bankAccountService.add(me.getId(), form);
        audit(me, "BANK_ACCOUNT_ADDED", a);
        ra.addFlashAttribute("success", "Bank account " + label(a) + " added.");
        return "redirect:/bank-accounts";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            Model model) {
        BankAccount a = load(me, id);
        model.addAttribute("account", a);
        model.addAttribute("bankAccountForm", BankAccountForm.from(a));
        return FORM_VIEW;
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            @Valid @ModelAttribute("bankAccountForm") BankAccountForm form, BindingResult result,
            Model model, RedirectAttributes ra) {
        BankAccount existing = load(me, id);
        form.setId(id);
        checkBank(form, result);
        if (!result.hasFieldErrors("bankName")
                && bankAccountService.isDuplicate(me.getId(), id, form.getBankName(), existing.getAccountNo())) {
            result.rejectValue("bankName", "duplicate", "You have already saved this account at that bank.");
        }
        if (result.hasErrors()) {
            model.addAttribute("account", existing);
            return FORM_VIEW;
        }
        BankAccount a = bankAccountService.update(me.getId(), id, form);
        audit(me, "BANK_ACCOUNT_UPDATED", a);
        ra.addFlashAttribute("success", "Bank account updated.");
        return "redirect:/bank-accounts";
    }

    @PostMapping("/{id}/default")
    public String makeDefault(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            RedirectAttributes ra) {
        BankAccount a = load(me, id);
        bankAccountService.setDefault(me.getId(), id);
        audit(me, "BANK_ACCOUNT_DEFAULT_SET", a);
        ra.addFlashAttribute("success", label(a) + " is now your default account.");
        return "redirect:/bank-accounts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            RedirectAttributes ra) {
        BankAccount a = load(me, id);
        bankAccountService.delete(me.getId(), id);
        audit(me, "BANK_ACCOUNT_DELETED", a);
        ra.addFlashAttribute("success", "Bank account " + label(a) + " removed.");
        return "redirect:/bank-accounts";
    }

    // ------------------------------------------------------------------ helpers

    /**
     * BR-06: only ever looks in the logged-in user's accounts; anything else is a
     * 404.
     */
    private BankAccount load(CurrentUser me, Long id) {
        return bankAccountService.findByIdForUser(me.getId(), id)
                .orElseThrow(() -> new NotFoundException("Bank account " + id + " not found"));
    }

    private void checkBank(BankAccountForm form, BindingResult result) {
        if (!result.hasFieldErrors("bankName") && !BankAccountForm.BANKS.contains(form.getBankName())) {
            result.rejectValue("bankName", "invalid", "Choose a bank from the list.");
        }
    }

    /** "Maybank ****5678": safe to show and to write in the audit log. */
    private String label(BankAccount a) {
        return a.getBankName() + " " + a.getMaskedAccountNo();
    }

    /**
     * BR-10: every state change is written to the audit log (masked number only).
     */
    private void audit(CurrentUser me, String action, BankAccount a) {
        auditService.log(me.getId(), action, "BANK_ACCOUNT", String.valueOf(a.getId()), label(a));
    }
}