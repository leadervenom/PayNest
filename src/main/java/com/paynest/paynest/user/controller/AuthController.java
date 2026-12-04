package com.paynest.paynest.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Login, demo login and logout. Owner: Member A (Sai), M1.
 */
@Controller
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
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
