package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String normalizedEmail = request.getEmail().trim();
        if (tutorProfileRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists: " + normalizedEmail);
        }

        TutorProfile profile = new TutorProfile(
                request.getName().trim(),
                normalizedEmail,
                request.getBio().trim(),
                cleanTags(request.getSubjectTags())
        );

        TutorProfile saved = tutorProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        TutorProfile profile = tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));
        return toResponse(profile);
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile existing = tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));

        String normalizedEmail = request.getEmail().trim();
        tutorProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists: " + normalizedEmail);
                });

        existing.setName(request.getName().trim());
        existing.setEmail(normalizedEmail);
        existing.setBio(request.getBio().trim());
        existing.setSubjectTags(cleanTags(request.getSubjectTags()));

        TutorProfile saved = tutorProfileRepository.save(existing);
        return toResponse(saved);
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile existing = tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tutor name must not be blank");
            }
            existing.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email must not be blank");
            }
            String normalizedEmail = request.getEmail().trim();
            tutorProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists: " + normalizedEmail);
                    });
            existing.setEmail(normalizedEmail);
        }

        if (request.getBio() != null) {
            if (request.getBio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio must not be blank");
            }
            existing.setBio(request.getBio().trim());
        }

        if (request.getSubjectTags() != null) {
            existing.setSubjectTags(cleanTags(request.getSubjectTags()));
        }

        TutorProfile saved = tutorProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }
        return tutorProfileRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Set<String> cleanTags(List<String> tags) {
        Set<String> cleaned = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags must not be null or blank");
            }
            cleaned.add(tag.trim());
        }
        return cleaned;
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new ArrayList<>(profile.getSubjectTags())
        );
    }
}
