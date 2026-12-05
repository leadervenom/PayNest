package com.paynest.paynest.payout.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.payout.model.Payout;
import com.paynest.paynest.payout.model.Payout.Policy;
import com.paynest.paynest.payout.model.PayoutForm;

public interface PayoutService {
    Optional<Policy> findPolicy(String number);
    List<Payout> findAll();
    Payout find(String no);
    Payout findForCustomer(String no, Long customerId);
    Payout save(String no, Long makerId, PayoutForm form);
    Payout decide(String no, Long checkerId, boolean approve, String reason);
    long failedWithdrawals();
    LocalDate today();
}
