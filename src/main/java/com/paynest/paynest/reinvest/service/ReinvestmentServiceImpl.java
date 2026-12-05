
package com.paynest.paynest.reinvest.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.reinvest.model.Product;

@Service
public class ReinvestmentServiceImpl implements ReinvestmentService {

    @Override
    public List<Product> findAllActiveProducts() {
        return DemoData.PRODUCTS.stream()
                .filter(Product::isActive)
                .toList();
    }

    @Override
    public Optional<Product> findProductByCode(String code) {
        return DemoData.PRODUCTS.stream()
                .filter(Product::isActive)
                .filter(p -> p.getCode().equalsIgnoreCase(code))
                .findFirst();
    }
}
