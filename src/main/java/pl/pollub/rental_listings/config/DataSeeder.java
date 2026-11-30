package pl.pollub.rental_listings.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.pollub.rental_listings.dto.ListingsFile;
import pl.pollub.rental_listings.model.Role;
import pl.pollub.rental_listings.model.User;
import pl.pollub.rental_listings.repository.UserRepository;
import pl.pollub.rental_listings.service.ListingTransferService;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;

/**
 * Fills an empty database with demo accounts and listings when the application starts.
 * Demo accounts (password: password123):
 * - landlord@example.com (LANDLORD, owns all demo listings)
 * - user@example.com     (USER)
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String SEED_FILE = "seed/listings.json";
    private static final String DEMO_PASSWORD = "password123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ListingTransferService listingTransferService;
    private final JsonMapper jsonMapper;

    @Override
    public void run(String... args) throws IOException {
        if (userRepository.count() > 0) {
            log.info("Database already contains data, skipping demo data");
            return;
        }

        User landlord = userRepository.save(
                createUser("landlord@example.com", "Jan", "Kowalski", "+48 600 100 200", Role.LANDLORD));
        userRepository.save(
                createUser("user@example.com", "Anna", "Nowak", "+48 600 300 400", Role.USER));

        try (InputStream seedFile = new ClassPathResource(SEED_FILE).getInputStream()) {
            ListingsFile seedData = jsonMapper.readValue(seedFile, ListingsFile.class);
            listingTransferService.saveListings(seedData.listings(), landlord);
            log.info("Added {} demo listings", seedData.listings().size());
        }
    }

    private User createUser(String email, String firstName, String lastName, String phone, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setRole(role);
        return user;
    }
}