package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.paynest.paynest.compliance.model.UnclaimedFund.AgingGroup;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnclaimedFundTest {
    @ParameterizedTest
    @CsvSource({
        "0, UP_TO_30, false",
        "30, UP_TO_30, false",
        "31, FROM_31_TO_60, true",
        "60, FROM_31_TO_60, true",
        "61, OVER_60, true"
    })
    void classifiesAgingAndUnclaimedStatus(int age, AgingGroup group, boolean unclaimed) {
        LocalDate today = LocalDate.of(2026, 12, 5);
        UnclaimedFund fund = new UnclaimedFund(1, 1L, "Customer", "PN-UF-000001",
                new BigDecimal("100.00"), today.minusDays(age), null);

        assertEquals(age, fund.ageOn(today));
        assertEquals(group, fund.agingGroup(today));
        assertEquals(unclaimed, fund.isUnclaimedOn(today));
    }
}
