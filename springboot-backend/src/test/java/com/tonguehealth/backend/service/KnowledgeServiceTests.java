package com.tonguehealth.backend.service;

import com.tonguehealth.backend.common.ApiException;
import com.tonguehealth.backend.model.KnowledgeBaseItem;
import com.tonguehealth.backend.repository.KnowledgeBaseItemRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;


class KnowledgeServiceTests {

    private final KnowledgeBaseItemRepository repository = Mockito.mock(KnowledgeBaseItemRepository.class);
    private final KnowledgeService knowledgeService = new KnowledgeService(repository);

    @Test
    void shouldDeleteKnowledgeItemSuccessfully() {
        KnowledgeBaseItem item = new KnowledgeBaseItem();
        item.setTitle("测试条目");
        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(item));

        Map<String, Object> result = knowledgeService.delete(1L);

        Mockito.verify(repository).delete(item);
        Assertions.assertEquals("删除成功", result.get("message"));
        Assertions.assertEquals(1L, result.get("id"));
    }

    @Test
    void shouldThrowWhenKnowledgeItemNotFound() {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        ApiException exception = Assertions.assertThrows(ApiException.class, () -> knowledgeService.delete(99L));
        Assertions.assertEquals("知识条目不存在", exception.getMessage());
    }
}
