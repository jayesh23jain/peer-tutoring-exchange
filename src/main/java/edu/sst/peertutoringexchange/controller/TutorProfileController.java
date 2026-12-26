package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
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
 * REST controller for managing tutor profiles under {@code /api/profiles}.
 * Path variables and query parameters are validated by Spring MVC built-in method validation.
 */
@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService tutorProfileService;

    public TutorProfileController(TutorProfileService tutorProfileService) {
        this.tutorProfileService = tutorProfileService;
    }

    @PostMapping
    public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutorProfileService.create(request));
    }

    @GetMapping
    public ResponseEntity<TutorProfilePageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be between 1 and 100")
            @Max(value = 100, message = "Page size must be between 1 and 100") int size
    ) {
        return ResponseEntity.ok(tutorProfileService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> findById(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(tutorProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> replace(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request
    ) {
        return ResponseEntity.ok(tutorProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> patch(
            @PathVariable @Positive(message = "ID must be a positive integer") Long id,
            @Valid @RequestBody TutorProfilePatchRequest request
    ) {
        return ResponseEntity.ok(tutorProfileService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<TutorProfilePageResponse> searchByTag(
            @RequestParam @NotBlank(message = "Tag must not be blank")
            @Size(max = 40, message = "Tag must be between 1 and 40 characters") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be between 1 and 100")
            @Max(value = 100, message = "Page size must be between 1 and 100") int size
    ) {
        return ResponseEntity.ok(tutorProfileService.searchByTag(tag, page, size));
    }
}
