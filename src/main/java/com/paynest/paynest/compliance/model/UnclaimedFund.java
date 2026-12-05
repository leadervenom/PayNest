package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UnclaimedFund(long id,
        Long customerId, String customerName, String reference, BigDecimal amount, LocalDate outstandingSince, LocalDate lastReminder) {
    public long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getReference() { return reference; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getOutstandingSince() { return outstandingSince; }
    public LocalDate getLastReminder() { return lastReminder; }

    public long ageOn(LocalDate date) {
        return java.time.temporal.ChronoUnit.DAYS.between(outstandingSince, date);
    }

    public String agingGroup(LocalDate date) {
        long days = ageOn(date);
        if (days < 30) return "0–29 days";
        if (days < 90) return "30–89 days";
        return "90+ days";
    }
}
