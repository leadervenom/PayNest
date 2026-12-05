package com.paynest.paynest.compliance.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

import com.paynest.paynest.payout.model.Payout;

public record BnmReport(YearMonth month, Map<Payout.Type, BigDecimal> payoutsByType, BigDecimal walletFloat,
        BigDecimal withdrawals, BigDecimal reversals, BigDecimal unclaimed) {
    public YearMonth getMonth() { return month; }
    public Map<Payout.Type, BigDecimal> getPayoutsByType() { return payoutsByType; }
    public BigDecimal getWalletFloat() { return walletFloat; }
    public BigDecimal getWithdrawals() { return withdrawals; }
    public BigDecimal getReversals() { return reversals; }
    public BigDecimal getUnclaimed() { return unclaimed; }
}
