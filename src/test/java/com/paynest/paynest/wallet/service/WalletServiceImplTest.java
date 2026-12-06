package com.paynest.paynest.wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.util.Money;

class WalletServiceImplTest {

    private final WalletService service = new WalletServiceImpl();

    @Test
    void balanceMatchesDemoData() {
        assertEquals(Money.of("1250.00"), service.getBalance(DemoData.AMINAH_ID));
    }

    @Test
    void creditIncreasesBalanceAndRecordsTransaction() {
        String txNo = service.credit(DemoData.AMINAH_ID, Money.of("100.00"), "PAYOUT", "PN-PO-TEST01");

        assertEquals("PN-TX-001007", txNo);
        assertEquals(Money.of("1350.00"), service.getBalance(DemoData.AMINAH_ID));
        assertEquals(6, service.findTransactions(DemoData.AMINAH_ID).size());
    }

    @Test
    void sameReferenceIsCreditedOnlyOnce() {
        String first = service.credit(DemoData.AMINAH_ID, Money.of("100.00"), "PAYOUT", "PN-PO-TEST02");
        String second = service.credit(DemoData.AMINAH_ID, Money.of("100.00"), "PAYOUT", "PN-PO-TEST02");

        assertEquals(first, second);
        assertEquals(Money.of("1350.00"), service.getBalance(DemoData.AMINAH_ID));
    }

    @Test
    void debitAboveBalanceIsRejected() {
        assertThrows(IllegalStateException.class,
                () -> service.debit(DemoData.AMINAH_ID, Money.of("5000.00"), "WITHDRAWAL", "PN-WD-TEST01"));

        assertEquals(Money.of("1250.00"), service.getBalance(DemoData.AMINAH_ID));
    }

    @Test
    void activationReleasesHeldFunds() {
        service.activate(DemoData.DANIEL_ID);

        assertEquals(Money.of("150.00"), service.getBalance(DemoData.DANIEL_ID));
        assertEquals("ACTIVE", service.findWallet(DemoData.DANIEL_ID).orElseThrow().getStatus());
    }
}