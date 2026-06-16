package com.example.carrerbriage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aliyun.verify-code")
public record AliyunVerifyCodeProperties(
        String accessKeyId,
        String accessKeySecret,
        String endpoint,
        String templateCode,
        String signName,
        String templateParam
) {
}
