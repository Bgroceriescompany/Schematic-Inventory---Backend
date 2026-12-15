package com.bgroceries.mapping.config;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import com.bgroceries.mapping.repository.ZoneRepository;
import com.bgroceries.mapping.service.MappingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@org.springframework.context.annotation.Profile("!railway & !ubuntu")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MappingService mappingService;
    private final ZoneRepository zoneRepository;
    private final com.bgroceries.mapping.repository.LocationCodeRepository locationCodeRepository;

    private final com.bgroceries.mapping.repository.CategoryRepository categoryRepository;
    private final com.bgroceries.mapping.repository.BrandRepository brandRepository;
    private final com.bgroceries.mapping.repository.UnitOfMeasureRepository unitOfMeasureRepository;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           MappingService mappingService,
                           ZoneRepository zoneRepository,
                           com.bgroceries.mapping.repository.LocationCodeRepository locationCodeRepository,
                           com.bgroceries.mapping.repository.CategoryRepository categoryRepository,
                           com.bgroceries.mapping.repository.BrandRepository brandRepository,
                           com.bgroceries.mapping.repository.UnitOfMeasureRepository unitOfMeasureRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mappingService = mappingService;
        this.zoneRepository = zoneRepository;
        this.locationCodeRepository = locationCodeRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
    }

    @Override
    public void run(String... args) {
        // Seed default users if they don't exist
        seedUser("admin", "admin123", "Store Manager", "STORE_MANAGER");
        seedUser("staff", "staff123", "Shelf Staff", "SHELF_STAFF");
        seedUser("stock", "stock123", "Stock Controller", "STOCK_CONTROLLER");

        // Seed initial Master Data if empty
        if (categoryRepository.count() == 0) {
            seedCategory("CT-0001", "Daily & Dairy", "ផលិតផលប្រចាំថ្ងៃ");
            seedCategory("CT-0002", "Beverage & Drinks", "ភេសជ្ជៈ");
            seedCategory("CT-0003", "Snacks & Confectionery", "នំចំណី");
            seedCategory("CT-0004", "Grocery & Dry Food", "គ្រឿងទេស");
            seedCategory("CT-0005", "Fresh Produce", "បន្លែផ្លែឈើស្រស់");
            seedCategory("CT-0006", "Household & Cleaning", "សម្ភារៈប្រើប្រាស់");
        }

        if (brandRepository.count() == 0) {
            seedBrand("BR-0001", "Cambodia Beverage", "កម្ពុជា ប៊ែវើរីច");
            seedBrand("BR-0002", "Nestle", "ណេសស្លេ");
            seedBrand("BR-0003", "Coca-Cola", "កូកាកូឡា");
            seedBrand("BR-0004", "Unilever", "យូនីលីវើ");
        }

        if (unitOfMeasureRepository.count() == 0) {
            seedUom("PCS", "Pieces", "គ្រាប់/ដុំ");
            seedUom("CAN", "Cans", "កំប៉ុង");
            seedUom("BTL", "Bottles", "ដប");
            seedUom("BOX", "Boxes", "ប្រអប់");
            seedUom("PCK", "Packs", "កញ្ចប់");
            seedUom("KG", "Kilograms", "គីឡូក្រាម");
        }
    }

    private void seedCategory(String code, String desc, String kh) {
        categoryRepository.save(new com.bgroceries.mapping.entity.Category("cat-" + code.toLowerCase(), code, desc, kh, true));
    }

    private void seedBrand(String code, String desc, String kh) {
        brandRepository.save(new com.bgroceries.mapping.entity.Brand("brd-" + code.toLowerCase(), code, desc, kh, true));
    }

    private void seedUom(String code, String desc, String kh) {
        unitOfMeasureRepository.save(new com.bgroceries.mapping.entity.UnitOfMeasure("uom-" + code.toLowerCase(), code, desc, kh, true));
    }

    private void seedUser(String username, String password, String fullName, String role) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User(username, passwordEncoder.encode(password), fullName, role, true);
            userRepository.save(user);
            System.out.println("Seeded initial user: " + username + " (" + role + ")");
        }
    }
}
