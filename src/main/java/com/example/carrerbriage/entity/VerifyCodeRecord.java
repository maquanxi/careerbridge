package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("verify_code_record")
public class VerifyCodeRecord {

    @TableId
    private Long id;

    private String phone;
    private String code;
    private String bizType;
    private String requestId;
    private String sendStatus;
    private String verifyResult;
    private Integer used;
    private LocalDateTime expireTime;
}
