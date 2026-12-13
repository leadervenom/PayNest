package com.paynest.paynest.withdrawal.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.withdrawal.model.Withdrawal;

public interface WithdrawalService {
	Withdrawal request(Long userId, Long bankAccountId, BigDecimal amount);
	Optional<Withdrawal> findByNoForUser(Long userId, String withdrawalNo);
	List<Withdrawal> findByUser(Long userId, String status, String query);
	List<Withdrawal> findOpen();
	List<Withdrawal> findFailed();
	Optional<Withdrawal> findByNo(String withdrawalNo);
	Withdrawal startProcessing(Long officerId, String no);
	Withdrawal complete(Long officerId, String no);
	Withdrawal fail(Long officerId, String no, String reason);
}
