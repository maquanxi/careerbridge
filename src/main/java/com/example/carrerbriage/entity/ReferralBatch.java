package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("referral_batch")
public class ReferralBatch {

    @TableId
    private Long id;

    private String batchNo;
    private Long positionId;
    private LocalDate batchDate;
    private String period;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer totalQuota;
    private Integer availableQuota;
    private String channel;
    private LocalDateTime deadlineTime;
    private String status;
}
