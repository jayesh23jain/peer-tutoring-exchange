package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing tutoring offers under {@code /api/listings}.
 * Path variables and query parameters are validated by Spring MVC built-in method validation.
 */
@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService tutoringOfferService;

    public TutoringOfferController(TutoringOfferService tutoringOfferService) {
        this.tutoringOfferService = tutoringOfferService;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutoringOfferService.create(request));
    }

    @GetMapping
    public ResponseEntity<TutoringOfferPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be between 1 and 100")
            @Max(value = 100, message = "Page size must be between 1 and 100") int size
    ) {
        return ResponseEntity.ok(tutoringOfferService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> findById(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(tutoringOfferService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> replace(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request
    ) {
        return ResponseEntity.ok(tutoringOfferService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> patch(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request
    ) {
        return ResponseEntity.ok(tutoringOfferService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<TutoringOfferPageResponse> searchByTag(
            @RequestParam @NotBlank(message = "Tag must not be blank")
            @Size(max = 40, message = "Tag must be between 1 and 40 characters") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be between 1 and 100")
            @Max(value = 100, message = "Page size must be between 1 and 100") int size
    ) {
        return ResponseEntity.ok(tutoringOfferService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<TutoringOfferPageResponse> findByOwnerId(
            @PathVariable @Positive(message = "Owner ID must be a positive integer") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be between 1 and 100")
            @Max(value = 100, message = "Page size must be between 1 and 100") int size
    ) {
        return ResponseEntity.ok(tutoringOfferService.findByOwnerId(ownerId, page, size));
    }
}
