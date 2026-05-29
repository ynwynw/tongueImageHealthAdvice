package com.tonguehealth.backend.service;

import com.tonguehealth.backend.common.ApiException;
import com.tonguehealth.backend.dto.user.AdminUserCreateRequest;
import com.tonguehealth.backend.dto.user.AdminUserUpdateRequest;
import com.tonguehealth.backend.model.UserAccount;
import com.tonguehealth.backend.model.UserRole;
import com.tonguehealth.backend.repository.AuthTokenRepository;
import com.tonguehealth.backend.repository.ChatMessageRepository;
import com.tonguehealth.backend.repository.OperationLogRepository;
import com.tonguehealth.backend.repository.TongueRecordRepository;
import com.tonguehealth.backend.repository.UserAccountRepository;
import com.tonguehealth.backend.util.PasswordUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final AuthTokenRepository authTokenRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final TongueRecordRepository tongueRecordRepository;
    private final OperationLogRepository operationLogRepository;

    public UserService(UserAccountRepository userAccountRepository,
                       AuthTokenRepository authTokenRepository,
                       ChatMessageRepository chatMessageRepository,
                       TongueRecordRepository tongueRecordRepository,
                       OperationLogRepository operationLogRepository) {
        this.userAccountRepository = userAccountRepository;
        this.authTokenRepository = authTokenRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.tongueRecordRepository = tongueRecordRepository;
        this.operationLogRepository = operationLogRepository;
    }

    public List<Map<String, Object>> listAll() {
        return userAccountRepository.findAll().stream()
                .sorted(Comparator.comparing(UserAccount::getId))
                .map(this::mapUser)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createByAdmin(AdminUserCreateRequest request) {
        String username = normalize(request.getUsername());
        if (username.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "用户名不能为空");
        }
        if (userAccountRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "用户名已存在");
        }

        UserRole role = parseRole(request.getRole());
        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(username);
        userAccount.setPasswordHash(PasswordUtil.sha256(request.getPassword()));
        userAccount.setNickname(normalize(request.getNickname()).isBlank() ? username : normalize(request.getNickname()));
        userAccount.setPhone(normalize(request.getPhone()));
        userAccount.setRole(role);
        userAccount.setActive(request.getIsActive() == null ? Boolean.TRUE : request.getIsActive());
        userAccountRepository.save(userAccount);
        return mapUser(userAccount);
    }

    @Transactional
    public Map<String, Object> updateByAdmin(Long id, AdminUserUpdateRequest request, UserAccount operator) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));

        boolean changed = false;
        if (request.getIsActive() != null) {
            userAccount.setActive(request.getIsActive());
            changed = true;
        }

        if (request.getRole() != null && !request.getRole().isBlank()) {
            UserRole newRole = parseRole(request.getRole());
            if (userAccount.getRole() == UserRole.ADMIN && newRole != UserRole.ADMIN && userAccountRepository.countByRole(UserRole.ADMIN) <= 1) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "系统至少需要保留一个管理员");
            }
            if (operator != null && operator.getId().equals(userAccount.getId()) && newRole != UserRole.ADMIN) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "不能将当前登录账号降级为普通用户");
            }
            userAccount.setRole(newRole);
            changed = true;
        }

        if (!changed) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请提交需要更新的字段");
        }

        userAccountRepository.save(userAccount);
        return mapUser(userAccount);
    }

    @Transactional
    public Map<String, Object> deleteByAdmin(Long id, UserAccount operator) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));

        if (operator != null && operator.getId().equals(userAccount.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "不能注销当前登录账号");
        }
        if (userAccount.getRole() == UserRole.ADMIN && userAccountRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "系统至少需要保留一个管理员");
        }

        // 注销时清理该用户的关联业务数据，避免外键约束导致删除失败。
        authTokenRepository.deleteByUser(userAccount);
        chatMessageRepository.deleteByUser(userAccount);
        tongueRecordRepository.deleteByUser(userAccount);
        operationLogRepository.deleteByUser(userAccount);
        userAccountRepository.delete(userAccount);

        return Map.of("message", "注销成功", "id", id);
    }

    public Map<String, Object> mapUser(UserAccount userAccount) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", userAccount.getId());
        result.put("username", userAccount.getUsername());
        result.put("nickname", userAccount.getNickname());
        result.put("phone", userAccount.getPhone());
        result.put("role", userAccount.getRole().name().toLowerCase());
        result.put("is_active", userAccount.getActive());
        result.put("date_joined", userAccount.getCreatedAt());
        return result;
    }

    private UserRole parseRole(String value) {
        String normalized = normalize(value).toLowerCase();
        return switch (normalized) {
            case "admin", "管理员" -> UserRole.ADMIN;
            case "user", "普通用户" -> UserRole.USER;
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "角色仅支持：管理员、普通用户");
        };
    }

    private String normalize(String text) {
        return text == null ? "" : text.trim();
    }
}
