package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service managing {@link TutoringOffer} lifecycle, owner validation, pagination, and DTO mapping.
 */
@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(
            TutoringOfferRepository tutoringOfferRepository,
            TutorProfileRepository tutorProfileRepository
    ) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        String title = ServiceUtils.requireText(request.getTitle(), "title", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT);
        String description = ServiceUtils.requireText(request.getDescription(), "description", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG);
        var tags = ServiceUtils.normalizeTags(request.getTopicTags(), "topicTags");
        ServiceUtils.requirePositiveId(request.getTutorId(), "tutorId");
        TutorProfile owner = getExistingOwner(request.getTutorId());

        TutoringOffer offer = new TutoringOffer(title, description, tags, owner);
        return toResponse(tutoringOfferRepository.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return toPageResponse(tutoringOfferRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        ServiceUtils.requirePositiveId(id, "id");
        return toResponse(getExistingOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        ServiceUtils.requirePositiveId(id, "id");
        TutoringOffer existing = getExistingOffer(id);

        String title = ServiceUtils.requireText(request.getTitle(), "title", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT);
        String description = ServiceUtils.requireText(request.getDescription(), "description", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG);
        var tags = ServiceUtils.normalizeTags(request.getTopicTags(), "topicTags");
        ServiceUtils.requirePositiveId(request.getTutorId(), "tutorId");
        TutorProfile owner = getExistingOwner(request.getTutorId());

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setTopicTags(tags);
        existing.setOwner(owner);

        return toResponse(tutoringOfferRepository.saveAndFlush(existing));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        ServiceUtils.requirePositiveId(id, "id");
        TutoringOffer existing = getExistingOffer(id);

        Map<String, String> nullErrors = new LinkedHashMap<>();
        if (request.isTitleProvided() && request.getTitle() == null) {
            nullErrors.put("title", "Title must not be null");
        }
        if (request.isDescriptionProvided() && request.getDescription() == null) {
            nullErrors.put("description", "Description must not be null");
        }
        if (request.isTopicTagsProvided() && request.getTopicTags() == null) {
            nullErrors.put("topicTags", "Topic tags must not be null");
        }
        if (request.isTutorIdProvided() && request.getTutorId() == null) {
            nullErrors.put("tutorId", "Tutor ID must not be null");
        }
        ServiceUtils.throwIfExplicitNulls(nullErrors);

        String nextTitle = request.isTitleProvided()
                ? ServiceUtils.requireText(request.getTitle(), "title", ServiceUtils.MIN_TEXT_SHORT, ServiceUtils.MAX_TEXT_SHORT)
                : existing.getTitle();
        String nextDescription = request.isDescriptionProvided()
                ? ServiceUtils.requireText(request.getDescription(), "description", ServiceUtils.MIN_TEXT_LONG, ServiceUtils.MAX_TEXT_LONG)
                : existing.getDescription();
        var nextTags = request.isTopicTagsProvided()
                ? ServiceUtils.normalizeTags(request.getTopicTags(), "topicTags")
                : null;
        TutorProfile nextOwner = existing.getOwner();
        if (request.isTutorIdProvided()) {
            ServiceUtils.requirePositiveId(request.getTutorId(), "tutorId");
            nextOwner = getExistingOwner(request.getTutorId());
        }

        existing.setTitle(nextTitle);
        existing.setDescription(nextDescription);
        if (nextTags != null) {
            existing.setTopicTags(nextTags);
        }
        existing.setOwner(nextOwner);

        return toResponse(tutoringOfferRepository.saveAndFlush(existing));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceUtils.requireValidSearchTag(tag);
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        return toPageResponse(tutoringOfferRepository.findDistinctByTag(normalizedTag, pageable));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        ServiceUtils.requirePositiveId(ownerId, "ownerId");
        Pageable pageable = ServiceUtils.buildPageable(page, size);
        if (!tutorProfileRepository.existsById(ownerId)) {
            throw new TutorProfileNotFoundException("TutorProfile owner not found with id: " + ownerId);
        }
        return toPageResponse(tutoringOfferRepository.findByOwner_Id(ownerId, pageable));
    }

    private TutoringOffer getExistingOffer(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new TutoringOfferNotFoundException("TutoringOffer not found with id: " + id));
    }

    private TutorProfile getExistingOwner(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new TutorProfileNotFoundException("TutorProfile owner not found with id: " + ownerId));
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                List.copyOf(offer.getTopicTags()),
                offer.getOwner().getId()
        );
    }

    private TutoringOfferPageResponse toPageResponse(Page<TutoringOffer> resultPage) {
        List<TutoringOfferResponse> content = resultPage.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new TutoringOfferPageResponse(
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
