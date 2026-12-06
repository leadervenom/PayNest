package com.paynest.paynest.donation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;

@Service
public class DonationServiceImpl implements DonationService {

    @Override
    public List<Charity> findAllActiveCharities() {

        return DemoData.CHARITIES.stream()
                .filter(Charity::isActive)
                .toList();
    }

    @Override
    public List<Charity> findAllCharities() {
        return DemoData.CHARITIES;
    }

    @Override
    public Optional<Charity> findCharityById(Long id) {

        return DemoData.CHARITIES.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    @Override
    public BigDecimal getRaisedAmount(Long charityId) {

        if (Long.valueOf(1L).equals(charityId)) {
            return new BigDecimal("12500.00");
        }

        if (Long.valueOf(2L).equals(charityId)) {
            return new BigDecimal("6750.00");
        }

        if (Long.valueOf(3L).equals(charityId)) {
            return new BigDecimal("24000.00");
        }

        return BigDecimal.ZERO;
    }

    @Override
    public int getProgressPercentage(Long charityId) {

        Charity charity = findCharityById(charityId)
                .orElse(null);

        if (charity == null ||
                charity.getTargetAmount().signum() <= 0) {
            return 0;
        }

        int percentage = getRaisedAmount(charityId)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        charity.getTargetAmount(),
                        0,
                        RoundingMode.DOWN)
                .intValue();

        return Math.max(0, Math.min(100, percentage));
    }

    @Override
    public List<Donation> findDonationsByUserId(Long userId) {

        return DemoData.DONATIONS.stream()
                .filter(d -> d.getUserId().equals(userId))
                .toList();
    }

    @Override
    public Optional<Donation> findDonationByRefNo(
            String refNo,
            Long userId) {

        return DemoData.DONATIONS.stream()
                .filter(d -> d.getUserId().equals(userId))
                .filter(d -> d.getRefNo().equalsIgnoreCase(refNo))
                .findFirst();
    }

    @Override
    public List<Donation> findAllDonations() {
        return DemoData.DONATIONS;
    }

    @Override
    public long getDonorCount(Long charityId) {

        return findAllDonations().stream()
                .filter(d -> d.getCharityId().equals(charityId))
                .map(Donation::getUserId)
                .distinct()
                .count();
    }

    @Override
    public long getDonationCount(Long charityId) {

        return findAllDonations().stream()
                .filter(d -> d.getCharityId().equals(charityId))
                .count();
    }

    @Override
    public BigDecimal getRecordedDonationTotal(Long charityId) {

        return findAllDonations().stream()
                .filter(d -> d.getCharityId().equals(charityId))
                .map(Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}