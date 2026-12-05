package com.paynest.paynest.wallet.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.model.WalletTransaction;

/**
 * INTEGRATION CONTRACT: the only way money moves (agreed in Sprint 0, never
 * break).
 * Owner: Member B (Heba). Payout (C), Withdrawal (B), Reinvest and Donation (D)
 * call it;
 * nobody updates a wallet balance directly.
 */
public interface WalletService {

	/**
	 * Adds money to the user's wallet. Returns the wallet transaction number, e.g.
	 * "PN-TX-001234".
	 */
	String credit(Long userId, BigDecimal amount, String refType, String refId);

	/**
	 * Takes money out of the user's wallet (never below zero, BR-04). Returns the
	 * transaction number.
	 */
	String debit(Long userId, BigDecimal amount, String refType, String refId);

	/**
	 * Current available balance, shown as "Available: RM 1,250.00" on every money
	 * form.
	 */
	BigDecimal getBalance(Long userId);

	/** The user's wallet, if they have one (used by the wallet pages). */
	Optional<Wallet> findWallet(Long userId);

	/** The user's wallet transactions, newest first (used by the wallet pages). */
	List<WalletTransaction> findTransactions(Long userId);

	/**
	 * Accepts the eMoney terms: wallet becomes ACTIVE and any held funds are
	 * released (BR-07).
	 */
	void activate(Long userId);

	/** Admin: every wallet (used by /admin/wallets). */
	List<Wallet> findAllWallets();

	/** Admin: one wallet by its own id. */
	Optional<Wallet> findWalletById(Long walletId);

	/** Admin: a wallet's ledger, newest first. */
	List<WalletTransaction> findTransactionsByWalletId(Long walletId);

	/** Admin: ACTIVE becomes FROZEN. */
	void freeze(Long walletId);

	/** Admin: FROZEN becomes ACTIVE. */
	void unfreeze(Long walletId);
}