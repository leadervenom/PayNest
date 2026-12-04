package com.paynest.paynest.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One line in the wallet ledger (table "wallet_transactions" in Phase 2).
 * Owner: Member B (Heba), M2.
 * direction: CREDIT or DEBIT. category: PAYOUT, WITHDRAWAL, REINVEST, DONATION
 * or REVERSAL.
 */
public class WalletTransaction {

    private Long id;
    private String txNo; // e.g. PN-TX-001234
    private Long walletId;
    private String direction;
    private String category;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String referenceType;
    private String referenceId;
    private LocalDateTime createdAt;

    public WalletTransaction() {
    }

    public WalletTransaction(Long id, String txNo, Long walletId, String direction, String category,
            BigDecimal amount, BigDecimal balanceAfter, String referenceType, String referenceId,
            LocalDateTime createdAt) {
        this.id = id;
        this.txNo = txNo;
        this.walletId = walletId;
        this.direction = direction;
        this.category = category;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
    }

    /** Used by the JSP to colour the row: credits green, debits red. */
    public boolean isCredit() {
        return "CREDIT".equals(direction);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTxNo() {
        return txNo;
    }

    public void setTxNo(String txNo) {
        this.txNo = txNo;
    }

    public Long getWalletId() {
        return walletId;
    }

    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
