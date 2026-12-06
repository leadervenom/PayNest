package com.paynest.paynest.donation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.donation.model.Charity;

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

        BigDecimal raised = getRaisedAmount(charityId);

        int percentage = raised
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        charity.getTargetAmount(),
                        0,
                        RoundingMode.DOWN)
                .intValue();

        return Math.max(0, Math.min(100, percentage));
    }
}