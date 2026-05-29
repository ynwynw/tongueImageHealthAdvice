package com.tonguehealth.backend.dto.ai;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;


public class AiConfigUpdateRequest {

    @NotNull(message = "请设置是否启用模型回复")
    private Boolean enabled;

    @NotBlank(message = "请输入提供方名称")
    @Size(max = 255, message = "提供方名称长度不能超过255")
    private String providerName;

    @NotBlank(message = "请输入模型接口地址")
    @Size(max = 500, message = "模型接口地址长度不能超过500")
    private String endpointUrl;

    // 可为空：空字符串表示保留原有密钥（若已有）。
    @Size(max = 512, message = "API Key 长度不能超过512")
    private String apiKey;

    @NotBlank(message = "请输入模型名称")
    @Size(max = 120, message = "模型名称长度不能超过120")
    private String model;

    @NotNull(message = "请设置温度参数")
    @DecimalMin(value = "0", message = "温度参数不能小于0")
    @DecimalMax(value = "2", message = "温度参数不能大于2")
    private Double temperature;

    @NotNull(message = "请设置最大输出 Token")
    @Min(value = 64, message = "最大输出 Token 不能小于64")
    @Max(value = 4096, message = "最大输出 Token 不能大于4096")
    private Integer maxTokens;

    @NotNull(message = "请设置接口超时时间")
    @Min(value = 1000, message = "超时时间不能小于1000毫秒")
    @Max(value = 60000, message = "超时时间不能大于60000毫秒")
    private Integer timeoutMs;

    @Size(max = 2000, message = "系统提示词长度不能超过2000")
    private String systemPrompt;

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getEndpointUrl() {
        return endpointUrl;
    }

    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }
}
