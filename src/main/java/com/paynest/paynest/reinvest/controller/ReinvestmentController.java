
package com.paynest.paynest.reinvest.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.service.ReinvestmentService;

@Controller
@RequestMapping("/reinvest")
public class ReinvestmentController {

    private final ReinvestmentService reinvestmentService;

    public ReinvestmentController(
            ReinvestmentService reinvestmentService) {
        this.reinvestmentService = reinvestmentService;
    }

    // Product catalogue
    @GetMapping
    public String catalogue(Model model) {

        model.addAttribute("products",
                reinvestmentService.findAllActiveProducts());

        return "reinvest/catalogue";
    }

    // Product detail
    @GetMapping("/products/{code}")
    public String productDetail(@PathVariable("code") String code,
                                Model model) {

        Product product = reinvestmentService.findProductByCode(code)
                .orElseThrow(() -> new NotFoundException(
                        "Product " + code + " not found"));

        model.addAttribute("product", product);

        return "reinvest/product-detail";
    }
}
