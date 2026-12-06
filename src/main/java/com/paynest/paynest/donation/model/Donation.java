package com.paynest.paynest.donation.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Donation {

    private Long id;
    private String refNo;
    private Long userId;
    private Long charityId;
    private BigDecimal amount;
    private boolean anonymous;
    private LocalDateTime createdAt;

    public Donation() {
    }

    public Donation(
            Long id,
            String refNo,
            Long userId,
            Long charityId,
            BigDecimal amount,
            boolean anonymous,
            LocalDateTime createdAt) {

        this.id = id;
        this.refNo = refNo;
        this.userId = userId;
        this.charityId = charityId;
        this.amount = amount;
        this.anonymous = anonymous;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCharityId() {
        return charityId;
    }

    public void setCharityId(Long charityId) {
        this.charityId = charityId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.anonymous = anonymous;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}