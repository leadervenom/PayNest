
package com.paynest.paynest.common.demo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.user.model.User;

//Added by heba
import java.math.BigDecimal;
import com.paynest.paynest.common.util.Money;
import com.paynest.paynest.wallet.model.Wallet;
import com.paynest.paynest.wallet.model.WalletTransaction;
import com.paynest.paynest.withdrawal.model.BankAccount;
import com.paynest.paynest.withdrawal.model.Withdrawal;

// Added by Mohammed Abdelrahman
import com.paynest.paynest.reinvest.model.Product;
import com.paynest.paynest.reinvest.model.Reinvestment;
import com.paynest.paynest.reinvest.model.Policy;
import java.time.LocalDate;
import com.paynest.paynest.donation.model.Charity;
import com.paynest.paynest.donation.model.Donation;
/**
 * Phase 1 demo data shared by every module, so numbers match across pages
 * (the RM 820.00 payout must be the same RM 820.00 in the wallet).
 *
 * Rules:
 * - Each member adds their own section below (payouts, wallet transactions,
 * ...).
 * - Use the user IDs defined here; never invent new IDs for the same people.
 * - Member C (Tarin) checks the golden-journey numbers stay consistent.
 *
 * Golden journey facts everyone uses:
 * - Payout PN-PO-000123: CLAIM, RM 820.00, for Aminah, created by Farid,
 * approved by Sara.
 */
public final class DemoData {

    /** Shared Phase 1 demo password for every account (also in the README). */
    public static final String DEMO_PASSWORD = "demo1234";

    public static final long AMINAH_ID = 1L;
    public static final long DANIEL_ID = 2L;
    public static final long FARID_ID = 3L;
    public static final long SARA_ID = 4L;
    public static final long LIM_ID = 5L;

