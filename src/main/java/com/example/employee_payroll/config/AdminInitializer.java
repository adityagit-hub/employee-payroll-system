package com.example.employee_payroll.config;

import com.example.employee_payroll.model.Role;
import com.example.employee_payroll.model.User;
import com.example.employee_payroll.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            return;
        }

        if (adminPassword.isBlank()) {

            System.out.println(
                    "Admin initialization skipped: "
                            + "ADMIN_PASSWORD is not configured"
            );

            return;
        }

        if (adminPassword.length() < 8 ||
                adminPassword.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalArgumentException(
                    "Admin password must contain at least "
                            + "8 characters and at most 72 UTF-8 bytes"
            );
        }

        User admin = new User();

        admin.setName(adminName);
        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(adminPassword)
        );

        admin.setRole(Role.ADMIN);
        admin.setActive(true);

        userRepository.save(admin);

        System.out.println(
                "Administrator account created successfully"
        );
    }
}