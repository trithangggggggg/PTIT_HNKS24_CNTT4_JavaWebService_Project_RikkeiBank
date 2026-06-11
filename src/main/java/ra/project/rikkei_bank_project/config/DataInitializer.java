package ra.project.rikkei_bank_project.config;

import ra.project.rikkei_bank_project.model.entity.Role;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.repository.RoleRepository;
import ra.project.rikkei_bank_project.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            Role admin = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ADMIN").description("System administrator").build()));
            Role staff = roleRepository.findByName("STAFF")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("STAFF").description("Bank staff").build()));
            roleRepository.findByName("CUSTOMER")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("CUSTOMER").description("Customer").build()));

            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("Admin@123"))
                        .phoneNumber("0900000001")
                        .email("admin@rikkeibank.local")
                        .isKyc(true)
                        .isActive(true)
                        .role(admin)
                        .build());
            }
            if (!userRepository.existsByUsername("staff")) {
                userRepository.save(User.builder()
                        .username("staff")
                        .password(passwordEncoder.encode("Staff@123"))
                        .phoneNumber("0900000002")
                        .email("staff@rikkeibank.local")
                        .isKyc(true)
                        .isActive(true)
                        .role(staff)
                        .build());
            }
        };
    }
}
