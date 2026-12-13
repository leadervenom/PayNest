package com.paynest.paynest.withdrawal.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.BankAccountForm;

/**
 * Bank accounts of a customer. Owner: Member B (Heba), M4.
 * Every method takes the logged-in user's id, so a customer can never reach
 * someone else's account (BR-06).
 */
public interface BankAccountService {

    /** The user's accounts: the default one first, then oldest to newest. */
    List<BankAccount> findByUser(Long userId);

    /** One account, but only if it belongs to this user. */
    Optional<BankAccount> findByIdForUser(Long userId, Long id);

    /**
     * True if this user already saved the same bank and number (excludeId = the
     * account being edited, or null).
     */
    boolean isDuplicate(Long userId, Long excludeId, String bankName, String accountNo);

    /** Saves a new account. The user's first account becomes the default. */
    BankAccount add(Long userId, BankAccountForm form);

    /** Changes the bank name and holder name. The account number never changes. */
    BankAccount update(Long userId, Long id, BankAccountForm form);

    /** Makes this account the only default one. */
    void setDefault(Long userId, Long id);

    /**
     * Removes the account. If it was the default, the oldest remaining account
     * becomes the default.
     */
    void delete(Long userId, Long id);
}