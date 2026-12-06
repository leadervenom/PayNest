
package com.paynest.paynest.reinvest.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.reinvest.model.Product;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private static final List<String> CATEGORIES = List.of(
            "LIFE",
            "GENERAL",
            "FAMILY_TAKAFUL",
            "GENERAL_TAKAFUL");

    // PAYN-40: Product list

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String status,
            Model model) {

        String keyword = search.trim()
                .toLowerCase(Locale.ROOT);

        List<Product> products = DemoData.PRODUCTS.stream()

                .filter(p -> keyword.isEmpty()
                        || p.getName().toLowerCase(Locale.ROOT)
                                .contains(keyword)
                        || p.getCode().toLowerCase(Locale.ROOT)
                                .contains(keyword))

                .filter(p -> category.isEmpty()
                        || category.equals(p.getCategory()))

                .filter(p -> status.isEmpty()
                        || ("ACTIVE".equals(status)
                                && p.isActive())
                        || ("INACTIVE".equals(status)
                                && !p.isActive()))

                .toList();

        long activeCount = DemoData.PRODUCTS.stream()
                .filter(Product::isActive)
                .count();

        model.addAttribute("products", products);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        model.addAttribute("status", status);

        model.addAttribute("totalProducts",
                DemoData.PRODUCTS.size());

        model.addAttribute("activeCount", activeCount);

        model.addAttribute("inactiveCount",
                DemoData.PRODUCTS.size() - activeCount);

        return "admin/products/list";
    }

    // Add product form

    @GetMapping("/new")
    public String newProduct(Model model) {

        Product product = new Product();
        product.setActive(true);

        model.addAttribute("product", product);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("editing", false);

        return "admin/products/form";
    }

    // Edit product form

    @GetMapping("/{id}/edit")
    public String editProduct(
            @PathVariable("id") Long id,
            Model model) {

        Product product = findProduct(id);

        model.addAttribute("product", product);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("editing", true);

        return "admin/products/form";
    }

    // Simulate creating a product

    @PostMapping("/new")
    public String createProduct(
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam BigDecimal annualPremium,
            @RequestParam(defaultValue = "false")
            boolean active,
            RedirectAttributes ra) {

        String error = validateProduct(
                null, code, name, category,
                description, annualPremium);

        if (error != null) {

            ra.addFlashAttribute("error", error);

            return "redirect:/admin/products/new";
        }

        ra.addFlashAttribute("success",
                "Demo product created successfully: "
                        + name
                        + ". No permanent changes were made.");

        return "redirect:/admin/products";
    }

    // Simulate updating a product

    @PostMapping("/{id}/edit")
    public String updateProduct(
            @PathVariable("id") Long id,
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam BigDecimal annualPremium,
            @RequestParam(defaultValue = "false")
            boolean active,
            RedirectAttributes ra) {

        findProduct(id);

        String error = validateProduct(
                id, code, name, category,
                description, annualPremium);

        if (error != null) {

            ra.addFlashAttribute("error", error);

            return "redirect:/admin/products/"
                    + id + "/edit";
        }

        ra.addFlashAttribute("success",
                "Demo product updated successfully: "
                        + name
                        + ". No permanent changes were made.");

        return "redirect:/admin/products";
    }

    // Simulate changing product status

    @PostMapping("/{id}/toggle")
    public String toggleStatus(
            @PathVariable("id") Long id,
            RedirectAttributes ra) {

        Product product = findProduct(id);

        String newStatus = product.isActive()
                ? "inactive"
                : "active";

        ra.addFlashAttribute("success",
                "Demo status change: "
                        + product.getName()
                        + " marked as "
                        + newStatus
                        + ". No permanent changes were made.");

        return "redirect:/admin/products";
    }

    // Find an existing product

    private Product findProduct(Long id) {

        return DemoData.PRODUCTS.stream()

                .filter(p -> p.getId().equals(id))

                .findFirst()

                .orElseThrow(() ->
                        new NotFoundException(
                                "Product not found"));
    }

    // Validate product information

    private String validateProduct(
            Long id,
            String code,
            String name,
            String category,
            String description,
            BigDecimal annualPremium) {

        if (code == null || code.isBlank()) {
            return "Product code is required.";
        }

        if (code.length() > 30) {
            return "Product code is too long.";
        }

        if (name == null || name.isBlank()) {
            return "Product name is required.";
        }

        if (name.length() > 150) {
            return "Product name is too long.";
        }

        if (!CATEGORIES.contains(category)) {
            return "Please select a valid category.";
        }

        if (description == null || description.isBlank()) {
            return "Product description is required.";
        }

        if (description.length() > 1000) {
            return "Product description is too long.";
        }

        if (annualPremium == null
                || annualPremium.signum() <= 0) {

            return "Annual premium must be greater than zero.";
        }

        if (annualPremium.scale() > 2) {
            return "Annual premium must have at most two decimal places.";
        }

        boolean duplicateCode = DemoData.PRODUCTS.stream()

                .anyMatch(p ->
                        p.getCode().equalsIgnoreCase(code.trim())
                        && !p.getId().equals(id));

        if (duplicateCode) {
            return "Product code already exists.";
        }

        return null;
    }
}
