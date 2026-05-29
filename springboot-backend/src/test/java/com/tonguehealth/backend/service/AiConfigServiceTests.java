package com.tonguehealth.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tonguehealth.backend.common.ApiException;
import com.tonguehealth.backend.dto.ai.AiConfigUpdateRequest;
import com.tonguehealth.backend.model.AiProviderConfig;
import com.tonguehealth.backend.repository.AiProviderConfigRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Optional;


class AiConfigServiceTests {

    @Test
    void shouldKeepExistingApiKeyWhenRequestKeyIsBlank() {
        AiProviderConfigRepository repository = Mockito.mock(AiProviderConfigRepository.class);
        AiProviderConfig existing = new AiProviderConfig();
        existing.setApiKey("sk-test-exist");
        existing.setEnabled(false);
        Mockito.when(repository.findTopByOrderByIdDesc()).thenReturn(Optional.of(existing));
        Mockito.when(repository.save(Mockito.any(AiProviderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AiConfigService service = new AiConfigService(repository, new ObjectMapper());

        AiConfigUpdateRequest request = buildRequest();
        request.setEnabled(true);
        request.setApiKey("");
        service.save(request);

        ArgumentCaptor<AiProviderConfig> captor = ArgumentCaptor.forClass(AiProviderConfig.class);
        Mockito.verify(repository).save(captor.capture());
        // 当请求没有传新密钥时，必须保留原有密钥，避免配置被误清空。
        Assertions.assertEquals("sk-test-exist", captor.getValue().getApiKey());
    }

    @Test
    void shouldRejectEnableRequestWhenApiKeyMissing() {
        AiProviderConfigRepository repository = Mockito.mock(AiProviderConfigRepository.class);
        Mockito.when(repository.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
        AiConfigService service = new AiConfigService(repository, new ObjectMapper());

        AiConfigUpdateRequest request = buildRequest();
        request.setEnabled(true);
        request.setApiKey("");

        // 启用模型回复时必须具备可用密钥。
        ApiException exception = Assertions.assertThrows(ApiException.class, () -> service.save(request));
        Assertions.assertEquals("启用模型回复前请先填写 API Key", exception.getMessage());
    }

    private AiConfigUpdateRequest buildRequest() {
        AiConfigUpdateRequest request = new AiConfigUpdateRequest();
        request.setEnabled(false);
        request.setProviderName("OpenAI-Compatible");
        request.setEndpointUrl("https://api.openai.com/v1/chat/completions");
        request.setModel("gpt-4o-mini");
        request.setTemperature(0.7D);
        request.setMaxTokens(600);
        request.setTimeoutMs(15000);
        request.setSystemPrompt("test");
        return request;
    }
}
