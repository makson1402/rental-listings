package pl.pollub.rental_listings.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * One listing in an exported or imported JSON file, together with its photo links.
 */
public record ListingData(
        @NotBlank String city,
        @NotBlank String address,
        @Min(1) int rooms,
        @Positive double area,
        @Positive int price,
        boolean parking,
        @Size(max = 2000) String description,
        List<@NotBlank @URL String> photoUrls
) {
}