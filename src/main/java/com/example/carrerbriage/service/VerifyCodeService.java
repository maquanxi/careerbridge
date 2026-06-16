package com.example.carrerbriage.service;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeResponseBody;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.example.carrerbriage.config.AliyunVerifyCodeProperties;
import com.example.carrerbriage.dto.VerifyCodeResponse;
import com.example.carrerbriage.entity.VerifyCodeRecord;
import com.example.carrerbriage.mapper.VerifyCodeRecordMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class VerifyCodeService {

    private final AliyunVerifyCodeProperties properties;
    private final VerifyCodeRecordMapper verifyCodeRecordMapper;

    public VerifyCodeService(AliyunVerifyCodeProperties properties, VerifyCodeRecordMapper verifyCodeRecordMapper) {
        this.properties = properties;
        this.verifyCodeRecordMapper = verifyCodeRecordMapper;
    }

    public VerifyCodeResponse sendVerifyCode(String phone) {
        requireAliyunConfig();

        SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                .setTemplateCode(properties.templateCode())
                .setPhoneNumber(phone)
                .setSignName(properties.signName())
                .setTemplateParam(properties.templateParam());

        try {
            SendSmsVerifyCodeResponse response = createClient().sendSmsVerifyCodeWithOptions(request, new RuntimeOptions());
            SendSmsVerifyCodeResponseBody body = response.getBody();
            String requestId = body == null ? null : body.getRequestId();
            String code = body != null && body.getModel() != null ? body.getModel().getVerifyCode() : null;
            boolean success = body != null && (Boolean.TRUE.equals(body.getSuccess()) || "OK".equalsIgnoreCase(body.getCode()));
            saveSendRecord(phone, code, requestId, success ? "SUCCESS" : "FAIL");
            if (!success) {
                throw new IllegalStateException(body == null ? "短信验证码发送失败" : body.getMessage());
            }
            return new VerifyCodeResponse(phone, requestId, null);
        } catch (TeaException ex) {
            saveSendRecord(phone, null, null, "FAIL");
            throw new IllegalStateException("短信验证码发送失败：" + ex.getMessage(), ex);
        } catch (Exception ex) {
            saveSendRecord(phone, null, null, "FAIL");
            throw new IllegalStateException("短信验证码发送失败：" + ex.getMessage(), ex);
        }
    }

    public VerifyCodeResponse checkVerifyCode(String phone, String code) {
        requireAliyunConfig();

        CheckSmsVerifyCodeRequest request = new CheckSmsVerifyCodeRequest()
                .setPhoneNumber(phone)
                .setVerifyCode(code);

        try {
            CheckSmsVerifyCodeResponse response = createClient().checkSmsVerifyCodeWithOptions(request, new RuntimeOptions());
            CheckSmsVerifyCodeResponseBody body = response.getBody();
            String verifyResult = body != null && body.getModel() != null ? body.getModel().getVerifyResult() : null;
            boolean success = body != null
                    && (Boolean.TRUE.equals(body.getSuccess()) || "OK".equalsIgnoreCase(body.getCode()))
                    && ("PASS".equalsIgnoreCase(verifyResult) || "OK".equalsIgnoreCase(verifyResult));
            saveCheckRecord(phone, code, verifyResult, success);
            if (!success) {
                throw new IllegalArgumentException("短信验证码验证失败");
            }
            return new VerifyCodeResponse(phone, null, verifyResult);
        } catch (TeaException ex) {
            saveCheckRecord(phone, code, "FAIL", false);
            throw new IllegalArgumentException("短信验证码验证失败：" + ex.getMessage(), ex);
        } catch (Exception ex) {
            saveCheckRecord(phone, code, "FAIL", false);
            throw new IllegalArgumentException("短信验证码验证失败：" + ex.getMessage(), ex);
        }
    }

    private Client createClient() throws Exception {
        Config config = new Config()
                .setAccessKeyId(properties.accessKeyId())
                .setAccessKeySecret(properties.accessKeySecret())
                .setEndpoint(properties.endpoint());
        return new Client(config);
    }

    private void requireAliyunConfig() {
        if (!StringUtils.hasText(properties.accessKeyId()) || !StringUtils.hasText(properties.accessKeySecret())) {
            throw new IllegalStateException("请先配置阿里云号码认证 AccessKey");
        }
    }

    private void saveSendRecord(String phone, String code, String requestId, String sendStatus) {
        VerifyCodeRecord record = new VerifyCodeRecord();
        record.setPhone(phone);
        record.setCode(code);
        record.setBizType("LOGIN");
        record.setRequestId(requestId);
        record.setSendStatus(sendStatus);
        record.setUsed(0);
        record.setExpireTime(LocalDateTime.now().plusMinutes(5));
        verifyCodeRecordMapper.insert(record);
    }

    private void saveCheckRecord(String phone, String code, String verifyResult, boolean used) {
        VerifyCodeRecord record = new VerifyCodeRecord();
        record.setPhone(phone);
        record.setCode(code);
        record.setBizType("LOGIN");
        record.setSendStatus("CHECK");
        record.setVerifyResult(verifyResult);
        record.setUsed(used ? 1 : 0);
        verifyCodeRecordMapper.insert(record);
    }
}
