package com.paynest.paynest.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A customer's PayNest wallet (table "wallets" in Phase 2). Owner: Member B
 * (Heba), M2.
 * Status values: PENDING_ACTIVATION, ACTIVE, FROZEN.
 */
public class Wallet {

    private Long id;
    private Long userId;
    private BigDecimal balance;
    private BigDecimal heldBalance; // payouts waiting until the wallet is activated (BR-07)
    private String status;
    private LocalDateTime disclosureAcceptedAt;
    private LocalDateTime activatedAt;

    public Wallet() {
    }

    public Wallet(Long id, Long userId, BigDecimal balance, BigDecimal heldBalance, String status,
            LocalDateTime disclosureAcceptedAt, LocalDateTime activatedAt) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
        this.heldBalance = heldBalance;
        this.status = status;
        this.disclosureAcceptedAt = disclosureAcceptedAt;
        this.activatedAt = activatedAt;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getHeldBalance() {
        return heldBalance;
    }

    public void setHeldBalance(BigDecimal heldBalance) {
        this.heldBalance = heldBalance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDisclosureAcceptedAt() {
        return disclosureAcceptedAt;
    }

    public void setDisclosureAcceptedAt(LocalDateTime disclosureAcceptedAt) {
        this.disclosureAcceptedAt = disclosureAcceptedAt;
    }

    public LocalDateTime getActivatedAt() {
        return activatedAt;
    }

    public void setActivatedAt(LocalDateTime activatedAt) {
        this.activatedAt = activatedAt;
    }
}