package com.tonguehealth.backend.controller;

import com.tonguehealth.backend.common.PageResponse;
import com.tonguehealth.backend.security.AuthContext;
import com.tonguehealth.backend.service.AuthService;
import com.tonguehealth.backend.service.OperationLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/logs")
public class OperationLogController {

    private final AuthService authService;
    private final OperationLogService operationLogService;

    public OperationLogController(AuthService authService, OperationLogService operationLogService) {
        this.authService = authService;
        this.operationLogService = operationLogService;
    }

    @GetMapping
    public Map<String, Object> list() {
        authService.assertAdmin(AuthContext.get());
        List<Map<String, Object>> result = operationLogService.latestLogs().stream().map(item -> Map.<String, Object>of(
                "id", item.getId(),
                "module", item.getModule(),
                "action", item.getAction(),
                "detail", item.getDetail() == null ? "" : item.getDetail(),
                "ip_address", item.getIpAddress() == null ? "" : item.getIpAddress(),
                "created_at", item.getCreatedAt().toString(),
                "username", item.getUser() == null ? "" : item.getUser().getUsername()
        )).collect(Collectors.toList());
        return PageResponse.of(result);
    }
}
