package pl.pollub.rental_listings.dto;

/** Landlord's contact details, visible only to users who are allowed to see them. */
public record ContactDetails(String firstName, String lastName, String phone, String email) {
}