package pl.pollub.rental_listings.dto;

/** Returned after a successful import. */
public record ImportResult(int importedCount) {
}