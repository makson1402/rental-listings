package pl.pollub.rental_listings.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.pollub.rental_listings.dto.ListingFilter;
import pl.pollub.rental_listings.dto.ListingResponse;
import pl.pollub.rental_listings.model.Listing;
import pl.pollub.rental_listings.service.ListingService;

import java.util.List;

/**
 * REST API for apartment listings. Visibility rules are applied in ListingService.
 */
@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    // GET /api/listings?city=Lublin&minPrice=1500&maxPrice=3000&minRooms=2&parking=true
    @GetMapping
    public List<ListingResponse> getListings(ListingFilter filter) {
        return listingService.search(filter);
    }

    @GetMapping("/{id}")
    public ListingResponse getListingById(@PathVariable Long id) {
        return listingService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse addListing(@Valid @RequestBody Listing listing) {
        return listingService.create(listing);
    }

    @PutMapping("/{id}")
    public ListingResponse updateListing(@PathVariable Long id, @Valid @RequestBody Listing updatedListing) {
        return listingService.update(id, updatedListing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteListing(@PathVariable Long id) {
        listingService.delete(id);
    }
}