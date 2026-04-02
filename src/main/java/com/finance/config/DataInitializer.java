package com.finance.config;

import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.entity.FinancialRecord;
import com.finance.repository.RoleRepository;
import com.finance.repository.UserRepository;
import com.finance.repository.FinancialRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(RoleRepository roleRepository,
                                     UserRepository userRepository,
                                     FinancialRecordRepository financialRecordRepository,
                                     PasswordEncoder passwordEncoder) {
        return args -> {
            try {
                System.out.println("\n========== INITIALIZING DATA ==========");

                // Create roles
                System.out.println("Creating roles...");
                Role adminRole = roleRepository.findByName("ADMIN")
                        .orElseGet(() -> roleRepository.save(new Role("ADMIN", "Administrator with full access")));
                System.out.println("✓ ADMIN role created/exists");

                Role analystRole = roleRepository.findByName("ANALYST")
                        .orElseGet(() -> roleRepository.save(new Role("ANALYST", "Analyst can view records and access insights")));
                System.out.println("✓ ANALYST role created/exists");

                Role viewerRole = roleRepository.findByName("VIEWER")
                        .orElseGet(() -> roleRepository.save(new Role("VIEWER", "Viewer can only view dashboard data")));
                System.out.println("✓ VIEWER role created/exists");

                // Create users
                System.out.println("Creating users...");

                if (!userRepository.existsByUsername("admin")) {
                    User adminUser = new User("admin", "admin@finance.com", passwordEncoder.encode("admin123"), adminRole);
                    userRepository.save(adminUser);
                    System.out.println("✓ Created admin user");
                } else {
                    System.out.println("✓ admin user already exists");
                }

                User analystUser;
                if (!userRepository.existsByUsername("analyst")) {
                    analystUser = new User("analyst", "analyst@finance.com", passwordEncoder.encode("analyst123"), analystRole);
                    analystUser = userRepository.save(analystUser);
                    System.out.println("✓ Created analyst user");
                } else {
                    analystUser = userRepository.findByUsername("analyst").orElseThrow();
                    System.out.println("✓ analyst user already exists");
                }

                if (!userRepository.existsByUsername("viewer")) {
                    User viewerUser = new User("viewer", "viewer@finance.com", passwordEncoder.encode("viewer123"), viewerRole);
                    userRepository.save(viewerUser);
                    System.out.println("✓ Created viewer user");
                } else {
                    System.out.println("✓ viewer user already exists");
                }

                // Create a default income record for analyst so tests on /api/records/1 work out of the box
                if (financialRecordRepository.count() == 0) {
                    FinancialRecord salaryRecord = new FinancialRecord(
                            new BigDecimal("5000.00"),
                            FinancialRecord.RecordType.INCOME,
                            "Salary",
                            LocalDate.now(),
                            analystUser
                    );
                    salaryRecord.setNotes("Initial seeded salary record");
                    salaryRecord = financialRecordRepository.save(salaryRecord);
                    System.out.println("✓ Created sample financial record with id " + salaryRecord.getId());
                } else {
                    System.out.println("✓ financial records already exist, skipping sample record");
                }

                System.out.println("========== DATA INITIALIZED SUCCESSFULLY ==========\n");
                System.out.println("Default logins:");
                System.out.println("  admin    / admin123");
                System.out.println("  analyst  / analyst123");
                System.out.println("  viewer   / viewer123");
                System.out.println("======================================================\n");

            } catch (Exception e) {
                System.err.println("ERROR during data initialization:");
                e.printStackTrace();
                throw e;
            }
        };
    }
}
