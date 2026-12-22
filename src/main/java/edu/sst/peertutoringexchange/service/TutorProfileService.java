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

import java.util.List;

/**
 * Service managing {@link TutorProfile} lifecycle, validation, and DTO mapping.
 */
@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = ServiceUtils.requireNonBlank(request.getEmail(), "Email");
        ensureEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile(
                ServiceUtils.requireNonBlank(request.getName(), "Name"),
                email,
                ServiceUtils.requireNonBlank(request.getBio(), "Bio"),
                ServiceUtils.normalizeTags(request.getSubjectTags())
        );
        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getExistingProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile existing = getExistingProfile(id);
        String email = ServiceUtils.requireNonBlank(request.getEmail(), "Email");
        ensureEmailAvailable(email, existing.getId());

        existing.setName(ServiceUtils.requireNonBlank(request.getName(), "Name"));
        existing.setEmail(email);
        existing.setBio(ServiceUtils.requireNonBlank(request.getBio(), "Bio"));
        existing.setSubjectTags(ServiceUtils.normalizeTags(request.getSubjectTags()));

        return toResponse(tutorProfileRepository.save(existing));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile existing = getExistingProfile(id);

        if (request.getName() != null) {
            existing.setName(ServiceUtils.requireNonBlank(request.getName(), "Name"));
        }
        if (request.getEmail() != null) {
            String email = ServiceUtils.requireNonBlank(request.getEmail(), "Email");
            ensureEmailAvailable(email, existing.getId());
            existing.setEmail(email);
        }
        if (request.getBio() != null) {
            existing.setBio(ServiceUtils.requireNonBlank(request.getBio(), "Bio"));
        }
        if (request.getSubjectTags() != null) {
            existing.setSubjectTags(ServiceUtils.normalizeTags(request.getSubjectTags()));
        }

        return toResponse(tutorProfileRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        String normalizedTag = ServiceUtils.requireNonBlankSearchTag(tag);
        return tutorProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfile getExistingProfile(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "TutorProfile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (currentProfileId == null || !found.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Contact email already exists: " + email
                );
            }
        });
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getSubjectTags())
        );
    }
}
