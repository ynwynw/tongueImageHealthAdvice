package com.tonguehealth.backend.dto.chat;

import jakarta.validation.constraints.NotBlank;


public class ChatRequest {

    @NotBlank(message = "请输入问题内容")
    private String question;

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
}
