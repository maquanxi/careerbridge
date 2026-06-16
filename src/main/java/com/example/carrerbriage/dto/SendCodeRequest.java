package com.example.carrerbriage.dto;

import jakarta.validation.constraints.NotBlank;

public record SendCodeRequest(@NotBlank(message = "手机号不能为空") String phone) {
}
