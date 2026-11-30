package pl.pollub.rental_listings.dto;

/**
 * Listing data sent to the client.
 *
 * @param contact     landlord's contact details, or null when the viewer may not see them
 * @param totalPhotos number of all photos, even if the viewer can see only some of them
 */
public record ListingResponse(
        Long id,
        String city,
        String address,
        int rooms,
        double area,
        int price,
        boolean parking,
        String description,
        Long ownerId,
        ContactDetails contact,
        long totalPhotos
) {
}