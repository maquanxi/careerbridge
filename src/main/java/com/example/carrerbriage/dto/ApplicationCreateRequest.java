package com.example.carrerbriage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApplicationCreateRequest(
        @NotNull(message = "请选择实习方向") Long categoryId,
        @NotNull(message = "请选择企业岗位") Long positionId,
        Long batchId,
        Long slotId,
        @NotBlank(message = "请输入姓名") String studentName,
        @NotBlank(message = "请输入手机号") String phone,
        String studentNo,
        String note
) {

    public Long effectiveBatchId() {
        return batchId != null ? batchId : slotId;
    }
}
