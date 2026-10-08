package com.bgroceries.mapping.config;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import com.bgroceries.mapping.repository.ZoneRepository;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MappingService mappingService;
    private final ZoneRepository zoneRepository;
    private final com.bgroceries.mapping.repository.LocationCodeRepository locationCodeRepository;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           MappingService mappingService,
                           ZoneRepository zoneRepository,
                           com.bgroceries.mapping.repository.LocationCodeRepository locationCodeRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mappingService = mappingService;
        this.zoneRepository = zoneRepository;
        this.locationCodeRepository = locationCodeRepository;
    }

    @Override
    public void run(String... args) {
        // Seed default users if they don't exist
        seedUser("admin", "admin123", "Store Manager", "STORE_MANAGER");
        seedUser("staff", "staff123", "Shelf Staff", "SHELF_STAFF");
        seedUser("stock", "stock123", "Stock Controller", "STOCK_CONTROLLER");

        // Seed initial store layout if DB has no zones or no location codes
        if (zoneRepository.count() == 0 || locationCodeRepository.count() == 0) {
            System.out.println("Initializing B'Groceries Planogram with Location Codes (852 slots)...");
            mappingService.seedDefaultData();
            System.out.println("B'Groceries Planogram, Location Codes, and stockroom mapping initialized successfully.");
        }
    }

    private void seedUser(String username, String password, String fullName, String role) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User(username, passwordEncoder.encode(password), fullName, role, true);
            userRepository.save(user);
            System.out.println("Seeded initial user: " + username + " (" + role + ")");
        }
    }
}
