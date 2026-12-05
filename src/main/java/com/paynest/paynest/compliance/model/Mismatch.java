package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;

public record Mismatch(String payoutNo,
        BigDecimal expected, BigDecimal actual, String issue) {
    public String getPayoutNo() { return payoutNo; }
    public BigDecimal getExpected() { return expected; }
    public BigDecimal getActual() { return actual; }
    public String getIssue() { return issue; }
}
