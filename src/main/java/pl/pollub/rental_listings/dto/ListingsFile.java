package pl.pollub.rental_listings.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/**
 * Structure of the JSON file used for exporting and importing listings:
 * { "exportedAt": "...", "listings": [ ... ] }
 */
public record ListingsFile(
        Instant exportedAt,
        @NotEmpty @Size(max = 100) List<@Valid ListingData> listings
) {
}