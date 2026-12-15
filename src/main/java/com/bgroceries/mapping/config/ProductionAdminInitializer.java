package com.bgroceries.mapping.config;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile({"railway", "ubuntu"})
public class ProductionAdminInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${BOOTSTRAP_ADMIN_USERNAME:admin}") private String username;
    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") private String password;
    public ProductionAdminInitializer(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }
    @Override public void run(String... args) {
        if (users.count() > 0) return;
        if (password.length() < 16) throw new IllegalStateException("Set BOOTSTRAP_ADMIN_PASSWORD to at least 16 characters for the first deployment.");
        User admin = new User(username, encoder.encode(password), "Administrator", "ADMIN", true);
        admin.setMustChangePassword(true);
        users.save(admin);
    }
}
