package com.paynest.paynest.compliance.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.compliance.model.AuditEntry;
import com.paynest.paynest.compliance.model.BnmReport;
import com.paynest.paynest.compliance.model.DiscrepancyCase;
import com.paynest.paynest.compliance.model.UnclaimedFund.AgingGroup;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.compliance.service.ComplianceService;

@Controller
@RequestMapping("/compliance")
public class ComplianceController {
    private static final String DEMO_MONTH = "2026-11";

    private final ComplianceService compliance;
    private final AuditService audit;

    public ComplianceController(ComplianceService compliance, AuditService audit) {
        this.compliance = compliance;
        this.audit = audit;
    }

    @GetMapping("/reconciliation")
    public String reconciliation(Model model) {
        model.addAttribute("runs", compliance.runs());
        return "compliance/reconciliation-list";
    }

    @PostMapping("/reconciliation/run")
    public String runToday(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, RedirectAttributes flash) {
        var run = compliance.runToday(me.getId());
        flash.addFlashAttribute("success", "Reconciliation completed. Discrepancies found: " + run.mismatches().size() + ".");
        return "redirect:/compliance/reconciliation/" + run.id();
    }

    @GetMapping("/reconciliation/{id}")
    public String reconciliationDetail(@PathVariable long id, Model model) {
        model.addAttribute("run", compliance.run(id));
        model.addAttribute("relatedCases", casesForRun(id));
        return "compliance/reconciliation-detail";
    }

    @GetMapping("/cases")
    public String cases(@RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("cases", compliance.cases().stream()
                .filter(c -> status.isBlank() || c.status().equals(status)).toList());
        model.addAttribute("status", status);
        return "compliance/cases";
    }

    @GetMapping("/cases/new")
    public String newCase(@RequestParam long runId, @RequestParam(required = false) String payoutNo, Model model) {
        var run = compliance.run(runId);
        var taken = casesForRun(runId).stream().map(DiscrepancyCase::payoutNo).toList();
        model.addAttribute("run", run);
        model.addAttribute("available", run.mismatches().stream().map(m -> m.payoutNo()).distinct()
                .filter(no -> !taken.contains(no)).toList());
        model.addAttribute("payoutNo", payoutNo);
        return "compliance/case-form";
    }

    @PostMapping("/cases/new")
    public String createCase(@RequestParam long runId, @RequestParam String payoutNo,
            @RequestParam String description, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            RedirectAttributes flash) {
        try {
            var created = compliance.createCase(runId, payoutNo, description, me.getId());
            flash.addFlashAttribute("success", "Case #" + created.id() + " opened.");
            return "redirect:/compliance/cases/" + created.id() + "/edit";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            flash.addFlashAttribute("enteredDescription", description);
            flash.addAttribute("runId", runId);
            flash.addAttribute("payoutNo", payoutNo);
            return "redirect:/compliance/cases/new";
        }
    }

    @GetMapping("/cases/{id}/edit")
    public String editCase(@PathVariable long id, Model model) {
        var record = compliance.findCase(id);
        model.addAttribute("record", record);
        model.addAttribute("run", compliance.run(record.runId()));
        return "compliance/case-form";
    }

