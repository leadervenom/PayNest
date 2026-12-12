package com.paynest.paynest.withdrawal.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Withdrawal {
	private Long id;
	private String withdrawalNo;
	private Long walletId;
	private Long bankAccountId;
	private BigDecimal amount;
	private String status;
	private String gatewayRef;
	private String failureReason;
	private LocalDateTime requestedAt;
	private Long processedBy;
	private LocalDateTime processedAt;

	public Withdrawal() {
	}

	public Withdrawal(Long id, String withdrawalNo, Long walletId, Long bankAccountId, BigDecimal amount,
			String status, String gatewayRef, String failureReason, LocalDateTime requestedAt, Long processedBy,
			LocalDateTime processedAt) {
		this.id = id;
		this.withdrawalNo = withdrawalNo;
		this.walletId = walletId;
		this.bankAccountId = bankAccountId;
		this.amount = amount;
		this.status = status;
		this.gatewayRef = gatewayRef;
		this.failureReason = failureReason;
		this.requestedAt = requestedAt;
		this.processedBy = processedBy;
		this.processedAt = processedAt;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getWithdrawalNo() { return withdrawalNo; }
	public void setWithdrawalNo(String withdrawalNo) { this.withdrawalNo = withdrawalNo; }
	public Long getWalletId() { return walletId; }
	public void setWalletId(Long walletId) { this.walletId = walletId; }
	public Long getBankAccountId() { return bankAccountId; }
	public void setBankAccountId(Long bankAccountId) { this.bankAccountId = bankAccountId; }
	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getGatewayRef() { return gatewayRef; }
	public void setGatewayRef(String gatewayRef) { this.gatewayRef = gatewayRef; }
	public String getFailureReason() { return failureReason; }
	public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
	public LocalDateTime getRequestedAt() { return requestedAt; }
	public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
	public Long getProcessedBy() { return processedBy; }
	public void setProcessedBy(Long processedBy) { this.processedBy = processedBy; }
	public LocalDateTime getProcessedAt() { return processedAt; }
	public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}
