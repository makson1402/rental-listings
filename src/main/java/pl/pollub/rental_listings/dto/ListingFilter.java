package pl.pollub.rental_listings.dto;

/**
 * Optional search criteria taken from query parameters, e.g.
 * /api/listings?city=Lublin&minPrice=1500&maxPrice=3000&parking=true
 * A null value means "do not filter by this field".
 */
public record ListingFilter(
        String city,
        Integer minPrice,
        Integer maxPrice,
        Integer minRooms,
        Integer maxRooms,
        Double minArea,
        Double maxArea,
        Boolean parking,
        Long ownerId
) {

    /** Keeps only the city filter. Visitors who are not logged in may filter by city only. */
    public ListingFilter onlyCity() {
        return new ListingFilter(city, null, null, null, null, null, null, null, null);
    }
}