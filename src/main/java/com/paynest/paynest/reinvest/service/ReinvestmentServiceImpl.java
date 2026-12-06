
package com.paynest.paynest.reinvest.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.model.Reinvestment;
import com.paynest.paynest.reinvest.model.Policy;

@Service
public class ReinvestmentServiceImpl implements ReinvestmentService {

    // PAYN-36: Product catalogue and details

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

    // PAYN-37: Checkout and receipt

    @Override
    public Optional<Product> findProductById(Long id) {
        return DemoData.PRODUCTS.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<Reinvestment> findReinvestmentByRefNo(
            String refNo, Long userId) {

        return DemoData.REINVESTMENTS.stream()
                .filter(r -> r.getUserId().equals(userId))
                .filter(r -> r.getRefNo().equalsIgnoreCase(refNo))
                .findFirst();
    }

    @Override
    public List<Reinvestment> findReinvestmentsByUserId(Long userId) {
        return DemoData.REINVESTMENTS.stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }

    // Policy renewal and My Policies

    @Override
    public List<Policy> findPoliciesByCustomerId(Long customerId) {
        return DemoData.POLICIES.stream()
                .filter(p -> p.getCustomerId().equals(customerId))
                .toList();
    }

    @Override
    public Optional<Policy> findPolicyById(
            Long policyId, Long customerId) {

        return DemoData.POLICIES.stream()
                .filter(p -> p.getCustomerId().equals(customerId))
                .filter(p -> p.getId().equals(policyId))
                .findFirst();
    }
}
