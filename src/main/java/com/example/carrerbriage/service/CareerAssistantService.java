package com.example.carrerbriage.service;

import com.example.carrerbriage.dto.AiChatRequest;
import com.example.carrerbriage.entity.CareerConsultationRecord;
import com.example.carrerbriage.mapper.CareerConsultationRecordMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CareerAssistantService {

    private static final String SYSTEM_PROMPT = """
            你是 Career Bridge 校友企业实习内推平台的智能助手。
            你只能围绕实习方向、企业岗位、内推批次、申请记录、职业准备建议回答。
            当用户询问平台实时数据时，优先使用工具查询数据库，不要编造岗位和名额。
            回答要简洁、具体、适合学生用户。
            """;

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;
    private final CareerAssistantTools tools;
    private final CareerConsultationRecordMapper consultationRecordMapper;

    public CareerAssistantService(
            ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
            CareerAssistantTools tools,
            CareerConsultationRecordMapper consultationRecordMapper
    ) {
        this.chatClientBuilderProvider = chatClientBuilderProvider;
        this.tools = tools;
        this.consultationRecordMapper = consultationRecordMapper;
    }

    public String chat(AiChatRequest request) {
        if (request == null || !StringUtils.hasText(request.message())) {
            throw new IllegalArgumentException("请输入问题");
        }

        String answer = callModel(request);
        saveConsultation(request, answer, answer.startsWith("当前未启用") ? "database-fallback" : "career-agent");
        return answer;
    }

    private String callModel(AiChatRequest request) {
        try {
            ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
            if (builder == null) {
                return fallbackAnswer(request);
            }
            return builder.build()
                    .prompt()
                    .system(SYSTEM_PROMPT)
                    .tools(tools)
                    .user("手机号：" + nullToEmpty(request.phone()) + "\n问题：" + request.message())
                    .call()
                    .content();
        } catch (Exception ex) {
            return fallbackAnswer(request);
        }
    }

    private String fallbackAnswer(AiChatRequest request) {
        String message = request.message();
        String phone = request.phone();
        if (containsAny(message, "方向", "类别", "分类")) {
            return tools.listInternshipCategories();
        }
        if (containsAny(message, "岗位", "企业", "实习", "内推")) {
            return tools.listOpenPositions();
        }
        if (containsAny(message, "记录", "申请", "我的")) {
            return tools.listApplicationsByPhone(phone);
        }
        if (containsAny(message, "统计", "数量", "多少")) {
            return tools.getApplicationStats(phone);
        }
        return "当前未启用模型对话，我可以先帮你查询实习方向、开放岗位、我的申请记录和平台统计。";
    }

    private void saveConsultation(AiChatRequest request, String answer, String modelName) {
        CareerConsultationRecord record = new CareerConsultationRecord();
        record.setPhone(request.phone());
        record.setQuestion(request.message());
        record.setAnswer(answer);
        record.setModelName(modelName);
        consultationRecordMapper.insert(record);
    }

    private boolean containsAny(String value, String... keywords) {
        if (value == null) {
            return false;
        }
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
