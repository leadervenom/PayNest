package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record UnclaimedFund(long id, Long customerId, String customerName, String reference,
        BigDecimal amount, LocalDate outstandingSince, LocalDate lastReminder) {

    private static final int UNCLAIMED_AFTER_DAYS = 30;

    public enum AgingGroup {
        UP_TO_30("0–30 days"),
        FROM_31_TO_60("31–60 days"),
        OVER_60("Over 60 days");

        private final String label;

        AgingGroup(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getReference() { return reference; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getOutstandingSince() { return outstandingSince; }
    public LocalDate getLastReminder() { return lastReminder; }

    public long ageOn(LocalDate date) {
        return ChronoUnit.DAYS.between(outstandingSince, date);
    }

    public boolean isUnclaimedOn(LocalDate date) {
        return ageOn(date) > UNCLAIMED_AFTER_DAYS;
    }

    public AgingGroup agingGroup(LocalDate date) {
        long days = ageOn(date);
        if (days <= UNCLAIMED_AFTER_DAYS) return AgingGroup.UP_TO_30;
        if (days <= 60) return AgingGroup.FROM_31_TO_60;
        return AgingGroup.OVER_60;
    }
}
