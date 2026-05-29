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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Optional;


class UserServiceTests {

    private final UserAccountRepository userAccountRepository = Mockito.mock(UserAccountRepository.class);
    private final AuthTokenRepository authTokenRepository = Mockito.mock(AuthTokenRepository.class);
    private final ChatMessageRepository chatMessageRepository = Mockito.mock(ChatMessageRepository.class);
    private final TongueRecordRepository tongueRecordRepository = Mockito.mock(TongueRecordRepository.class);
    private final OperationLogRepository operationLogRepository = Mockito.mock(OperationLogRepository.class);

    private final UserService userService = new UserService(
            userAccountRepository,
            authTokenRepository,
            chatMessageRepository,
            tongueRecordRepository,
            operationLogRepository
    );

    @Test
    void shouldCreateUserWithExpectedRoleAndPasswordHash() {
        AdminUserCreateRequest request = new AdminUserCreateRequest();
        request.setUsername("new_user");
        request.setPassword("123456");
        request.setNickname("新用户");
        request.setRole("admin");
        Mockito.when(userAccountRepository.existsByUsername("new_user")).thenReturn(false);
        Mockito.when(userAccountRepository.save(Mockito.any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createByAdmin(request);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        Mockito.verify(userAccountRepository).save(captor.capture());
        Assertions.assertEquals("new_user", captor.getValue().getUsername());
        Assertions.assertEquals("新用户", captor.getValue().getNickname());
        Assertions.assertEquals(UserRole.ADMIN, captor.getValue().getRole());
        Assertions.assertEquals(PasswordUtil.sha256("123456"), captor.getValue().getPasswordHash());
    }

    @Test
    void shouldRejectDemoteWhenOnlyOneAdminLeft() {
        UserAccount target = buildUser(3L, "target_admin", UserRole.ADMIN);
        AdminUserUpdateRequest request = new AdminUserUpdateRequest();
        request.setRole("user");

        Mockito.when(userAccountRepository.findById(3L)).thenReturn(Optional.of(target));
        Mockito.when(userAccountRepository.countByRole(UserRole.ADMIN)).thenReturn(1L);

        ApiException exception = Assertions.assertThrows(ApiException.class, () -> userService.updateByAdmin(3L, request, null));
        Assertions.assertEquals("系统至少需要保留一个管理员", exception.getMessage());
    }

    @Test
    void shouldDeleteUserWithRelatedDataCleanup() {
        UserAccount operator = buildUser(1L, "管理员", UserRole.ADMIN);
        UserAccount target = buildUser(2L, "普通用户", UserRole.USER);
        Mockito.when(userAccountRepository.findById(2L)).thenReturn(Optional.of(target));

        userService.deleteByAdmin(2L, operator);

        Mockito.verify(authTokenRepository).deleteByUser(target);
        Mockito.verify(chatMessageRepository).deleteByUser(target);
        Mockito.verify(tongueRecordRepository).deleteByUser(target);
        Mockito.verify(operationLogRepository).deleteByUser(target);
        Mockito.verify(userAccountRepository).delete(target);
    }

    private UserAccount buildUser(Long id, String username, UserRole role) {
        UserAccount userAccount = Mockito.spy(new UserAccount());
        Mockito.doReturn(id).when(userAccount).getId();
        userAccount.setUsername(username);
        userAccount.setNickname(username);
        userAccount.setRole(role);
        userAccount.setActive(true);
        userAccount.setPasswordHash(PasswordUtil.sha256("123456"));
        return userAccount;
    }
}
