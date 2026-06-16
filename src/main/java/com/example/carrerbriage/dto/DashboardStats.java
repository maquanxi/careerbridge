package com.example.carrerbriage.dto;

public record DashboardStats(
        Long openPositions,
        Long availableBatches,
        Long myApplications,
        Long referredApplications,
        Long pendingApplications
) {
}
