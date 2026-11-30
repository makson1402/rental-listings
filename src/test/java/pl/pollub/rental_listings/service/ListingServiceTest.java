package pl.pollub.rental_listings.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.pollub.rental_listings.dto.ListingResponse;
import pl.pollub.rental_listings.model.Listing;
import pl.pollub.rental_listings.model.Photo;
import pl.pollub.rental_listings.model.Role;
import pl.pollub.rental_listings.model.User;
import pl.pollub.rental_listings.repository.ListingRepository;
import pl.pollub.rental_listings.repository.PhotoRepository;
import pl.pollub.rental_listings.security.CurrentUserService;

import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for what visitors who are not logged in are allowed to see.
 * Repositories and the current user are replaced with Mockito mocks, so no database is used.
 */
@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    private static final long LISTING_ID = 10L;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ListingService listingService;

    private Listing listing;

    @BeforeEach
    void setUp() {
        User owner = new User(1L, "owner@example.com", "hash", "Jan", "Kowalski", "+48 600 100 200", Role.LANDLORD);
        listing = new Listing(LISTING_ID, "Lublin", "ul. Testowa 1", 2, 50.0, 2500, true, "Test listing", owner);

        when(listingRepository.findById(LISTING_ID)).thenReturn(Optional.of(listing));
        when(currentUserService.findCurrentUser()).thenReturn(Optional.empty()); // visitor is not logged in
    }

    @Test
    void guestSeesOnlyFirstThreePhotos() {
        List<Photo> photos = LongStream.rangeClosed(1, 5)
                .mapToObj(id -> new Photo(id, "https://example.com/photo" + id + ".jpg", listing))
                .toList();
        when(photoRepository.findByListingIdOrderByIdAsc(LISTING_ID)).thenReturn(photos);

        List<Photo> visiblePhotos = listingService.getVisiblePhotos(LISTING_ID);

        assertThat(visiblePhotos).hasSize(ListingService.GUEST_PHOTO_LIMIT);
    }

    @Test
    void guestDoesNotSeeLandlordContactDetails() {
        ListingResponse response = listingService.getById(LISTING_ID);

        assertThat(response.contact()).isNull();
    }
}