package com.paynest.paynest.wallet.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.util.Money;

/**
 * PLACEHOLDER from the skeleton so the app compiles and other modules can call the contract.
 * Member B (Heba): replace this body with the real Phase 1 demo implementation.
 */
@Service
public class WalletServiceImpl implements WalletService {

	@Override
	public String credit(Long userId, BigDecimal amount, String refType, String refId) {
		return "PN-TX-000000";
	}

	@Override
	public String debit(Long userId, BigDecimal amount, String refType, String refId) {
		return "PN-TX-000000";
	}

	@Override
	public BigDecimal getBalance(Long userId) {
		return Money.of("0.00");
	}
}
