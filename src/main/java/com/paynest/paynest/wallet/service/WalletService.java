package com.paynest.paynest.wallet.service;

import java.math.BigDecimal;

/**
 * INTEGRATION CONTRACT: the only way money moves (agreed in Sprint 0, never break).
 * Owner: Member B (Heba). Payout (C), Withdrawal (B), Reinvest and Donation (D) call it;
 * nobody updates a wallet balance directly.
 */
public interface WalletService {

	/** Adds money to the user's wallet. Returns the wallet transaction number, e.g. "PN-TX-001234". */
	String credit(Long userId, BigDecimal amount, String refType, String refId);

	/** Takes money out of the user's wallet (never below zero, BR-04). Returns the transaction number. */
	String debit(Long userId, BigDecimal amount, String refType, String refId);

	/** Current available balance, shown as "Available: RM 1,250.00" on every money form. */
	BigDecimal getBalance(Long userId);
}
