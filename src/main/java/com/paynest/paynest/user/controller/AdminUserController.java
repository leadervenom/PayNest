package com.paynest.paynest.user.controller;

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
import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.compliance.service.AuditService;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.model.UserForm;
import com.paynest.paynest.user.service.UserService;

import jakarta.validation.Valid;

/**
 * Admin dashboard and user management. ADMIN role only: AuthFilter blocks /admin/** for others.
 * Owner: Member A (Sai), M1.
 *
 *   GET  /admin/dashboard              counts + newest users
 *   GET  /admin/users                  list, with ?q=&role=&status= filters
 *   GET  /admin/users/{id}             one user's details
 *   GET  /admin/users/new              empty form      POST same URL: create
 *   GET  /admin/users/{id}/edit        filled form     POST same URL: save
 *   POST /admin/users/{id}/lock        lock account    POST .../unlock: unlock
 */
@Controller
@RequestMapping("/admin")
public class AdminUserController {

	private final UserService userService;
	private final AuditService auditService;   // Member C's contract: every change is logged (BR-10)

	public AdminUserController(UserService userService, AuditService auditService) {
		this.userService = userService;
		this.auditService = auditService;
	}

	// ------------------------------------------------------------------ dashboard

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("totalUsers", userService.findAll().size());
		model.addAttribute("customerCount", userService.countByRole(Role.CUSTOMER));
		model.addAttribute("officerCount", userService.countByRole(Role.OFFICER));
		model.addAttribute("adminCount", userService.countByRole(Role.ADMIN));
		model.addAttribute("lockedCount", userService.countByStatus("LOCKED"));
		model.addAttribute("newestUsers", userService.newest(5));
		return "admin/dashboard";
	}

	// ------------------------------------------------------------------ list + detail

	/**
	 * The filters arrive as query parameters, e.g. /admin/users?q=lim&role=ADMIN&status=ACTIVE.
	 * required = false: each one may be missing. An empty role ("All roles") becomes null.
	 * We send the filters back to the JSP so the boxes keep what the admin typed.
	 */
	@GetMapping("/users")
	public String list(@RequestParam(required = false) String q,
			@RequestParam(required = false) Role role,
			@RequestParam(required = false) String status, Model model) {
		model.addAttribute("users", userService.search(q, role, status));
		model.addAttribute("q", q);
		model.addAttribute("role", role);
		model.addAttribute("status", status);
		model.addAttribute("roles", Role.values());   // for the role dropdown
		return "admin/users/list";
	}

	/** @PathVariable takes the {id} part of the URL, e.g. /admin/users/3 -> id = 3. */
	@GetMapping("/users/{id}")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("user", loadUser(id));
		return "admin/users/detail";
	}

	// ------------------------------------------------------------------ create

	@GetMapping("/users/new")
	public String newForm(Model model) {
		UserForm form = new UserForm();
		form.setRole(Role.OFFICER);   // admins mostly create staff accounts; customers self-register
		model.addAttribute("userForm", form);
		model.addAttribute("roles", Role.values());
		return "admin/users/form";
	}

	@PostMapping("/users/new")
	public String create(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("userForm") UserForm form, BindingResult bindingResult,
			Model model, RedirectAttributes ra) {

		form.setId(null);   // a "new" form must never carry an id, even if someone adds one to the request
		if (form.getPassword() == null || form.getPassword().isBlank()) {
			bindingResult.rejectValue("password", "required", "Set a starting password (at least 8 characters).");
		}
		checkUnique(form, bindingResult);

		if (bindingResult.hasErrors()) {
			model.addAttribute("roles", Role.values());
			return "admin/users/form";
		}

		User created = userService.createByAdmin(form);
		auditService.log(me.getId(), "USER_CREATED", "USER", String.valueOf(created.getId()),
				created.getRole() + " " + created.getEmail());
		ra.addFlashAttribute("success", "User " + created.getFullName() + " created.");
		return "redirect:/admin/users/" + created.getId();
	}

	// ------------------------------------------------------------------ edit

	@GetMapping("/users/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		model.addAttribute("userForm", UserForm.from(loadUser(id)));
		model.addAttribute("roles", Role.values());
		return "admin/users/form";
	}

	@PostMapping("/users/{id}/edit")
	public String update(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			@Valid @ModelAttribute("userForm") UserForm form, BindingResult bindingResult,
			Model model, RedirectAttributes ra) {

		loadUser(id);    // 404 if the id doesn't exist
		form.setId(id);  // trust the URL, not a hidden field
		checkUnique(form, bindingResult);
		// An admin who removes their own ADMIN role would lock themselves out of this page.
		if (id.equals(me.getId()) && form.getRole() != Role.ADMIN) {
			bindingResult.rejectValue("role", "self", "You can't remove your own admin role.");
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute("roles", Role.values());
			return "admin/users/form";
		}

		User updated = userService.updateByAdmin(id, form);
		auditService.log(me.getId(), "USER_UPDATED", "USER", String.valueOf(id),
				updated.getRole() + " " + updated.getEmail());
		ra.addFlashAttribute("success", "Changes to " + updated.getFullName() + " saved.");
		return "redirect:/admin/users/" + id;
	}

	// ------------------------------------------------------------------ lock / unlock

	/** POST, not GET: a change must never happen just by opening a link. */
	@PostMapping("/users/{id}/lock")
	public String lock(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			RedirectAttributes ra) {
		User user = loadUser(id);
		if (id.equals(me.getId())) {
			ra.addFlashAttribute("error", "You can't lock your own account.");
			return "redirect:/admin/users/" + id;
		}
		userService.setStatus(id, "LOCKED");
		auditService.log(me.getId(), "USER_LOCKED", "USER", String.valueOf(id), user.getEmail());
		ra.addFlashAttribute("success", user.getFullName() + " is locked and can no longer log in.");
		return "redirect:/admin/users/" + id;
	}

	@PostMapping("/users/{id}/unlock")
	public String unlock(@PathVariable Long id, @SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me,
			RedirectAttributes ra) {
		User user = loadUser(id);
		userService.setStatus(id, "ACTIVE");
		auditService.log(me.getId(), "USER_UNLOCKED", "USER", String.valueOf(id), user.getEmail());
		ra.addFlashAttribute("success", user.getFullName() + " is active again.");
		return "redirect:/admin/users/" + id;
	}

	// ------------------------------------------------------------------ helpers

	/** Email and NRIC must belong to one person only. form.getId() is null for new users. */
	private void checkUnique(UserForm form, BindingResult bindingResult) {
		if (form.getEmail() != null && userService.emailUsedByOther(form.getEmail(), form.getId())) {
			bindingResult.rejectValue("email", "taken", "Another user already has this email.");
		}
		if (form.getNric() != null && userService.nricUsedByOther(form.getNric(), form.getId())) {
			bindingResult.rejectValue("nric", "taken", "Another user already has this NRIC.");
		}
	}

	private User loadUser(Long id) {
		return userService.findById(id).orElseThrow(() -> new NotFoundException("User " + id + " not found"));
	}
}
