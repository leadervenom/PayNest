package com.paynest.paynest.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.user.model.ChangePasswordForm;
import com.paynest.paynest.user.model.ProfileForm;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * "My profile" and "Change password". Every logged-in role can use these pages.
 * Owner: Member A (Sai), M1.
 *
 * Pattern used by both pages (same as Register):
 *   GET  -> put the form object in the Model -> show the JSP
 *   POST -> validate -> errors? show the same JSP again : save, flash message, REDIRECT
 */
@Controller
@RequestMapping("/profile")             // every URL in this class starts with /profile
public class ProfileController {

	private final UserService userService;

	public ProfileController(UserService userService) {
		this.userService = userService;
	}

	// ------------------------------------------------------------------ My profile

	/**
	 * GET /profile
	 * @SessionAttribute reads "currentUser" from the session (AuthFilter guarantees it exists here).
	 * We always load the user by the SESSION id, never by an id in the URL, so nobody can
	 * open someone else's profile by changing a number.
	 */
	@GetMapping
	public String profilePage(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) {
		User user = loadUser(me);
		model.addAttribute("user", user);                          // read-only details (email, NRIC...)
		model.addAttribute("profileForm", ProfileForm.from(user)); // editable boxes, pre-filled
		return "user/profile";                                     // -> views/user/profile.jsp
	}

	/** POST /profile: save name and phone. */
	@PostMapping
	public String updateProfile(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult bindingResult,
			Model model, HttpSession session, RedirectAttributes ra) {

		if (bindingResult.hasErrors()) {
			model.addAttribute("user", loadUser(me));   // the page also needs the read-only details
			return "user/profile";
		}

		User updated = userService.updateProfile(me.getId(), form);

		// The topbar shows the name from the SESSION, so replace the session copy too.
		// CurrentUser is immutable (final fields), so we build a new one instead of changing it.
		session.setAttribute(CurrentUser.SESSION_KEY,
				new CurrentUser(updated.getId(), updated.getFullName(), updated.getEmail(), updated.getRole()));

		ra.addFlashAttribute("success", "Your profile has been updated.");
		return "redirect:/profile";
	}

	// ------------------------------------------------------------------ Change password

	/** GET /profile/password */
	@GetMapping("/password")
	public String changePasswordPage(Model model) {
		model.addAttribute("passwordForm", new ChangePasswordForm());
		return "user/change-password";
	}

	/**
	 * POST /profile/password
	 * The annotations already checked "not empty" and "8+ characters". Here we add the rules that
	 * need more than one box or the saved password.
	 */
	@PostMapping("/password")
	public String changePassword(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("passwordForm") ChangePasswordForm form, BindingResult bindingResult,
			RedirectAttributes ra) {

		User user = loadUser(me);

		// 1. Prove it's really them (someone may have walked up to an unlocked laptop).
		if (!isBlank(form.getCurrentPassword()) && !userService.passwordMatches(user, form.getCurrentPassword())) {
			bindingResult.rejectValue("currentPassword", "wrong", "Your current password is not correct.");
		}
		// 2. The two new boxes must match.
		if (!isBlank(form.getConfirmPassword()) && !form.getConfirmPassword().equals(form.getNewPassword())) {
			bindingResult.rejectValue("confirmPassword", "mismatch", "The two new passwords do not match.");
		}
		// 3. A "new" password that is the same as the old one isn't a change.
		if (!isBlank(form.getNewPassword()) && form.getNewPassword().equals(form.getCurrentPassword())) {
			bindingResult.rejectValue("newPassword", "same", "Choose a password different from your current one.");
		}

		if (bindingResult.hasErrors()) {
			return "user/change-password";   // password boxes come back empty on purpose (form:password)
		}

		userService.changePassword(me.getId(), form.getNewPassword());
		ra.addFlashAttribute("success", "Your password has been changed. Use the new one next time you log in.");
		return "redirect:/profile";
	}

	// ------------------------------------------------------------------ helpers

	private User loadUser(CurrentUser me) {
		return userService.findById(me.getId())
				.orElseThrow(() -> new NotFoundException("User " + me.getId() + " not found"));
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
