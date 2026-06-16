package com.example.carrerbriage.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record BatchOption(
        Long id,
        Long positionId,
        LocalDate batchDate,
        String period,
        LocalTime startTime,
        LocalTime endTime,
        Integer totalQuota,
        Integer availableQuota,
        String channel,
        String status
) {
}
