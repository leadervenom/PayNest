package com.paynest.paynest.wallet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.util.Money;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.model.WalletTransaction;

/**
 * Phase 1 wallet: keeps wallets and the ledger in memory, starting from
 * DemoData.
 * Phase 2: only this class changes (it will call a DAO instead of these lists).
 */
@Service
public class WalletServiceImpl implements WalletService {

	private final List<Wallet> wallets = new ArrayList<>();
	private final List<WalletTransaction> ledger = new ArrayList<>(DemoData.WALLET_TRANSACTIONS);
	private long nextTxNo = 1000 + DemoData.WALLET_TRANSACTIONS.size() + 1;

	public WalletServiceImpl() {
		// Copy each wallet so changing a balance never alters the shared DemoData
		// objects.
		for (Wallet w : DemoData.WALLETS) {
			wallets.add(new Wallet(w.getId(), w.getUserId(), w.getBalance(), w.getHeldBalance(),
					w.getStatus(), w.getDisclosureAcceptedAt(), w.getActivatedAt()));
		}
	}

	@Override
	public synchronized String credit(Long userId, BigDecimal amount, String refType, String refId) {
		requirePositive(amount);

		// BR-03: a payout is credited exactly once. Same reference again returns the
		// old number.
		Optional<WalletTransaction> already = ledger.stream()
				.filter(t -> t.isCredit() && Objects.equals(t.getReferenceType(), refType)
						&& Objects.equals(t.getReferenceId(), refId))
				.findFirst();
		if (already.isPresent()) {
			return already.get().getTxNo();
		}

		Wallet w = findWalletOrThrow(userId);
		if ("PENDING_ACTIVATION".equals(w.getStatus())) {
			w.setHeldBalance(w.getHeldBalance().add(amount)); // BR-07: held until activation
		} else {
			w.setBalance(w.getBalance().add(amount));
		}
		return record(w, "CREDIT", amount, refType, refId);
	}

	@Override
	public synchronized String debit(Long userId, BigDecimal amount, String refType, String refId) {
		requirePositive(amount);
		Wallet w = findWalletOrThrow(userId);
		if (!w.isActive()) {
			throw new IllegalStateException("Wallet is not active.");
		}
		if (w.getBalance().compareTo(amount) < 0) { // BR-04: never below zero
			throw new IllegalStateException("Insufficient balance.");
		}
		w.setBalance(w.getBalance().subtract(amount));
		return record(w, "DEBIT", amount, refType, refId);
	}

	@Override
	public synchronized BigDecimal getBalance(Long userId) {
		return findWallet(userId).map(Wallet::getBalance).orElse(Money.of("0.00"));
	}

	@Override
	public synchronized void activate(Long userId) {
		Wallet w = findWalletOrThrow(userId);
		if (!"PENDING_ACTIVATION".equals(w.getStatus())) {
			return; // already active or frozen: nothing to do
		}
		LocalDateTime now = LocalDateTime.now();
		w.setStatus("ACTIVE");
		w.setDisclosureAcceptedAt(now);
		w.setActivatedAt(now);
		// BR-07: money held while the wallet was not activated is released now.
		w.setBalance(w.getBalance().add(w.getHeldBalance()));
		w.setHeldBalance(Money.of("0.00"));
	}

	@Override
	public synchronized Optional<Wallet> findWallet(Long userId) {
		return wallets.stream().filter(w -> w.getUserId().equals(userId)).findFirst();
	}

	@Override
	public synchronized List<WalletTransaction> findTransactions(Long userId) {
		Optional<Wallet> wallet = findWallet(userId);
		if (wallet.isEmpty()) {
			return List.of();
		}
		Long walletId = wallet.get().getId();
		return ledger.stream()
				.filter(t -> t.getWalletId().equals(walletId))
				.sorted(Comparator.comparing(WalletTransaction::getCreatedAt).reversed())
				.toList();
	}

	@Override
	public synchronized List<Wallet> findAllWallets() {
		return List.copyOf(wallets);
	}

	@Override
	public synchronized Optional<Wallet> findWalletById(Long walletId) {
		return wallets.stream().filter(w -> w.getId().equals(walletId)).findFirst();
	}

	@Override
	public synchronized List<WalletTransaction> findTransactionsByWalletId(Long walletId) {
		return ledger.stream()
				.filter(t -> t.getWalletId().equals(walletId))
				.sorted(Comparator.comparing(WalletTransaction::getCreatedAt).reversed())
				.toList();
	}

	@Override
	public synchronized void freeze(Long walletId) {
		Wallet w = findWalletById(walletId)
				.orElseThrow(() -> new IllegalArgumentException("No wallet " + walletId));
		if (!w.isActive()) {
			throw new IllegalStateException("Only an ACTIVE wallet can be frozen.");
		}
		w.setStatus("FROZEN");
	}

	@Override
	public synchronized void unfreeze(Long walletId) {
		Wallet w = findWalletById(walletId)
				.orElseThrow(() -> new IllegalArgumentException("No wallet " + walletId));
		if (!"FROZEN".equals(w.getStatus())) {
			throw new IllegalStateException("Only a FROZEN wallet can be unfrozen.");
		}
		w.setStatus("ACTIVE");
	}
	// ------------------------------------------------------------------ helpers

	private Wallet findWalletOrThrow(Long userId) {
		return findWallet(userId)
				.orElseThrow(() -> new IllegalArgumentException("No wallet for user " + userId));
	}

	private void requirePositive(BigDecimal amount) {
		if (amount == null || amount.signum() <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero.");
		}
	}

	/** Writes one ledger line and returns its number, e.g. PN-TX-001006. */
	private String record(Wallet w, String direction, BigDecimal amount, String refType, String refId) {
		String txNo = String.format("PN-TX-%06d", nextTxNo++);
		String category = ("CREDIT".equals(direction) && "WITHDRAWAL".equals(refType)) ? "REVERSAL" : refType;
		ledger.add(new WalletTransaction(ledger.size() + 1L, txNo, w.getId(), direction, category,
				amount, w.getBalance(), refType, refId, LocalDateTime.now()));
		return txNo;
	}
}