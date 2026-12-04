package com.paynest.paynest.common.util;

/**
 * Masks sensitive numbers on screen (BR-13). Call these from model getters,
 * e.g. User.getMaskedNric(), BankAccount.getMaskedAccountNo().
 */
public final class Mask {

	private Mask() {
	}

	/** "540312-10-5566" becomes "******-**-5566". */
	public static String nric(String nric) {
		if (nric == null || nric.length() < 4) {
			return nric;
		}
		return "******-**-" + nric.substring(nric.length() - 4);
	}

	/** "1122334455678" becomes "****5678". */
	public static String account(String accountNo) {
		if (accountNo == null || accountNo.length() < 4) {
			return accountNo;
		}
		return "****" + accountNo.substring(accountNo.length() - 4);
	}
}
