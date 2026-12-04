package com.paynest.paynest.common.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * TEMPORARY home pages so every role lands somewhere real after login.
 *
 * !! When you add your real controller for one of these URLs, DELETE that method here
 * !! in the same pull request, or the app will fail to start with "Ambiguous mapping".
 */
@Controller
public class PlaceholderController {

	/** Member B (Heba): replace with WalletController -> wallet/dashboard.jsp */
	@GetMapping("/wallet")
	public String wallet(Model model) {
		return placeholder(model, "My Wallet", "wallet", "Member B (Heba)", "M2 eWallet",
				"wallet/dashboard.jsp");
	}

	/** Member C (Tarin): replace with your officer dashboard controller -> officer/dashboard.jsp */
	@GetMapping("/officer/dashboard")
	public String officerDashboard(Model model) {
		return placeholder(model, "Officer dashboard", "dashboard", "Member C (Tarin)", "M3 Payout",
				"officer/dashboard.jsp");
	}

	/** Member A (Sai): replace with AdminDashboardController -> admin/dashboard.jsp */
	@GetMapping("/admin/dashboard")
	public String adminDashboard(Model model) {
		return placeholder(model, "Admin dashboard", "dashboard", "Member A (Sai)", "M1 User & Access",
				"admin/dashboard.jsp");
	}

	private String placeholder(Model model, String title, String activeMenu, String owner,
			String module, String jsp) {
		model.addAttribute("pageTitle", title);
		model.addAttribute("activeMenu", activeMenu);
		model.addAttribute("owner", owner);
		model.addAttribute("module", module);
		model.addAttribute("jsp", jsp);
		return "common/placeholder";
	}
}
