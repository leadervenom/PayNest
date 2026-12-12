package com.paynest.paynest.withdrawal.service;

import java.math.BigDecimal;
import java.util.Optional;

import com.paynest.paynest.withdrawal.model.Withdrawal;

public interface WithdrawalService {
	Withdrawal request(Long userId, Long bankAccountId, BigDecimal amount);
	Optional<Withdrawal> findByNoForUser(Long userId, String withdrawalNo);
}
