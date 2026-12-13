package com.paynest.paynest.withdrawal.model;

import java.time.LocalDateTime;

import com.paynest.paynest.common.util.Mask;

/**
 * A customer's saved bank account (table "bank_accounts" in Phase 2).
 * Owner: Member B (Heba), M4. The full number is never shown on screen (BR-13):
 * JSPs use getMaskedAccountNo().
 */
public class BankAccount {

    private Long id;
    private Long userId;
    private String bankName;
    private String accountNo;
    private String holderName;
    private boolean defaultAccount; // is_default in the plan's data model
    private LocalDateTime createdAt;

    public BankAccount() {
    }

    public BankAccount(Long id, Long userId, String bankName, String accountNo, String holderName,
            boolean defaultAccount, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.bankName = bankName;
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.defaultAccount = defaultAccount;
        this.createdAt = createdAt;
    }

    /** "1122334455678" becomes "****5678" (BR-13). */
    public String getMaskedAccountNo() {
        return Mask.account(accountNo);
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

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public boolean isDefaultAccount() {
        return defaultAccount;
    }

    public void setDefaultAccount(boolean defaultAccount) {
        this.defaultAccount = defaultAccount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}