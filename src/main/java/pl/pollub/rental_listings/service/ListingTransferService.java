package pl.pollub.rental_listings.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pollub.rental_listings.dto.ListingData;
import pl.pollub.rental_listings.dto.ListingsFile;
import pl.pollub.rental_listings.model.Listing;
import pl.pollub.rental_listings.model.Photo;
import pl.pollub.rental_listings.model.User;
import pl.pollub.rental_listings.repository.ListingRepository;
import pl.pollub.rental_listings.repository.PhotoRepository;
import pl.pollub.rental_listings.security.CurrentUserService;

import java.time.Instant;
import java.util.List;

/**
 * Converts listings to and from the JSON file format (ListingsFile).
 */
@Service
@RequiredArgsConstructor
public class ListingTransferService {

    private final ListingRepository listingRepository;
    private final PhotoRepository photoRepository;
    private final CurrentUserService currentUserService;

    /** Returns all listings of the logged-in landlord, ready to be saved as a JSON file. */
    public ListingsFile exportOwnListings() {
        User owner = currentUserService.getCurrentUser();
        List<ListingData> listings = listingRepository.findByOwnerIdOrderByIdAsc(owner.getId())
                .stream()
                .map(this::toListingData)
                .toList();
        return new ListingsFile(Instant.now(), listings);
    }

    /**
     * Adds all listings from the file to the logged-in landlord's account.
     * Runs in one transaction: if anything fails, nothing is saved.
     *
     * @return number of imported listings
     */
    @Transactional
    public int importListings(ListingsFile listingsFile) {
        User owner = currentUserService.getCurrentUser();
        saveListings(listingsFile.listings(), owner);
        return listingsFile.listings().size();
    }

    /** Saves the listings and their photos for the given owner. Also used to seed demo data. */
    @Transactional
    public void saveListings(List<ListingData> listings, User owner) {
        for (ListingData data : listings) {
            Listing savedListing = listingRepository.save(toListing(data, owner));
            savePhotos(data.photoUrls(), savedListing);
        }
    }

    private void savePhotos(List<String> photoUrls, Listing listing) {
        if (photoUrls == null) {
            return;
        }
        for (String url : photoUrls) {
            Photo photo = new Photo();
            photo.setUrl(url);
            photo.setListing(listing);
            photoRepository.save(photo);
        }
    }

    private ListingData toListingData(Listing listing) {
        List<String> photoUrls = photoRepository.findByListingIdOrderByIdAsc(listing.getId())
                .stream()
                .map(Photo::getUrl)
                .toList();

        return new ListingData(
                listing.getCity(),
                listing.getAddress(),
                listing.getRooms(),
                listing.getArea(),
                listing.getPrice(),
                listing.isParking(),
                listing.getDescription(),
                photoUrls);
    }

    private Listing toListing(ListingData data, User owner) {
        Listing listing = new Listing();
        listing.setCity(data.city());
        listing.setAddress(data.address());
        listing.setRooms(data.rooms());
        listing.setArea(data.area());
        listing.setPrice(data.price());
        listing.setParking(data.parking());
        listing.setDescription(data.description());
        listing.setOwner(owner);
        return listing;
    }
}