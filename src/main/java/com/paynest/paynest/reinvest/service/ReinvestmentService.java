
package com.paynest.paynest.reinvest.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.model.Reinvestment;
import com.paynest.paynest.reinvest.model.Policy;

public interface ReinvestmentService {

    // PAYN-36: Product catalogue and details

    List<Product> findAllActiveProducts();

    Optional<Product> findProductByCode(String code);

    // PAYN-37: Checkout and receipt

    Optional<Product> findProductById(Long id);

    Optional<Reinvestment> findReinvestmentByRefNo(
            String refNo, Long userId);

    List<Reinvestment> findReinvestmentsByUserId(Long userId);

    // Policy renewal and My Policies

    List<Policy> findPoliciesByCustomerId(Long customerId);

    Optional<Policy> findPolicyById(
            Long policyId, Long customerId);
}
