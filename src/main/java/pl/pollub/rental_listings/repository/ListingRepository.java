package pl.pollub.rental_listings.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.pollub.rental_listings.model.Listing;

import java.util.List;

/**
 * Database access for listings. Basic CRUD methods are provided by JpaRepository.
 */
public interface ListingRepository extends JpaRepository<Listing, Long> {

    /** Finds listings in the given city, ignoring letter case. */
    List<Listing> findByCityIgnoreCase(String city);

    /** Finds all listings published by the given landlord. */
    List<Listing> findByOwnerId(Long ownerId);

    /**
     * Finds listings matching all given criteria. A null parameter is ignored.
     * Newest listings come first.
     */
    @Query("""
            SELECT l FROM Listing l
            WHERE (:city IS NULL OR LOWER(l.city) = LOWER(:city))
              AND (:minPrice IS NULL OR l.price >= :minPrice)
              AND (:maxPrice IS NULL OR l.price <= :maxPrice)
              AND (:minRooms IS NULL OR l.rooms >= :minRooms)
              AND (:maxRooms IS NULL OR l.rooms <= :maxRooms)
              AND (:minArea IS NULL OR l.area >= :minArea)
              AND (:maxArea IS NULL OR l.area <= :maxArea)
              AND (:parking IS NULL OR l.parking = :parking)
              AND (:ownerId IS NULL OR l.owner.id = :ownerId)
            ORDER BY l.id DESC
            """)
    List<Listing> search(@Param("city") String city,
                         @Param("minPrice") Integer minPrice,
                         @Param("maxPrice") Integer maxPrice,
                         @Param("minRooms") Integer minRooms,
                         @Param("maxRooms") Integer maxRooms,
                         @Param("minArea") Double minArea,
                         @Param("maxArea") Double maxArea,
                         @Param("parking") Boolean parking,
                         @Param("ownerId") Long ownerId);

    /** Finds all listings of the given landlord, oldest first. */
    List<Listing> findByOwnerIdOrderByIdAsc(Long ownerId);
}