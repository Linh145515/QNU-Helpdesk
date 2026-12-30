package com.qnu.helpdesk.config;

import com.qnu.helpdesk.entity.User;
import com.qnu.helpdesk.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@Profile("dev")
public class DataInitializer {

    @Value("${DEMO_PASSWORD}")
    private String demoPassword;

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            createUser(userRepository, passwordEncoder,
                    "manager", "Nguoi quan ly", "MANAGER");

            createUser(userRepository, passwordEncoder,
                    "technician", "Ky thuat vien", "TECHNICIAN");

            createUser(userRepository, passwordEncoder,
                    "user", "Nguoi dung", "USER");
        };
    }

    private void createUser(
            UserRepository repository,
            PasswordEncoder encoder,
            String username,
            String fullName,
            String role) {

        if (!repository.existsByUsername(username)) {

            User user = new User();

            user.setUsername(username);
            user.setPassword(encoder.encode(demoPassword));
            user.setFullName(fullName);
            user.setRole(role);

            repository.save(user);

            System.out.println("Created account: " + username);
        }
    }
}
