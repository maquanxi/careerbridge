package com.example.carrerbriage.service;

import com.example.carrerbriage.dto.ApplicationRecord;
import com.example.carrerbriage.dto.BatchOption;
import com.example.carrerbriage.dto.DashboardStats;
import com.example.carrerbriage.dto.PositionOption;
import com.example.carrerbriage.entity.InternshipCategory;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class CareerAssistantTools {

    private final CareerReferralService referralService;

    public CareerAssistantTools(CareerReferralService referralService) {
        this.referralService = referralService;
    }

    @Tool(description = "查询 Career Bridge 当前开放的实习方向")
    public String listInternshipCategories() {
        List<InternshipCategory> categories = referralService.listCategories();
        if (categories.isEmpty()) {
            return "当前暂无开放的实习方向。";
        }
        return categories.stream()
                .map(item -> item.getCategoryName() + "：" + nullToEmpty(item.getDescription()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "查询 Career Bridge 当前开放的企业实习岗位")
    public String listOpenPositions() {
        List<PositionOption> positions = referralService.listPositions(null);
        if (positions.isEmpty()) {
            return "当前暂无开放岗位。";
        }
        return positions.stream()
                .limit(10)
                .map(item -> item.companyName() + " - " + item.positionName()
                        + "，城市：" + nullToEmpty(item.workCity())
                        + "，方式：" + nullToEmpty(item.workMode()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "查询某个手机号对应学生的内推申请记录")
    public String listApplicationsByPhone(String phone) {
        List<ApplicationRecord> records = referralService.listApplications(phone);
        if (records.isEmpty()) {
            return "该手机号暂无内推申请记录。";
        }
        return records.stream()
                .map(item -> item.companyName() + " - " + item.positionName()
                        + "，状态：" + item.status()
                        + "，日期：" + item.applicationDate())
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "查询 Career Bridge 平台和当前手机号的申请统计")
    public String getApplicationStats(String phone) {
        DashboardStats stats = referralService.stats(phone);
        return "开放岗位 " + stats.openPositions()
                + " 个，可申请批次 " + stats.availableBatches()
                + " 个，我的申请 " + stats.myApplications()
                + " 个，已内推 " + stats.referredApplications()
                + " 个，待确认 " + stats.pendingApplications() + " 个。";
    }

    @Tool(description = "查询某个岗位在指定日期的可申请内推批次")
    public String listAvailableBatches(Long positionId, String date) {
        LocalDate batchDate = date == null || date.isBlank() ? null : LocalDate.parse(date);
        List<BatchOption> batches = referralService.listBatches(positionId, batchDate);
        if (batches.isEmpty()) {
            return "当前条件下暂无可申请批次。";
        }
        return batches.stream()
                .map(item -> item.batchDate() + " " + item.period()
                        + " " + item.startTime() + "-" + item.endTime()
                        + "，剩余 " + item.availableQuota() + "/" + item.totalQuota())
                .collect(Collectors.joining("\n"));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
