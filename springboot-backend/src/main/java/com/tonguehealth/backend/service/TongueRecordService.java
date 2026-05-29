package com.tonguehealth.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tonguehealth.backend.common.ApiException;
import com.tonguehealth.backend.model.RecordStatus;
import com.tonguehealth.backend.model.TongueRecord;
import com.tonguehealth.backend.model.UserAccount;
import com.tonguehealth.backend.model.UserRole;
import com.tonguehealth.backend.repository.TongueRecordRepository;
import com.tonguehealth.backend.security.AuthContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class TongueRecordService {

    private static final Logger logger = LoggerFactory.getLogger(TongueRecordService.class);

    private final TongueRecordRepository tongueRecordRepository;
    private final FileStorageService fileStorageService;
    private final AiAnalysisService aiAnalysisService;
    private final ObjectMapper objectMapper;

    public TongueRecordService(TongueRecordRepository tongueRecordRepository,
                               FileStorageService fileStorageService,
                               AiAnalysisService aiAnalysisService,
                               ObjectMapper objectMapper) {
        this.tongueRecordRepository = tongueRecordRepository;
        this.fileStorageService = fileStorageService;
        this.aiAnalysisService = aiAnalysisService;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> create(MultipartFile file) {
        UserAccount currentUser = AuthContext.get();
        logger.info("创建舌象记录: username={}, filename={}, size={}KB",
                currentUser.getUsername(), file.getOriginalFilename(), file.getSize() / 1024);

        String originalPath = fileStorageService.saveOriginal(file);
        logger.debug("原始图片保存成功: path={}", originalPath);

        // 先落库创建处理中记录，再回填分析结果，便于追踪任务状态。
        TongueRecord record = new TongueRecord();
        record.setUser(currentUser);
        record.setOriginalImagePath(originalPath);
        record.setStatus(RecordStatus.PROCESSING);
        tongueRecordRepository.save(record);
        logger.debug("舌象记录初始化: recordId={}, status=PROCESSING", record.getId());

        logger.info("开始AI分析: recordId={}", record.getId());
        Map<String, Object> analysis = aiAnalysisService.analyze(originalPath);
        logger.info("AI分析完成: recordId={}, tongueColor={}, confidence={}",
                record.getId(), analysis.get("tongue_color"), analysis.get("confidence"));

        record.setProcessedImagePath(fileStorageService.saveProcessedBase64((String) analysis.get("processed_image_base64")));
        record.setStatus(RecordStatus.COMPLETED);
        record.setTongueColor((String) analysis.get("tongue_color"));
        record.setCoatingColor((String) analysis.get("coating_color"));
        record.setTongueShape((String) analysis.get("tongue_shape"));

        Object confidenceValue = analysis.get("confidence");
        record.setConfidence(confidenceValue == null ? 0D : ((Number) confidenceValue).doubleValue());
        record.setConstitutionSummary(trimToLength((String) analysis.get("constitution_summary"), 2000));
        record.setHealthInterpretation(trimToLength((String) analysis.get("health_interpretation"), 2000));
        record.setSuggestionText(trimToLength((String) analysis.get("suggestion_text"), 2000));

        try {
            // 原始结果入库时剔除大体积 base64，避免字段膨胀导致写库失败。
            Map<String, Object> rawAnalysis = new LinkedHashMap<>(analysis);
            if (rawAnalysis.containsKey("processed_image_base64")) {
                rawAnalysis.put("processed_image_base64", "[omitted]");
            }
            record.setRawAiResult(objectMapper.writeValueAsString(rawAnalysis));
        } catch (Exception exception) {
            logger.error("序列化AI结果失败: recordId={}", record.getId(), exception);
            record.setRawAiResult("{}");
        }

        tongueRecordRepository.save(record);
        logger.info("舌象记录创建成功: recordId={}, username={}", record.getId(), currentUser.getUsername());
        return toMap(record);
    }

    public List<Map<String, Object>> listForCurrentUser(String keyword) {
        UserAccount currentUser = AuthContext.get();
        List<TongueRecord> records = (keyword == null || keyword.isBlank())
                ? tongueRecordRepository.findByUserWithJoin(currentUser)
                : tongueRecordRepository.findByUserAndTongueColorContainingIgnoreCaseWithJoin(currentUser, keyword);
        return records.stream().map(this::toMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> listForAdmin(String username, String status) {
        return tongueRecordRepository.findAllWithUserOrderByCreatedAtDesc().stream()
                .filter(item -> username == null || username.isBlank() || item.getUser().getUsername().contains(username))
                .filter(item -> status == null || status.isBlank() || item.getStatus().name().equalsIgnoreCase(status))
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> detail(Long id) {
        TongueRecord record = tongueRecordRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "舌象记录不存在"));

        UserAccount currentUser = AuthContext.get();
        if (!record.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "无权查看该记录");
        }
        return toMap(record);
    }

    @Transactional
    public Map<String, Object> deleteById(Long id) {
        logger.info("删除舌象记录: recordId={}", id);
        TongueRecord record = tongueRecordRepository.findByIdWithUser(id)
                .orElseThrow(() -> {
                    logger.warn("删除失败: 记录不存在, recordId={}", id);
                    return new ApiException(HttpStatus.NOT_FOUND, "舌象记录不存在");
                });
        tongueRecordRepository.delete(record);
        logger.info("舌象记录删除成功: recordId={}, username={}", id, record.getUser().getUsername());
        return Map.of("message", "删除成功", "id", id);
    }

    public String exportCsv(String username, String status) {
        StringBuilder builder = new StringBuilder();
        builder.append("ID,用户名,舌色,苔色,舌形,状态,创建时间\n");
        for (Map<String, Object> item : listForAdmin(username, status)) {
            builder.append(item.get("id")).append(',')
                    .append(item.get("username")).append(',')
                    .append(item.get("tongue_color")).append(',')
                    .append(item.get("coating_color")).append(',')
                    .append(item.get("tongue_shape")).append(',')
                    .append(item.get("status")).append(',')
                    .append(item.get("created_at_display")).append('\n');
        }
        return builder.toString();
    }

    private Map<String, Object> toMap(TongueRecord record) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", record.getId());
        result.put("username", record.getUser().getUsername());
        result.put("original_image", record.getOriginalImagePath());
        result.put("processed_image", record.getProcessedImagePath());
        result.put("status", record.getStatus().name().toLowerCase());
        result.put("tongue_color", record.getTongueColor());
        result.put("coating_color", record.getCoatingColor());
        result.put("tongue_shape", record.getTongueShape());
        result.put("confidence", record.getConfidence());
        result.put("constitution_summary", record.getConstitutionSummary());
        result.put("health_interpretation", record.getHealthInterpretation());
        result.put("suggestion_text", record.getSuggestionText());
        result.put("raw_ai_result", record.getRawAiResult());
        result.put("created_at", record.getCreatedAt());
        result.put("updated_at", record.getUpdatedAt());
        result.put("created_at_display", record.getCreatedAt().toString().replace('T', ' '));
        return result;
    }

    private String trimToLength(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
