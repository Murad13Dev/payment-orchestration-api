package com.payment.orchestration.admin.seeder;

import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.admin.enums.AdminStatus;
import com.payment.orchestration.admin.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminSeeder implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder     passwordEncoder;

    @Value("${app.admin.default-email:admin@payment.com}")
    private String defaultEmail;

    @Value("${app.admin.default-password:Admin@123456!}")
    private String defaultPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (adminUserRepository.existsByEmail(defaultEmail)) {
            return;
        }

        AdminUser superAdmin = AdminUser.builder()
                .email(defaultEmail)
                .passwordHash(passwordEncoder.encode(defaultPassword))
                .fullName("Super Admin")
                .role(AdminRole.SUPER_ADMIN)
                .status(AdminStatus.ACTIVE)
                .totpEnabled(false)
                .build();

        adminUserRepository.save(superAdmin);
        log.info("Super admin seeded: {}", defaultEmail);
    }
}
