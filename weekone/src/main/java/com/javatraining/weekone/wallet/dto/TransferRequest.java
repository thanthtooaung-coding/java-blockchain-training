package com.javatraining.weekone.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "Target wallet number is required")
        @Size(min = 1, max = 50)
        String targetWalletNumber,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.0001", message = "Amount must be positive")
        BigDecimal amount,

        String reference
) {}
