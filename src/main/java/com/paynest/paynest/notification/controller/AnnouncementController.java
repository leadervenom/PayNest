package com.paynest.paynest.notification.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.notification.model.Announcement;
import com.paynest.paynest.notification.model.AnnouncementForm;
import com.paynest.paynest.notification.service.AnnouncementService;

import jakarta.validation.Valid;

/**
 * Admin announcements. ADMIN only (AuthFilter blocks /admin/** for other roles).
 * Owner: Member A (Sai), M7.
 *
 *   GET  /admin/announcements              list
 *   GET  /admin/announcements/new          empty form        POST: save draft or publish now
 *   GET  /admin/announcements/{id}/edit    edit a DRAFT      POST: save draft or publish now
 *   POST /admin/announcements/{id}/publish publish a draft from the list
 *
 * The form has two submit buttons with name="action": value "draft" or "publish".
 */
@Controller
@RequestMapping("/admin/announcements")
public class AnnouncementController {

	private final AnnouncementService announcementService;
	private final AuditService auditService;

	public AnnouncementController(AnnouncementService announcementService, AuditService auditService) {
		this.announcementService = announcementService;
		this.auditService = auditService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("announcements", announcementService.findAll());
		return "admin/announcements/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("announcementForm", new AnnouncementForm());
		return "admin/announcements/form";
	}

	@PostMapping("/new")
	public String create(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("announcementForm") AnnouncementForm form, BindingResult bindingResult,
			@RequestParam(defaultValue = "draft") String action, RedirectAttributes ra) {
		form.setId(null);
		if (bindingResult.hasErrors()) {
			return "admin/announcements/form";
		}
		Announcement a = announcementService.create(form, me.getFullName());
		auditService.log(me.getId(), "ANNOUNCEMENT_CREATED", "ANNOUNCEMENT", String.valueOf(a.getId()), a.getTitle());
		return afterSave(me, a, action, ra);
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
		Announcement a = load(id);
		if (!a.isDraft()) {
			ra.addFlashAttribute("error", "\"" + a.getTitle() + "\" was already sent and can't be edited.");
			return "redirect:/admin/announcements";
		}
		model.addAttribute("announcementForm", AnnouncementForm.from(a));
		return "admin/announcements/form";
	}

	@PostMapping("/{id}/edit")
	public String update(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("announcementForm") AnnouncementForm form, BindingResult bindingResult,
			@RequestParam(defaultValue = "draft") String action, RedirectAttributes ra) {
		Announcement existing = load(id);
		if (!existing.isDraft()) {
			ra.addFlashAttribute("error", "\"" + existing.getTitle() + "\" was already sent and can't be edited.");
			return "redirect:/admin/announcements";
		}
		form.setId(id);
		if (bindingResult.hasErrors()) {
			return "admin/announcements/form";
		}
		Announcement a = announcementService.update(id, form);
		auditService.log(me.getId(), "ANNOUNCEMENT_UPDATED", "ANNOUNCEMENT", String.valueOf(id), a.getTitle());
		return afterSave(me, a, action, ra);
	}

	@PostMapping("/{id}/publish")
	public String publish(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			RedirectAttributes ra) {
		Announcement a = load(id);
		if (!a.isDraft()) {
			ra.addFlashAttribute("error", "\"" + a.getTitle() + "\" was already sent.");
			return "redirect:/admin/announcements";
		}
		return afterSave(me, a, "publish", ra);
	}

	// ------------------------------------------------------------------ helpers

	/** Either keep it as a draft, or publish it now; then go back to the list with a message. */
	private String afterSave(CurrentUser me, Announcement a, String action, RedirectAttributes ra) {
		if ("publish".equals(action)) {
			int count = announcementService.publish(a.getId());
			auditService.log(me.getId(), "ANNOUNCEMENT_PUBLISHED", "ANNOUNCEMENT", String.valueOf(a.getId()),
					a.getAudience() + " -> " + count + " users");
			ra.addFlashAttribute("success", "\"" + a.getTitle() + "\" sent to " + count + " user(s).");
		} else {
			ra.addFlashAttribute("success", "\"" + a.getTitle() + "\" saved as a draft.");
		}
		return "redirect:/admin/announcements";
	}

	private Announcement load(Long id) {
		return announcementService.findById(id)
				.orElseThrow(() -> new NotFoundException("Announcement " + id + " not found"));
	}
}
