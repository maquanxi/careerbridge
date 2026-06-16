package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("referral_application")
public class ReferralApplication {

    @TableId
    private Long id;

    private String applicationNo;
    private Long studentId;
    private Long categoryId;
    private Long companyId;
    private Long positionId;
    private Long batchId;
    private LocalDate applicationDate;
    private String period;
    private LocalTime reviewTime;
    private Integer queueNo;
    private String advantageNote;
    private String status;
    private String auditRemark;
    private LocalDateTime createdAt;
}
