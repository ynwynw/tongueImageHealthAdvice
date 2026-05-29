package com.tonguehealth.backend.dto.ai;

import jakarta.validation.constraints.Size;


public class AiConfigTestRequest {

    @Size(max = 200, message = "测试问题长度不能超过200")
    private String question;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
