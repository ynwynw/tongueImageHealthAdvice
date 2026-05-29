package com.tonguehealth.backend.service;

import com.tonguehealth.backend.repository.ChatMessageRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


class ChatServiceTests {

    private final ChatService chatService = new ChatService(
            Mockito.mock(ChatMessageRepository.class),
            Mockito.mock(AiConfigService.class)
    );

    @Test
    void shouldCombineSleepAndPaleTongueAdvice() {
        // 同时包含“泛白”和“12点睡觉”时，应返回组合建议而非固定兜底话术。
        String answer = chatService.buildAnswer("舌色有些泛白，每天都12点睡觉");
        Assertions.assertTrue(answer.contains("舌色偏白"));
        Assertions.assertTrue(answer.contains("23点前入睡"));
    }

    @Test
    void shouldReturnDietAdviceWhenAskingAboutBreakfast() {
        // 询问饮食场景时，应命中饮食建议。
        String answer = chatService.buildAnswer("我现在早上应该吃什么");
        Assertions.assertTrue(answer.contains("饮食上建议清淡为主"));
    }

    @Test
    void shouldReturnQuestionAwareFallbackWhenNoKeywordMatched() {
        // 未命中关键词时，也应包含问题摘要，避免总是同一条回复。
        String answer = chatService.buildAnswer("最近有点焦虑怎么办");
        Assertions.assertTrue(answer.contains("你提到"));
        Assertions.assertTrue(answer.contains("焦虑"));
    }
}
