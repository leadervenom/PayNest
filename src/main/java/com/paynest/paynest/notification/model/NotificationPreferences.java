package com.paynest.paynest.notification.model;

/**
 * How one customer wants to be alerted (table "notification_preferences" in Phase 2).
 * Also used directly as the form object on notification/preferences.jsp: each checkbox binds to one field.
 *
 * In-app notifications for money movements (payouts, withdrawals, reinvestments, donations) are ALWAYS on:
 * a customer must always be told when money moves. These settings only add email/SMS copies,
 * and let customers turn announcements off.
 * Owner: Member A (Sai), M7.
 */
public class NotificationPreferences {

	private Long userId;

	// defaults for a new customer
	private boolean payoutEmail = true;
	private boolean payoutSms = true;
	private boolean withdrawalEmail = true;
	private boolean withdrawalSms = false;
	private boolean activityEmail = false;      // reinvestments and donations
	private boolean announcementsInApp = true;
	private boolean announcementsEmail = false;

	public NotificationPreferences() {
	}

	/** A separate copy, so a form can't change the saved object before "Save" is pressed. */
	public NotificationPreferences copy() {
		NotificationPreferences p = new NotificationPreferences();
		p.userId = userId;
		p.payoutEmail = payoutEmail;
		p.payoutSms = payoutSms;
		p.withdrawalEmail = withdrawalEmail;
		p.withdrawalSms = withdrawalSms;
		p.activityEmail = activityEmail;
		p.announcementsInApp = announcementsInApp;
		p.announcementsEmail = announcementsEmail;
		return p;
	}

	/** Should a notification of this type also be emailed? */
	public boolean emailFor(String type) {
		return switch (type == null ? "" : type) {
			case "PAYOUT" -> payoutEmail;
			case "WITHDRAWAL" -> withdrawalEmail;
			case "REINVEST", "DONATION" -> activityEmail;
			case "ANNOUNCEMENT" -> announcementsEmail;
			default -> false;
		};
	}

	/** Should a notification of this type also go by SMS? */
	public boolean smsFor(String type) {
		return switch (type == null ? "" : type) {
			case "PAYOUT" -> payoutSms;
			case "WITHDRAWAL" -> withdrawalSms;
			default -> false;
		};
	}

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public boolean isPayoutEmail() { return payoutEmail; }
	public void setPayoutEmail(boolean payoutEmail) { this.payoutEmail = payoutEmail; }
	public boolean isPayoutSms() { return payoutSms; }
	public void setPayoutSms(boolean payoutSms) { this.payoutSms = payoutSms; }
	public boolean isWithdrawalEmail() { return withdrawalEmail; }
	public void setWithdrawalEmail(boolean withdrawalEmail) { this.withdrawalEmail = withdrawalEmail; }
	public boolean isWithdrawalSms() { return withdrawalSms; }
	public void setWithdrawalSms(boolean withdrawalSms) { this.withdrawalSms = withdrawalSms; }
	public boolean isActivityEmail() { return activityEmail; }
	public void setActivityEmail(boolean activityEmail) { this.activityEmail = activityEmail; }
	public boolean isAnnouncementsInApp() { return announcementsInApp; }
	public void setAnnouncementsInApp(boolean announcementsInApp) { this.announcementsInApp = announcementsInApp; }
	public boolean isAnnouncementsEmail() { return announcementsEmail; }
	public void setAnnouncementsEmail(boolean announcementsEmail) { this.announcementsEmail = announcementsEmail; }
}
