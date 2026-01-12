package com.example.bankcards.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardResponse(
        String maskedCardNumber,
        String status,
        LocalDate expirationDate,
        BigDecimal balance
) {}
