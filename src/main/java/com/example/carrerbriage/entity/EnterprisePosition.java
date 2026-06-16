package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

@Data
@TableName("enterprise_position")
public class EnterprisePosition {

    @TableId
    private Long id;

    private String positionCode;
    private Long companyId;
    private Long categoryId;
    private Long referrerId;
    private String positionName;
    private String workCity;
    private String workMode;
    private String educationRequirement;
    private String skillRequirement;
    private String positionDescription;
    private BigDecimal referralBonus;
    private Integer status;
}
