package com.moviebooking.auth.config;

import com.moviebooking.auth.entity.Role;
import com.moviebooking.auth.entity.User;
import com.moviebooking.auth.repository.RoleRepository;
import com.moviebooking.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (roles.count() > 0) return;
        Role userRole = roles.save(new Role("ROLE_USER"));
        Role adminRole = roles.save(new Role("ROLE_ADMIN"));
        users.save(create("Admin", "admin@movies.com", "9000000001", "Admin@123", adminRole));
        users.save(create("Test User", "user@movies.com", "9000000002", "User@123", userRole));
        log.info("Seeded roles and users: admin@movies.com / Admin@123 , user@movies.com / User@123");
    }

    private User create(String name, String email, String phone, String pwd, Role role) {
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPhone(phone); u.setPassword(encoder.encode(pwd)); u.setRole(role);
        return u;
    }
}
