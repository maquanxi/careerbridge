package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("career_consultation_record")
public class CareerConsultationRecord {

    @TableId
    private Long id;

    private Long studentId;
    private String phone;
    private String question;
    private String answer;
    private String modelName;
    private LocalDateTime createdAt;
}
