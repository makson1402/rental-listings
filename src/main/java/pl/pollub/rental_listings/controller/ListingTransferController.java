package pl.pollub.rental_listings.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.pollub.rental_listings.dto.ImportResult;
import pl.pollub.rental_listings.dto.ListingsFile;
import pl.pollub.rental_listings.service.ListingTransferService;

/**
 * JSON export and import of the logged-in landlord's listings.
 */
@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingTransferController {

    private final ListingTransferService listingTransferService;

    /** Returns the landlord's listings as a downloadable JSON file. */
    @GetMapping("/export")
    public ResponseEntity<ListingsFile> exportListings() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"listings.json\"")
                .body(listingTransferService.exportOwnListings());
    }

    /** Adds listings from a JSON file in the same format as the export. */
    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public ImportResult importListings(@Valid @RequestBody ListingsFile listingsFile) {
        return new ImportResult(listingTransferService.importListings(listingsFile));
    }
}