package com.paynest.paynest.withdrawal.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.BankAccountForm;

/**
 * Phase 1 bank accounts: kept in memory, starting from DemoData.
 * Phase 2: only this class changes (it will call a DAO instead of this list).
 */
@Service
public class BankAccountServiceImpl implements BankAccountService {

    private final List<BankAccount> accounts = new ArrayList<>();
    private long nextId;

    public BankAccountServiceImpl() {
        // Copy each account so changes never alter the shared DemoData objects.
        for (BankAccount a : DemoData.BANK_ACCOUNTS) {
            accounts.add(new BankAccount(a.getId(), a.getUserId(), a.getBankName(), a.getAccountNo(),
                    a.getHolderName(), a.isDefaultAccount(), a.getCreatedAt()));
        }
        nextId = accounts.stream().mapToLong(BankAccount::getId).max().orElse(0L) + 1;
    }

    @Override
    public synchronized List<BankAccount> findByUser(Long userId) {
        return accounts.stream()
                .filter(a -> a.getUserId().equals(userId))
                .sorted(Comparator.comparing((BankAccount a) -> !a.isDefaultAccount())
                        .thenComparing(BankAccount::getCreatedAt)
                        .thenComparing(BankAccount::getId))
                .toList();
    }

    @Override
    public synchronized Optional<BankAccount> findByIdForUser(Long userId, Long id) {
        return find(userId, id);
    }

    @Override
    public synchronized boolean isDuplicate(Long userId, Long excludeId, String bankName, String accountNo) {
        return accounts.stream().anyMatch(a -> a.getUserId().equals(userId)
                && !a.getId().equals(excludeId)
                && a.getBankName().equals(bankName)
                && a.getAccountNo().equals(accountNo));
    }

    @Override
    public synchronized BankAccount add(Long userId, BankAccountForm form) {
        boolean first = findByUser(userId).isEmpty();
        BankAccount a = new BankAccount(nextId++, userId, form.getBankName(), form.getAccountNo(),
                form.getHolderName().strip(), first, LocalDateTime.now());
        accounts.add(a);
        return a;
    }

    @Override
    public synchronized BankAccount update(Long userId, Long id, BankAccountForm form) {
        BankAccount a = findOrThrow(userId, id);
        a.setBankName(form.getBankName());
        a.setHolderName(form.getHolderName().strip());
        return a;
    }

    @Override
    public synchronized void setDefault(Long userId, Long id) {
        BankAccount target = findOrThrow(userId, id);
        for (BankAccount other : accounts) {
            if (other.getUserId().equals(userId)) {
                other.setDefaultAccount(false);
            }
        }
        target.setDefaultAccount(true);
    }

    @Override
    public synchronized void delete(Long userId, Long id) {
        BankAccount a = findOrThrow(userId, id);
        accounts.remove(a);
        if (a.isDefaultAccount()) {
            findByUser(userId).stream()
                    .min(Comparator.comparing(BankAccount::getCreatedAt))
                    .ifPresent(next -> next.setDefaultAccount(true));
        }
    }

    // ------------------------------------------------------------------ helpers

    private Optional<BankAccount> find(Long userId, Long id) {
        return accounts.stream()
                .filter(a -> a.getUserId().equals(userId) && a.getId().equals(id))
                .findFirst();
    }

    private BankAccount findOrThrow(Long userId, Long id) {
        return find(userId, id)
                .orElseThrow(() -> new NotFoundException("Bank account " + id + " not found"));
    }
}