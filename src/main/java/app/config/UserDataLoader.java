package app.config;

import app.entities.AppUser;
import app.entities.AppUser.Role;
import app.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class UserDataLoader {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        // Default ADMIN
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("✅ Created default ADMIN user: admin / admin123");
        } else {
            System.out.println("ℹ️ ADMIN user already exists");
        }

        // Default USER
        if (userRepository.findByUsername("user").isEmpty()) {
            AppUser user = AppUser.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build();
            userRepository.save(user);
            System.out.println("✅ Created default USER: user / user123");
        } else {
            System.out.println("ℹ️ USER 'user' already exists");
        }
    }
}
