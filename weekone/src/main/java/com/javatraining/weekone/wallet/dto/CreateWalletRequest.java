package com.javatraining.weekone.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateWalletRequest(
        @NotBlank(message = "Wallet number is required")
        @Size(min = 1, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "Wallet number must be alphanumeric or contain hyphens only")
        String walletNumber
) {}
