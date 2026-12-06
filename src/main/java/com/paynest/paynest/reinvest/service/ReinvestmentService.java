
package com.paynest.paynest.reinvest.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.reinvest.model.Product;

public interface ReinvestmentService {

    List<Product> findAllActiveProducts();

    Optional<Product> findProductByCode(String code);
}
