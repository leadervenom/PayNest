package com.paynest.paynest.withdrawal.service;

import org.springframework.stereotype.Component;

import com.paynest.paynest.withdrawal.model.Withdrawal;

@Component
public class MockPaymentGateway implements PaymentGateway {
	@Override
	public String send(Withdrawal withdrawal) {
		return "GW-MBB-" + withdrawal.getWithdrawalNo().substring("PN-WD-".length());
	}
}
