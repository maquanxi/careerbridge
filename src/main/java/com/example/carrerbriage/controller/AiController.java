package com.example.carrerbriage.controller;

import com.example.carrerbriage.common.ApiResponse;
import com.example.carrerbriage.dto.AiChatRequest;
import com.example.carrerbriage.service.CareerAssistantService;
import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final CareerAssistantService assistantService;

    public AiController(CareerAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public ApiResponse<Map<String, String>> chat(@RequestBody AiChatRequest request) {
        return ApiResponse.ok(Map.of("answer", assistantService.chat(request)));
    }
}
