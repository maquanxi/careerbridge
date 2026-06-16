package com.example.carrerbriage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("internship_category")
public class InternshipCategory {

    @TableId
    private Long id;

    private String categoryCode;
    private String categoryName;
    private String scene;
    private String description;
    private Integer sortOrder;
    private Integer status;
}
