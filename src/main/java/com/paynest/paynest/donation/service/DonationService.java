package com.paynest.paynest.donation.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;

public interface DonationService {

    List<Charity> findAllActiveCharities();

    List<Charity> findAllCharities();

    Optional<Charity> findCharityById(Long id);

    BigDecimal getRaisedAmount(Long charityId);

    int getProgressPercentage(Long charityId);

    List<Donation> findDonationsByUserId(Long userId);

    Optional<Donation> findDonationByRefNo(
            String refNo,
            Long userId);

    List<Donation> findAllDonations();

    long getDonorCount(Long charityId);

    long getDonationCount(Long charityId);

    BigDecimal getRecordedDonationTotal(Long charityId);
}