    public static final String GOLDEN_PAYOUT_NO = "PN-PO-000123";

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 2, 9, 0);

    // ---------------------------------------------------------------- Users
    // (Member A)
    public static final List<User> USERS = List.of(
            new User(AMINAH_ID, Role.CUSTOMER, "Puan Aminah binti Yusof", "720415-10-5566",
                    "aminah@demo.my", "012-345 6789", "ACTIVE", T0, T0.plusDays(30)),
            new User(DANIEL_ID, Role.CUSTOMER, "Daniel Tan Wei Ming", "990107-14-2231",
                    "daniel@demo.my", "017-888 1200", "ACTIVE", T0, T0.plusDays(29)),
            new User(FARID_ID, Role.OFFICER, "Encik Farid bin Hassan", "880622-08-4417",
                    "farid@demo.my", "019-220 3344", "ACTIVE", T0, T0.plusDays(31)),
            new User(SARA_ID, Role.OFFICER, "Sara Lee Mei Ling", "910930-10-7782",
                    "sara@demo.my", "016-551 0099", "ACTIVE", T0, T0.plusDays(31)),
            new User(LIM_ID, Role.ADMIN, "Ms Lim Siew Hoon", "810214-07-3308",
                    "lim@demo.my", "012-777 4545", "ACTIVE", T0, T0.plusDays(31)));

    // ---------------------------------------------------------------- Add your
    // module's demo data below

    // ---------------------------------------------------------------- Wallets
    // (Member B, M2)
    public static final List<Wallet> WALLETS = List.of(
            new Wallet(1L, AMINAH_ID, Money.of("1250.00"), Money.of("0.00"), "ACTIVE",
                    T0.plusDays(1), T0.plusDays(1)),
            new Wallet(2L, DANIEL_ID, Money.of("0.00"), Money.of("150.00"), "PENDING_ACTIVATION",
                    null, null));

    public static final List<WalletTransaction> WALLET_TRANSACTIONS = List.of(
            new WalletTransaction(1L, "PN-TX-001001", 1L, "CREDIT", "PAYOUT", Money.of("530.00"),
                    Money.of("530.00"), "PAYOUT", "PN-PO-000118", T0.plusDays(2)),
            new WalletTransaction(2L, "PN-TX-001002", 1L, "DEBIT", "WITHDRAWAL", Money.of("100.00"),
                    Money.of("430.00"), "WITHDRAWAL", "PN-WD-000040", T0.plusDays(8)),
            new WalletTransaction(3L, "PN-TX-001003", 1L, "DEBIT", "WITHDRAWAL", Money.of("300.00"),
                    Money.of("130.00"), "WITHDRAWAL", "PN-WD-000041", T0.plusDays(10)),
            new WalletTransaction(4L, "PN-TX-001004", 1L, "CREDIT", "REVERSAL", Money.of("300.00"),
                    Money.of("430.00"), "WITHDRAWAL", "PN-WD-000041", T0.plusDays(10).plusHours(1)),
            new WalletTransaction(5L, "PN-TX-001005", 1L, "CREDIT", "PAYOUT", Money.of("820.00"),
                    Money.of("1250.00"), "PAYOUT", GOLDEN_PAYOUT_NO, T0.plusDays(18)),
            new WalletTransaction(6L, "PN-TX-001006", 2L, "CREDIT", "PAYOUT", Money.of("150.00"),
                    Money.of("0.00"), "PAYOUT", "PN-PO-000124", T0.plusDays(19)));

    // ---- Bank accounts (Member B, M4)
    public static final List<BankAccount> BANK_ACCOUNTS = List.of(
            new BankAccount(1L, AMINAH_ID, "Maybank", "1122334455678", "Puan Aminah binti Yusof", true,
                    T0.plusDays(1)),
            new BankAccount(2L, AMINAH_ID, "CIMB Bank", "7001234569012", "Puan Aminah binti Yusof", false,
                    T0.plusDays(1).plusHours(1)));

    // ---- Withdrawals (Member B, M4)
    public static final List<Withdrawal> WITHDRAWALS = List.of(
            new Withdrawal(1L, "PN-WD-000040", 1L, 1L, Money.of("100.00"), "COMPLETED",
                    "GW-MBB-000040", null, T0.plusDays(8), FARID_ID, T0.plusDays(8).plusHours(2)),
            new Withdrawal(2L, "PN-WD-000041", 1L, 2L, Money.of("300.00"), "FAILED",
                    null, "The receiving bank could not credit the account (simulated).",
                    T0.plusDays(10), SARA_ID, T0.plusDays(10).plusHours(1)));

    // ---------------------------------------------------------------- M5
    // Reinvestment
    // (Member D - Mohammed Abdelrahman)

    public static final List<Product> PRODUCTS = List.of(
            new Product(1L, "PRD-001", "Etiqa Life Protection",
                    "LIFE",
                    "Financial protection for you and your family.",
                    Money.of("450.00"), true),

            new Product(2L, "PRD-002", "Etiqa Motor Insurance",
                    "GENERAL",
                    "Protection against vehicle damage and accidents.",
                    Money.of("300.00"), true),

            new Product(3L, "PRD-003", "Etiqa Travel Insurance",
                    "GENERAL",
                    "Protection against unexpected travel incidents.",
                    Money.of("120.00"), true),

            new Product(4L, "PRD-004", "Etiqa Family Takaful",
                    "FAMILY_TAKAFUL",
                    "Financial protection for your family's future.",
                    Money.of("500.00"), true),

            new Product(5L, "PRD-005", "Etiqa Home Takaful",
                    "GENERAL_TAKAFUL",
                    "Protection for your home and belongings.",
                    Money.of("250.00"), true),

            new Product(6L, "PRD-006", "Etiqa Personal Accident",
                    "GENERAL",
                    "Financial protection against accidental injuries.",
                    Money.of("150.00"), true));

    // Reinvestment transactions (Member D)

    public static final List<Reinvestment> REINVESTMENTS = List.of(
            new Reinvestment(
                    1L,
                    "PN-RI-000001",
                    AMINAH_ID,
                    2L,
                    null,
                    "NEW",
                    Money.of("300.00"),
                    T0.plusDays(19)),

            new Reinvestment(
                    2L,
                    "PN-RI-000002",
                    AMINAH_ID,
                    3L,
                    null,
                    "NEW",
                    Money.of("120.00"),
                    T0.plusDays(20)));

    // Policies (Member D - Mohammed Abdelrahman)

    public static final List<Policy> POLICIES = List.of(

            new Policy(
                    1L,
                    "PN-PL-000001",
                    AMINAH_ID,
                    2L,
                    "ACTIVE",
                    LocalDate.of(2025, 12, 20),
                    LocalDate.of(2026, 12, 20),
                    Money.of("300.00")),

            new Policy(
                    2L,
                    "PN-PL-000002",
                    AMINAH_ID,
                    1L,
                    "ACTIVE",
                    LocalDate.of(2026, 6, 1),
                    LocalDate.of(2027, 6, 1),
                    Money.of("450.00")),

            new Policy(
                    3L,
                    "PN-PL-000003",
                    AMINAH_ID,
                    3L,
                    "EXPIRED",
                    LocalDate.of(2025, 10, 1),
                    LocalDate.of(2026, 10, 1),
                    Money.of("120.00")),

            new Policy(
                    4L,
                    "PN-PL-000004",
                    DANIEL_ID,
                    4L,
                    "LAPSED",
                    LocalDate.of(2025, 8, 1),
                    LocalDate.of(2026, 8, 1),
                    Money.of("500.00")));

    // M6 Donation (Member D - Mohammed Abdelrahman)

    public static final List<Charity> CHARITIES = List.of(

            new Charity(
                    1L,
                    "Education for Every Child",
                    "Support school supplies, learning materials and educational opportunities for underprivileged children.",
                    "EDUCATION",
                    Money.of("20000.00"),
                    true),

            new Charity(
                    2L,
                    "Community Food Assistance",
                    "Provide essential food supplies to families and communities in need.",
                    "COMMUNITY",
                    Money.of("15000.00"),
                    true),

            new Charity(
                    3L,
                    "Healthcare for All",
                    "Support access to essential healthcare and medical assistance for vulnerable communities.",
                    "HEALTHCARE",
                    Money.of("30000.00"),
                    true));

    // Donation transactions (Member D - Mohammed Abdelrahman)

    public static final List<Donation> DONATIONS = List.of(

            new Donation(
                    1L,
                    "PN-DN-000001",
                    AMINAH_ID,
                    1L,
                    Money.of("20.00"),
                    false,
                    T0.plusDays(21)),

            new Donation(
                    2L,
                    "PN-DN-000002",
                    AMINAH_ID,
                    2L,
                    Money.of("50.00"),
                    true,
                    T0.plusDays(22)),

            new Donation(
                    3L,
                    "PN-DN-000003",
                    DANIEL_ID,
                    3L,
                    Money.of("10.00"),
                    false,
                    T0.plusDays(10)));

    private DemoData() {
    }

    public static Optional<User> findUserByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return USERS.stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst();
    }

    public static Optional<User> findUserById(Long id) {
        return USERS.stream().filter(u -> u.getId().equals(id)).findFirst();
    }
}
