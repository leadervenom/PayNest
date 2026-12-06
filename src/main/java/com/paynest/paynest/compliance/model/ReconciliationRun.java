package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReconciliationRun(long id,
        LocalDateTime runAt, long transactionCount, long expectedCount, BigDecimal expectedTotal, BigDecimal ledgerTotal, List<Mismatch> mismatches) {
    public long getId() { return id; }
    public LocalDateTime getRunAt() { return runAt; }
    public long getTransactionCount() { return transactionCount; }
    public long getExpectedCount() { return expectedCount; }
    public BigDecimal getExpectedTotal() { return expectedTotal; }
    public BigDecimal getLedgerTotal() { return ledgerTotal; }
    public List<Mismatch> getMismatches() { return mismatches; }
}
