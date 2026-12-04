package com.paynest.paynest.notification.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
import com.paynest.paynest.notification.model.Notification;
import com.paynest.paynest.notification.model.NotificationPreferences;
import com.paynest.paynest.notification.service.NotificationService;

/**
 * Notification inbox, detail and preferences. Owner: Member A (Sai), M7.
 *
 *   GET  /notifications                 inbox (?filter=unread for the Unread tab)   - every role
 *   GET  /notifications/{id}            one notification; opening it marks it read  - every role
 *   POST /notifications/read-all        mark everything read                        - every role
 *   GET  /notifications/preferences     email/SMS settings                          - CUSTOMER only (AuthFilter)
 *   POST /notifications/preferences     save them
 */
@Controller
@RequestMapping("/notifications")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	// ------------------------------------------------------------------ inbox

	@GetMapping
	public String inbox(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@RequestParam(defaultValue = "all") String filter, Model model) {
		boolean unreadOnly = "unread".equals(filter);
		model.addAttribute("notifications", unreadOnly
				? notificationService.findUnreadForUser(me.getId())
				: notificationService.findForUser(me.getId()));
		model.addAttribute("filter", unreadOnly ? "unread" : "all");
		return "notification/inbox";
	}

	/**
	 * findForUser(me.getId(), id) only finds it if it is MINE (BR-06), so changing the number in
	 * the URL to someone else's notification gives a 404, not their message.
	 */
	@GetMapping("/{id}")
	public String detail(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, @PathVariable Long id,
			Model model) {
		Notification n = notificationService.findForUser(me.getId(), id)
				.orElseThrow(() -> new NotFoundException("Notification " + id + " not found"));
		notificationService.markRead(me.getId(), id);

		// NotificationBellAdvice filled the bell BEFORE this method ran (with this one still unread),
		// so refresh those two values; otherwise the bell would show 1 too many on this page.
		model.addAttribute("navUnreadCount", notificationService.countUnread(me.getId()));
		model.addAttribute("navNotifications", notificationService.latestForUser(me.getId(), 5));
		model.addAttribute("notification", n);
		return "notification/detail";
	}

	@PostMapping("/read-all")
	public String markAllRead(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, RedirectAttributes ra) {
		notificationService.markAllRead(me.getId());
		ra.addFlashAttribute("success", "All notifications marked as read.");
		return "redirect:/notifications";
	}

	// ------------------------------------------------------------------ preferences

	@GetMapping("/preferences")
	public String preferencesPage(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
		model.addAttribute("prefs", notificationService.getPreferences(me.getId()));
		return "notification/preferences";
	}

	/**
	 * Checkboxes: a browser sends nothing for an UNticked box. form:checkbox also writes a hidden
	 * "_payoutEmail" field, which tells Spring "this box was on the page", so it sets false.
	 */
	@PostMapping("/preferences")
	public String savePreferences(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@ModelAttribute("prefs") NotificationPreferences prefs, RedirectAttributes ra) {
		notificationService.savePreferences(me.getId(), prefs);
		ra.addFlashAttribute("success", "Your notification preferences have been saved.");
		return "redirect:/notifications/preferences";
	}
}
