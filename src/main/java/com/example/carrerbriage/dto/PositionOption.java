package com.example.carrerbriage.dto;

import java.math.BigDecimal;

public record PositionOption(
        Long id,
        Long categoryId,
        String companyName,
        String positionName,
        String workCity,
        String workMode,
        String educationRequirement,
        String skillRequirement,
        String positionDescription,
        BigDecimal referralBonus
) {
}
