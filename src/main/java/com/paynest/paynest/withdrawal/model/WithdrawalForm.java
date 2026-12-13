package com.paynest.paynest.withdrawal.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class WithdrawalForm {
	@NotNull(message = "Choose one of your saved bank accounts.")
	private Long bankAccountId;

	@NotBlank(message = "Enter the amount.")
	@Pattern(regexp = "^$|\\d{1,10}(\\.\\d{1,2})?", message = "Enter an amount like 300 or 300.50.")
	private String amount;

	public Long getBankAccountId() { return bankAccountId; }
	public void setBankAccountId(Long bankAccountId) { this.bankAccountId = bankAccountId; }
	public String getAmount() { return amount; }
	public void setAmount(String amount) { this.amount = amount; }
}
