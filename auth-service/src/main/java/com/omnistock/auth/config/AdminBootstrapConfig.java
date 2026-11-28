package com.omnistock.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.omnistock.auth.entity.User;
import com.omnistock.auth.repository.UserRepository;

@Configuration
public class AdminBootstrapConfig {
    @Bean
    CommandLineRunner createLocalAdminIfConfigured(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${omnistock.admin.username:admin}") String username,
            @Value("${omnistock.admin.email:admin@omnistock.local}") String email,
            @Value("${omnistock.admin.password:}") String password) {
        return args -> {
            if (password == null || password.isBlank()) return;
            if (userRepository.findByUsername(username).isEmpty()) {
                userRepository.save(new User(username, email, passwordEncoder.encode(password), "ADMIN"));
            }
        };
    }
}
