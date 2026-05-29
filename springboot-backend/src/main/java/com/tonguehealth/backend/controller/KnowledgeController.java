package com.tonguehealth.backend.controller;

import com.tonguehealth.backend.common.PageResponse;
import com.tonguehealth.backend.dto.knowledge.KnowledgeRequest;
import com.tonguehealth.backend.model.UserRole;
import com.tonguehealth.backend.security.AuthContext;
import com.tonguehealth.backend.service.AuthService;
import com.tonguehealth.backend.service.KnowledgeService;
import com.tonguehealth.backend.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    private final AuthService authService;
    private final KnowledgeService knowledgeService;
    private final OperationLogService operationLogService;

    public KnowledgeController(AuthService authService, KnowledgeService knowledgeService, OperationLogService operationLogService) {
        this.authService = authService;
        this.knowledgeService = knowledgeService;
        this.operationLogService = operationLogService;
    }

    @GetMapping
    public Object list() {
        boolean adminMode = AuthContext.get().getRole() == UserRole.ADMIN;
        return PageResponse.of(knowledgeService.list(adminMode));
    }

    @PostMapping
    public Object create(@Valid @RequestBody KnowledgeRequest request, HttpServletRequest servletRequest) {
        authService.assertAdmin(AuthContext.get());
        Object result = knowledgeService.create(request);
        operationLogService.save("知识库", "新增", request.getTitle(), servletRequest);
        return result;
    }

    @PutMapping("/{id}")
    public Object update(@PathVariable Long id, @Valid @RequestBody KnowledgeRequest request, HttpServletRequest servletRequest) {
        authService.assertAdmin(AuthContext.get());
        Object result = knowledgeService.update(id, request);
        operationLogService.save("知识库", "编辑", request.getTitle(), servletRequest);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        authService.assertAdmin(AuthContext.get());
        Map<String, Object> result = knowledgeService.delete(id);
        operationLogService.save("知识库", "删除", String.valueOf(result.get("title")), servletRequest);
        return result;
    }
}
