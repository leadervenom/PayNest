package com.paynest.paynest.donation.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.donation.model.Charity;

public interface DonationService {

    List<Charity> findAllActiveCharities();

    List<Charity> findAllCharities();

    Optional<Charity> findCharityById(Long id);

    BigDecimal getRaisedAmount(Long charityId);

    int getProgressPercentage(Long charityId);
}