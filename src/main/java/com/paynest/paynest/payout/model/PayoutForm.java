package com.paynest.paynest.payout.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PayoutForm(
        @NotBlank @Size(max = 40) String policyNumber,
        @NotNull Payout.Type type,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull Payout.Channel channel,
        @Size(max = 500) String remarks) {

    public static PayoutForm from(Payout payout) {
        return new PayoutForm(payout.policy().number(), payout.type(), payout.amount(),
                payout.channel(), payout.remarks());
    }
}
