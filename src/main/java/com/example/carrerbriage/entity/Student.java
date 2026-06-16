package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("student")
public class Student {

    @TableId
    private Long id;

    private String studentNo;
    private String realName;
    private String gender;
    private String phone;
    private String email;
    private String college;
    private String major;
    private String grade;
    private String resumeUrl;
    private String skills;
    private Integer status;
}
