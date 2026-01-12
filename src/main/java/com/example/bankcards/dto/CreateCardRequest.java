package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCardRequest(
        @NotNull String cardNumber,
        @NotNull LocalDate expirationDate,
        @NotNull BigDecimal initialBalance
) {}
