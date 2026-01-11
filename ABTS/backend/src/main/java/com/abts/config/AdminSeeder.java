package com.abts.config;

import com.abts.model.UserAccount;
import com.abts.model.enums.UserRole;
import com.abts.model.enums.UserStatus;
import com.abts.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {
    private final UserAccountRepository userRepository;

    @Value("${abts.admin.email:admin@abts.tr}")
    private String adminEmail;

    @Value("${abts.admin.password:abts321}")
    private String adminPassword;

    public AdminSeeder(UserAccountRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }
        UserAccount admin = new UserAccount();
        admin.setFullName("Sistem Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(adminPassword);
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);
    }
}
