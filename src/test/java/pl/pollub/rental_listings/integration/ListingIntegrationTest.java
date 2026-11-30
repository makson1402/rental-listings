package pl.pollub.rental_listings.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.pollub.rental_listings.model.Role;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests: the whole application runs with an in-memory database
 * and receives real HTTP requests through MockMvc.
 * Each test is rolled back afterwards, so tests do not affect each other.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ListingIntegrationTest {

    private static final String LISTING_JSON = """
            {
              "city": "Lublin",
              "address": "ul. Testowa 1",
              "rooms": 2,
              "area": 50,
              "price": 2500,
              "parking": true,
              "description": "Test listing"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void userCannotCreateListing() throws Exception {
        String userToken = registerAndGetToken("user@example.com", Role.USER);

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LISTING_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void contactDetailsAreHiddenFromGuestsAndVisibleToUsers() throws Exception {
        String landlordToken = registerAndGetToken("owner@example.com", Role.LANDLORD);
        String userToken = registerAndGetToken("user@example.com", Role.USER);
        long listingId = createListing(landlordToken);

        mockMvc.perform(get("/api/listings/{id}", listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contact").doesNotExist());

        mockMvc.perform(get("/api/listings/{id}", listingId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contact.email").value("owner@example.com"));
    }

    /** Registers a new account and returns its JWT token. */
    private String registerAndGetToken(String email, Role role) throws Exception {
        String requestBody = """
                {
                  "email": "%s",
                  "password": "password123",
                  "firstName": "Test",
                  "lastName": "User",
                  "phone": "+48 600 000 000",
                  "role": "%s"
                }
                """.formatted(email, role);

        String responseBody = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(responseBody, "$.token");
    }

    /** Creates a test listing as the given landlord and returns its id. */
    private long createListing(String landlordToken) throws Exception {
        String responseBody = mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + landlordToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LISTING_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Number listingId = JsonPath.read(responseBody, "$.id");
        return listingId.longValue();
    }
}