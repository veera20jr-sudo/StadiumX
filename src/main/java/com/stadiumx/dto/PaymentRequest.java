package com.stadiumx.dto;

import com.stadiumx.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod

) {
}