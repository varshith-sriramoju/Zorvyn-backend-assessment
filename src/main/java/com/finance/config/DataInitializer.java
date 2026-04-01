package com.finance.config;

import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.repository.RoleRepository;
import com.finance.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if roles already exist
            if (!roleRepository.findByName("ADMIN").isPresent()) {
                Role adminRole = new Role("ADMIN", "Administrator with full access");
                roleRepository.save(adminRole);
            }

            if (!roleRepository.findByName("ANALYST").isPresent()) {
                Role analystRole = new Role("ANALYST", "Analyst can view records and access insights");
                roleRepository.save(analystRole);
            }

            if (!roleRepository.findByName("VIEWER").isPresent()) {
                Role viewerRole = new Role("VIEWER", "Viewer can only view dashboard data");
                roleRepository.save(viewerRole);
            }

            // Create default admin user if not exists
            if (!userRepository.existsByUsername("admin")) {
                Role adminRole = roleRepository.findByName("ADMIN").get();
                User adminUser = new User(
                        "admin",
                        "admin@finance.com",
                        passwordEncoder.encode("admin123"),
                        adminRole
                );
                userRepository.save(adminUser);
            }

            // Create default analyst user
            if (!userRepository.existsByUsername("analyst")) {
                Role analystRole = roleRepository.findByName("ANALYST").get();
                User analystUser = new User(
                        "analyst",
                        "analyst@finance.com",
                        passwordEncoder.encode("analyst123"),
                        analystRole
                );
                userRepository.save(analystUser);
            }

            // Create default viewer user
            if (!userRepository.existsByUsername("viewer")) {
                Role viewerRole = roleRepository.findByName("VIEWER").get();
                User viewerUser = new User(
                        "viewer",
                        "viewer@finance.com",
                        passwordEncoder.encode("viewer123"),
                        viewerRole
                );
                userRepository.save(viewerUser);
            }

            System.out.println("=================================");
            System.out.println("Default users initialized:");
            System.out.println("Admin - username: admin, password: admin123");
            System.out.println("Analyst - username: analyst, password: analyst123");
            System.out.println("Viewer - username: viewer, password: viewer123");
            System.out.println("=================================");
        };
    }
}
