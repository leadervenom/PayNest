package com.paynest.paynest.withdrawal.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The Add / Edit bank account form (withdrawal/bank-account-form.jsp).
 * Owner: Member B (Heba), M4.
 * On Edit only bankName and holderName can change; accountNo is not sent.
 * The "required" check for accountNo on Add is done in the controller.
 */
public class BankAccountForm {

    /** Banks shown in the drop-down. */
    public static final List<String> BANKS = List.of(
            "Maybank", "CIMB Bank", "Public Bank", "RHB Bank",
            "Hong Leong Bank", "AmBank", "Bank Islam", "Bank Rakyat");

    private Long id; // null = new

    @NotBlank(message = "Choose a bank.")
    private String bankName;

    // Team assumption for Phase 1: 8 to 16 digits. Empty and null pass here on
    // purpose.
    @Pattern(regexp = "^$|\\d{8,16}", message = "Enter 8 to 16 digits, with no spaces or dashes.")
    private String accountNo;

    @NotBlank(message = "Enter the account holder name.")
    @Size(max = 80, message = "Keep the name under 80 characters.")
    private String holderName;

    public boolean isNew() {
        return id == null;
    }

    public static BankAccountForm from(BankAccount a) {
        BankAccountForm f = new BankAccountForm();
        f.setId(a.getId());
        f.setBankName(a.getBankName());
        f.setHolderName(a.getHolderName());
        return f;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}