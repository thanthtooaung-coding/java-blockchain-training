package com.javatraining.weekone.wallet.dto;

import java.math.BigDecimal;

public record WalletResponse(
        Long id,
        String walletNumber,
        BigDecimal balance,
        Long version
) {}
