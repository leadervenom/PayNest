package com.paynest.paynest.withdrawal.service;

import com.paynest.paynest.withdrawal.model.Withdrawal;

public interface PaymentGateway {
	String send(Withdrawal withdrawal);
}
