package com.paynest.paynest.payout.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payout(String no, Policy policy, Type type, BigDecimal amount,
        Channel channel, String remarks, Status status, Long makerId, LocalDateTime createdAt,
        Long checkerId, LocalDateTime decidedAt, String reference, String rejectionReason) {

    public enum Type { CLAIM, SURRENDER, SURPLUS, CASHBACK, REFUND }
    public enum Channel { WALLET, BANK }
    public enum Status { PENDING_APPROVAL, CREDITED, SENT_TO_BANK, REJECTED }

    public record Policy(String number, Long customerId, String customerName, String maskedNric) {
        public String getNumber() { return number; }
        public String getCustomerName() { return customerName; }
        public String getMaskedNric() { return maskedNric; }
    }

    public String getNo() { return no; }
    public Policy getPolicy() { return policy; }
    public Type getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public Channel getChannel() { return channel; }
    public String getRemarks() { return remarks; }
    public Status getStatus() { return status; }
    public Long getMakerId() { return makerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getCheckerId() { return checkerId; }
    public LocalDateTime getDecidedAt() { return decidedAt; }
    public String getReference() { return reference; }
    public String getRejectionReason() { return rejectionReason; }
}