    @PostMapping("/cases/{id}/edit")
    public String updateCase(@PathVariable long id, @RequestParam String description,
            @RequestParam(defaultValue = "false") boolean resolve, @RequestParam(defaultValue = "") String resolution,
            @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, RedirectAttributes flash) {
        try {
            compliance.updateCase(id, description, resolve ? resolution : null, me.getId());
            flash.addFlashAttribute("success", resolve ? "Case resolved." : "Case updated.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            flash.addFlashAttribute("enteredDescription", description);
            flash.addFlashAttribute("enteredResolution", resolution);
        }
        return "redirect:/compliance/cases/" + id + "/edit";
    }

    @GetMapping("/unclaimed")
    public String unclaimed(Model model) {
        model.addAttribute("funds", compliance.unclaimed());
        model.addAttribute("today", compliance.today());
        model.addAttribute("agingGroups", AgingGroup.values());
        return "compliance/unclaimed";
    }

    @PostMapping("/unclaimed/{id}/remind")
    public String remind(@PathVariable long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
            RedirectAttributes flash) {
        try {
            compliance.remind(id, me.getId());
            flash.addFlashAttribute("success", "In-app reminder sent.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/compliance/unclaimed";
    }

    @GetMapping("/audit-log")
    public String auditLog(@RequestParam(required = false) Long actor, @RequestParam(defaultValue = "") String action,
            @RequestParam(defaultValue = "") String entity, @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to, Model model) {
        List<AuditEntry> entries = audit.findAll();
        model.addAttribute("actorNames", DemoData.USERS.stream().collect(Collectors.toMap(
                user -> user.getId(), user -> user.getFullName())));
        model.addAttribute("actors", entries.stream().map(AuditEntry::actorId).filter(id -> id != null).distinct().sorted().toList());
        model.addAttribute("actions", entries.stream().map(AuditEntry::action).distinct().sorted().toList());
        model.addAttribute("entities", entries.stream().map(AuditEntry::entityType).distinct().sorted().toList());
        model.addAttribute("entries", entries.stream()
                .filter(entry -> actor == null || actor.equals(entry.actorId()))
                .filter(entry -> action.isBlank() || action.equals(entry.action()))
                .filter(entry -> entity.isBlank() || entity.equals(entry.entityType()))
                .filter(entry -> from == null || !entry.occurredAt().toLocalDate().isBefore(from))
                .filter(entry -> to == null || !entry.occurredAt().toLocalDate().isAfter(to)).toList());
        return "compliance/audit-log";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("demoMonth", DEMO_MONTH);
        model.addAttribute("currentMonth", YearMonth.from(compliance.today()).toString());
        return "compliance/reports";
    }

    @GetMapping("/reports/bnm")
    public String bnm(@RequestParam(defaultValue = DEMO_MONTH) String month, Model model) {
        model.addAttribute("report", monthlyReport(month));
        return "compliance/bnm-report";
    }

    @GetMapping("/reports/bnm/export")
    public ResponseEntity<String> export(@RequestParam(defaultValue = DEMO_MONTH) String month) {
        BnmReport report = monthlyReport(month);
        StringBuilder csv = new StringBuilder("Month,Metric,Category,Amount (RM)\r\n");
        report.payoutsByType().forEach((type, amount) -> csv.append(report.month()).append(",Payouts,")
                .append(type).append(',').append(amount.toPlainString()).append("\r\n"));
        csv.append(report.month()).append(",Wallet float,Total,").append(report.walletFloat().toPlainString()).append("\r\n");
        csv.append(report.month()).append(",Withdrawals,Gross,").append(report.withdrawals().toPlainString()).append("\r\n");
        csv.append(report.month()).append(",Withdrawals,Reversals,").append(report.reversals().toPlainString()).append("\r\n");
        csv.append(report.month()).append(",Unclaimed funds,Outstanding,").append(report.unclaimed().toPlainString()).append("\r\n");
        return ResponseEntity.ok().contentType(new MediaType("text", "csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("paynest-bnm-" + report.month() + ".csv").build().toString())
                .body(csv.toString());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> reportError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<String> invalidParameter() {
        return ResponseEntity.badRequest().body("Check the requested ID or filter values.");
    }

    private BnmReport monthlyReport(String month) {
        try {
            YearMonth selected = YearMonth.parse(month);
            if (selected.isAfter(YearMonth.from(compliance.today()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a month up to the current month.");
            }
            return compliance.report(selected);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the month as YYYY-MM.");
        }
    }

    private List<DiscrepancyCase> casesForRun(long id) {
        return compliance.cases().stream().filter(c -> c.runId() == id).toList();
    }
}
