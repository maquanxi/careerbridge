package com.example.carrerbriage.controller;

import com.example.carrerbriage.common.ApiResponse;
import com.example.carrerbriage.dto.ApplicationCreateRequest;
import com.example.carrerbriage.dto.ApplicationRecord;
import com.example.carrerbriage.dto.BatchOption;
import com.example.carrerbriage.dto.DashboardStats;
import com.example.carrerbriage.dto.PositionOption;
import com.example.carrerbriage.entity.InternshipCategory;
import com.example.carrerbriage.service.CareerReferralService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping("/api")
public class CareerReferralController {

    private final CareerReferralService referralService;

    public CareerReferralController(CareerReferralService referralService) {
        this.referralService = referralService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<InternshipCategory>> categories() {
        return ApiResponse.ok(referralService.listCategories());
    }

    @GetMapping("/positions")
    public ApiResponse<List<PositionOption>> positions(@RequestParam(required = false) Long categoryId) {
        return ApiResponse.ok(referralService.listPositions(categoryId));
    }

    @GetMapping("/batches")
    public ApiResponse<List<BatchOption>> batches(
            @RequestParam(required = false) Long positionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponse.ok(referralService.listBatches(positionId, date));
    }

    @PostMapping("/applications")
    public ApiResponse<ApplicationRecord> createApplication(@Valid @RequestBody ApplicationCreateRequest request) {
        return ApiResponse.ok("申请已提交", referralService.createApplication(request));
    }

    @GetMapping("/applications")
    public ApiResponse<List<ApplicationRecord>> applications(@RequestParam String phone) {
        return ApiResponse.ok(referralService.listApplications(phone));
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardStats> dashboard(@RequestParam(required = false) String phone) {
        return ApiResponse.ok(referralService.stats(phone));
    }
}
