package com.paynest.paynest.notification.controller;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.notification.model.Notification;
import com.paynest.paynest.notification.service.NotificationService;

/**
 * Puts the bell data (unread count + latest 5) into the model for every page,
 * so topbar.jspf can show it without each controller doing anything. Owner: Member A (Sai).
 */
@ControllerAdvice
public class NotificationBellAdvice {

	private final NotificationService notificationService;

	public NotificationBellAdvice(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@ModelAttribute("navUnreadCount")
	public long unreadCount(@SessionAttribute(name = CurrentUser.SESSION_KEY, required = false) CurrentUser me) {
		return me == null ? 0 : notificationService.countUnread(me.getId());
	}

	@ModelAttribute("navNotifications")
	public List<Notification> latest(@SessionAttribute(name = CurrentUser.SESSION_KEY, required = false) CurrentUser me) {
		return me == null ? List.of() : notificationService.latestForUser(me.getId(), 5);
	}
}
