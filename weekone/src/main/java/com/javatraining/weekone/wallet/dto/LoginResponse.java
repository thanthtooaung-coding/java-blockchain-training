package com.javatraining.weekone.wallet.dto;

import java.util.Set;

public record LoginResponse(
        String token,
        String username,
        Set<String> roles
) {}
