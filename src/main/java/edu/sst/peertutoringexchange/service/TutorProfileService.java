package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service managing {@link TutorProfile} lifecycle, validation, pagination, and DTO mapping.
 */
@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String name = ServiceUtils.requireText(request.getName(), "name", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT);
        String email = ServiceUtils.requireEmail(request.getEmail());
        String bio = ServiceUtils.requireText(request.getBio(), "bio", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG);
        var tags = ServiceUtils.normalizeTags(request.getSubjectTags(), "subjectTags");

        ensureEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile(name, email, bio, tags);
        return toResponse(saveTranslatingDuplicateEmail(profile, email));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return toPageResponse(tutorProfileRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        ServiceUtils.requirePositiveId(id, "id");
        return toResponse(getExistingProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        ServiceUtils.requirePositiveId(id, "id");
        TutorProfile existing = getExistingProfile(id);

        String name = ServiceUtils.requireText(request.getName(), "name", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT);
        String email = ServiceUtils.requireEmail(request.getEmail());
        String bio = ServiceUtils.requireText(request.getBio(), "bio", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG);
        var tags = ServiceUtils.normalizeTags(request.getSubjectTags(), "subjectTags");

        ensureEmailAvailable(email, existing.getId());

        existing.setName(name);
        existing.setEmail(email);
        existing.setBio(bio);
        existing.setSubjectTags(tags);

        return toResponse(saveTranslatingDuplicateEmail(existing, email));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        ServiceUtils.requirePositiveId(id, "id");
        TutorProfile existing = getExistingProfile(id);

        Map<String, String> nullErrors = new LinkedHashMap<>();
        if (request.isNameProvided() && request.getName() == null) {
            nullErrors.put("name", "Name must not be null");
        }
        if (request.isEmailProvided() && request.getEmail() == null) {
            nullErrors.put("email", "Email must not be null");
        }
        if (request.isBioProvided() && request.getBio() == null) {
            nullErrors.put("bio", "Bio must not be null");
        }
        if (request.isSubjectTagsProvided() && request.getSubjectTags() == null) {
            nullErrors.put("subjectTags", "Subject tags must not be null");
        }
        ServiceUtils.throwIfExplicitNulls(nullErrors);

        String nextName = request.isNameProvided()
                ? ServiceUtils.requireText(request.getName(), "name", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT)
                : existing.getName();
        String nextEmail = request.isEmailProvided()
                ? ServiceUtils.requireEmail(request.getEmail())
                : existing.getEmail();
        String nextBio = request.isBioProvided()
                ? ServiceUtils.requireText(request.getBio(), "bio", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG)
                : existing.getBio();
        var nextTags = request.isSubjectTagsProvided()
                ? ServiceUtils.normalizeTags(request.getSubjectTags(), "subjectTags")
                : null;

        if (request.isEmailProvided()) {
            ensureEmailAvailable(nextEmail, existing.getId());
        }

        existing.setName(nextName);
        existing.setEmail(nextEmail);
        existing.setBio(nextBio);
        if (nextTags != null) {
            existing.setSubjectTags(nextTags);
        }

        return toResponse(saveTranslatingDuplicateEmail(existing, nextEmail));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceUtils.requireValidSearchTag(tag);
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return toPageResponse(tutorProfileRepository.findDistinctByTag(normalizedTag, pageable));
    }

    private TutorProfile getExistingProfile(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new TutorProfileNotFoundException("TutorProfile not found with id: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (currentProfileId == null || !found.getId().equals(currentProfileId)) {
                throw new DuplicateTutorProfileEmailException("Contact email already exists: " + email);
            }
        });
    }

    private TutorProfile saveTranslatingDuplicateEmail(TutorProfile profile, String email) {
        try {
            return tutorProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTutorProfileEmailException("Contact email already exists: " + email);
        }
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

    private TutorProfilePageResponse toPageResponse(Page<TutorProfile> resultPage) {
        List<TutorProfileResponse> content = resultPage.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new TutorProfilePageResponse(
                content,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages(),
                ServiceUtils.isFirstPage(resultPage),
                ServiceUtils.isLastPage(resultPage)
        );
    }
}
