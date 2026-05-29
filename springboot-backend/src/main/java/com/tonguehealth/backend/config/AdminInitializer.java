package com.tonguehealth.backend.config;

import com.tonguehealth.backend.model.UserAccount;
import com.tonguehealth.backend.model.UserRole;
import com.tonguehealth.backend.repository.UserAccountRepository;
import com.tonguehealth.backend.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;

    public AdminInitializer(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public void run(String... args) {
        if (userAccountRepository.existsByUsername("admin")) {
            return;
        }
        // 系统首次启动时自动创建默认管理员账号
        UserAccount userAccount = new UserAccount();
        userAccount.setUsername("admin");
        userAccount.setPasswordHash(PasswordUtil.sha256("123456"));
        userAccount.setNickname("系统管理员");
        userAccount.setRole(UserRole.ADMIN);
        userAccount.setActive(true);
        userAccountRepository.save(userAccount);
    }
}
