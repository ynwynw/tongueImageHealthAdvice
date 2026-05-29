package com.tonguehealth.backend.controller;

import com.tonguehealth.backend.common.PageResponse;
import com.tonguehealth.backend.model.UserRole;
import com.tonguehealth.backend.security.AuthContext;
import com.tonguehealth.backend.service.AuthService;
import com.tonguehealth.backend.service.OperationLogService;
import com.tonguehealth.backend.service.TongueRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Map;


@RestController
@RequestMapping("/tongue-records")
public class TongueRecordController {

    private final AuthService authService;
    private final TongueRecordService tongueRecordService;
    private final OperationLogService operationLogService;

    public TongueRecordController(AuthService authService, TongueRecordService tongueRecordService, OperationLogService operationLogService) {
        this.authService = authService;
        this.tongueRecordService = tongueRecordService;
        this.operationLogService = operationLogService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> create(@RequestParam("original_image") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = tongueRecordService.create(file);
        operationLogService.save("舌象记录", "新增记录", String.valueOf(result.get("id")), request);
        return ResponseEntity.ok()
                .contentType(new MediaType("application", "json", StandardCharsets.UTF_8))
                .body(result);
    }

    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String username,
                                    @RequestParam(required = false) String status) {
        if (AuthContext.get().getRole() == UserRole.ADMIN) {
            return PageResponse.of(tongueRecordService.listForAdmin(username, status));
        }
        return PageResponse.of(tongueRecordService.listForCurrentUser(keyword));
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        return tongueRecordService.detail(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id, HttpServletRequest request) {
        authService.assertAdmin(AuthContext.get());
        Map<String, Object> result = tongueRecordService.deleteById(id);
        operationLogService.save("舌象记录", "删除记录", String.valueOf(id), request);
        return result;
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String username,
                                         @RequestParam(required = false) String status,
                                         HttpServletRequest request) {
        authService.assertAdmin(AuthContext.get());
        operationLogService.save("舌象记录", "导出", "导出记录列表", request);
        byte[] content = tongueRecordService.exportCsv(username, status).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tongue-records.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content);
    }
}
