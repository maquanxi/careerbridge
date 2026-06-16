package com.example.carrerbriage.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ApplicationRecord(
        String applicationNo,
        String studentName,
        String companyName,
        String positionName,
        String categoryName,
        LocalDate applicationDate,
        String period,
        LocalTime reviewTime,
        Integer queueNo,
        String status,
        String auditRemark
) {
}
