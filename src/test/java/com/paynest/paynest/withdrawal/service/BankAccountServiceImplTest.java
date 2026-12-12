package com.paynest.paynest.withdrawal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.BankAccountForm;

class BankAccountServiceImplTest {

    private final BankAccountService service = new BankAccountServiceImpl();

    private BankAccountForm form(String bank, String number) {
        BankAccountForm f = new BankAccountForm();
        f.setBankName(bank);
        f.setAccountNo(number);
        f.setHolderName("Test Holder");
        return f;
    }

    @Test
    void aminahHasTwoAccountsDefaultFirst() {
        List<BankAccount> list = service.findByUser(DemoData.AMINAH_ID);

        assertEquals(2, list.size());
        assertEquals("Maybank", list.get(0).getBankName());
        assertTrue(list.get(0).isDefaultAccount());
    }

    @Test
    void accountNumberIsMasked() {
        BankAccount first = service.findByUser(DemoData.AMINAH_ID).get(0);

        assertEquals("****5678", first.getMaskedAccountNo());
    }

    @Test
    void danielStartsWithNoAccounts() {
        assertTrue(service.findByUser(DemoData.DANIEL_ID).isEmpty());
    }

    @Test
    void firstAccountBecomesDefault() {
        BankAccount added = service.add(DemoData.DANIEL_ID, form("Maybank", "1234567890"));

        assertTrue(added.isDefaultAccount());
    }

    @Test
    void secondAccountIsNotDefault() {
        BankAccount added = service.add(DemoData.AMINAH_ID, form("Public Bank", "5566778899"));

        assertFalse(added.isDefaultAccount());
        long defaults = service.findByUser(DemoData.AMINAH_ID).stream()
                .filter(BankAccount::isDefaultAccount).count();
        assertEquals(1, defaults);
    }

    @Test
    void setDefaultMovesTheStar() {
        service.setDefault(DemoData.AMINAH_ID, 2L);

        List<BankAccount> list = service.findByUser(DemoData.AMINAH_ID);
        assertEquals("CIMB Bank", list.get(0).getBankName());
        assertTrue(list.get(0).isDefaultAccount());
        assertFalse(list.get(1).isDefaultAccount());
    }

    @Test
    void deletingDefaultPromotesAnotherAccount() {
        service.delete(DemoData.AMINAH_ID, 1L);

        List<BankAccount> list = service.findByUser(DemoData.AMINAH_ID);
        assertEquals(1, list.size());
        assertEquals("CIMB Bank", list.get(0).getBankName());
        assertTrue(list.get(0).isDefaultAccount());
    }

    @Test
    void otherUsersAccountIsNotVisible() {
        assertTrue(service.findByIdForUser(DemoData.DANIEL_ID, 1L).isEmpty());
    }

    @Test
    void duplicateIsDetected() {
        assertTrue(service.isDuplicate(DemoData.AMINAH_ID, null, "Maybank", "1122334455678"));
        assertFalse(service.isDuplicate(DemoData.AMINAH_ID, 1L, "Maybank", "1122334455678"));
        assertFalse(service.isDuplicate(DemoData.DANIEL_ID, null, "Maybank", "1122334455678"));
    }
}