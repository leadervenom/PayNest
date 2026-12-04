package com.paynest.paynest.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.user.model.RegisterForm;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.service.AuthService;
import com.paynest.paynest.user.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * Login, demo login, logout, register and forgot password (the public pages of M1).
 * Owner: Member A (Sai), M1.
 */
@Controller
public class AuthController {

	private final AuthService authService;
	private final UserService userService;

	// Spring creates this controller and passes in ("injects") the two services automatically.
	public AuthController(AuthService authService, UserService userService) {
		this.authService = authService;
		this.userService = userService;
	}

	// ------------------------------------------------------------------ Register

	/** Shows the empty Register form. The JSP binds its inputs to the "registerForm" object. */
	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("registerForm", new RegisterForm());
		return "auth/register";                       // -> /WEB-INF/views/auth/register.jsp
	}

	/**
	 * Handles the submitted Register form.
	 * 1. @Valid checks the annotations in RegisterForm; problems go into bindingResult.
	 * 2. We add the checks that need data (password match, email/NRIC already used).
	 * 3. Any error: show the same page again with the messages (nothing is saved).
	 * 4. No errors: save, then REDIRECT to /login (post-redirect-get, so refresh can't submit twice).
	 */
	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult bindingResult,
			RedirectAttributes ra) {

		if (form.getConfirmPassword() != null && !form.getConfirmPassword().equals(form.getPassword())) {
			bindingResult.rejectValue("confirmPassword", "mismatch", "The two passwords do not match.");
		}
		if (userService.emailExists(form.getEmail())) {
			bindingResult.rejectValue("email", "taken", "This email is already registered. Try logging in.");
		}
		if (form.getNric() != null && userService.nricExists(form.getNric())) {
			bindingResult.rejectValue("nric", "taken", "An account already exists for this NRIC.");
		}

		if (bindingResult.hasErrors()) {
			return "auth/register";                   // same page, inputs kept, errors shown
		}

		User user = userService.register(form);
		ra.addFlashAttribute("success", "Registration successful. You can now log in, " + user.getFullName() + ".");
		ra.addFlashAttribute("email", user.getEmail());   // pre-fills the email box on the login page
		return "redirect:/login";
	}

	// ------------------------------------------------------------------ Forgot password

	@GetMapping("/forgot-password")
	public String forgotPasswordPage() {
		return "auth/forgot-password";
	}

	/**
	 * Phase 1: no email is really sent (real email is out of scope), so we only show a message.
	 * The message is the same whether or not the email exists, so attackers can't use this page
	 * to find out who has an account.
	 */
	@PostMapping("/forgot-password")
	public String forgotPassword(@RequestParam String email, RedirectAttributes ra) {
		ra.addFlashAttribute("success",
				"If an account exists for " + email.trim() + ", a reset link has been sent (simulated).");
		return "redirect:/login";
	}

	/** "/" sends you to your home page if logged in, otherwise to the login page. */
	@GetMapping("/")
	public String root(HttpSession session) {
		CurrentUser me = (CurrentUser) session.getAttribute(CurrentUser.SESSION_KEY);
		return me == null ? "redirect:/login" : "redirect:" + me.getRole().getHomePath();
	}

	@GetMapping("/login")
	public String loginPage(HttpSession session, Model model) {
		CurrentUser me = (CurrentUser) session.getAttribute(CurrentUser.SESSION_KEY);
		if (me != null) {
			return "redirect:" + me.getRole().getHomePath();
		}
		model.addAttribute("demoUsers", DemoData.USERS);
		return "auth/login";
	}

	@PostMapping("/login")
	public String login(@RequestParam String email, @RequestParam String password,
			HttpServletRequest request, RedirectAttributes ra) {
		return authService.authenticate(email, password)
				.map(user -> startSession(user, request, ra))
				.orElseGet(() -> {
					ra.addFlashAttribute("error", "Wrong email or password. Please try again.");
					ra.addFlashAttribute("email", email);
					return "redirect:/login";
				});
	}

	/** Phase 1 only: one-click login as a demo account. Remove in Phase 2. */
	@PostMapping("/demo-login")
	public String demoLogin(@RequestParam String email, HttpServletRequest request, RedirectAttributes ra) {
		return authService.findDemoUser(email)
				.map(user -> startSession(user, request, ra))
				.orElse("redirect:/login");
	}

	@PostMapping("/logout")
	public String logout(HttpServletRequest request, RedirectAttributes ra) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		ra.addFlashAttribute("success", "You have logged out.");
		return "redirect:/login";
	}

	/** New session on every login (prevents session fixation), then go to the role's home page. */
	private String startSession(User user, HttpServletRequest request, RedirectAttributes ra) {
		HttpSession old = request.getSession(false);
		if (old != null) {
			old.invalidate();
		}
		HttpSession session = request.getSession(true);
		session.setAttribute(CurrentUser.SESSION_KEY,
				new CurrentUser(user.getId(), user.getFullName(), user.getEmail(), user.getRole()));
		ra.addFlashAttribute("success", "Welcome back, " + user.getFullName() + ".");
		return "redirect:" + user.getRole().getHomePath();
	}
}
