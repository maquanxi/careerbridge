package com.example.carrerbriage.controller;

import com.example.carrerbriage.common.ApiResponse;
import com.example.carrerbriage.dto.CheckCodeRequest;
import com.example.carrerbriage.dto.SendCodeRequest;
import com.example.carrerbriage.dto.VerifyCodeResponse;
import com.example.carrerbriage.service.VerifyCodeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
public class AuthController {

    private final VerifyCodeService verifyCodeService;

    public AuthController(VerifyCodeService verifyCodeService) {
        this.verifyCodeService = verifyCodeService;
    }

    @PostMapping("/api/auth/send-code")
    public ApiResponse<VerifyCodeResponse> sendCode(@Valid @RequestBody SendCodeRequest request) {
        return ApiResponse.ok("验证码已发送", verifyCodeService.sendVerifyCode(request.phone()));
    }

    @PostMapping("/api/auth/check-code")
    public ApiResponse<VerifyCodeResponse> checkCode(@Valid @RequestBody CheckCodeRequest request) {
        return ApiResponse.ok("认证成功", verifyCodeService.checkVerifyCode(request.phone(), request.code()));
    }

    @RequestMapping("/sendVerifyCode")
    public ApiResponse<VerifyCodeResponse> sendCodeLegacy(HttpServletRequest request) {
        String phone = request.getParameter("phone");
        return ApiResponse.ok("验证码已发送", verifyCodeService.sendVerifyCode(phone));
    }

    @RequestMapping("/checkVerifyCode")
    public ApiResponse<VerifyCodeResponse> checkCodeLegacy(HttpServletRequest request) {
        String phone = request.getParameter("phone");
        String code = request.getParameter("code");
        return ApiResponse.ok("认证成功", verifyCodeService.checkVerifyCode(phone, code));
    }
}
