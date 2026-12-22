package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service managing {@link TutoringOffer} lifecycle, owner validation, and DTO mapping.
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
        TutorProfile owner = getExistingOwner(request.getTutorId());

        TutoringOffer offer = new TutoringOffer(
                ServiceUtils.requireNonBlank(request.getTitle(), "Title"),
                ServiceUtils.requireNonBlank(request.getDescription(), "Description"),
                ServiceUtils.normalizeTags(request.getTopicTags()),
                owner
        );
        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return tutoringOfferRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getExistingOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer existing = getExistingOffer(id);
        TutorProfile owner = getExistingOwner(request.getTutorId());

        existing.setTitle(ServiceUtils.requireNonBlank(request.getTitle(), "Title"));
        existing.setDescription(ServiceUtils.requireNonBlank(request.getDescription(), "Description"));
        existing.setTopicTags(ServiceUtils.normalizeTags(request.getTopicTags()));
        existing.setOwner(owner);

        return toResponse(tutoringOfferRepository.save(existing));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer existing = getExistingOffer(id);

        if (request.getTitle() != null) {
            existing.setTitle(ServiceUtils.requireNonBlank(request.getTitle(), "Title"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(ServiceUtils.requireNonBlank(request.getDescription(), "Description"));
        }
        if (request.getTopicTags() != null) {
            existing.setTopicTags(ServiceUtils.normalizeTags(request.getTopicTags()));
        }
        if (request.getTutorId() != null) {
            existing.setOwner(getExistingOwner(request.getTutorId()));
        }

        return toResponse(tutoringOfferRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        String normalizedTag = ServiceUtils.requireNonBlankSearchTag(tag);
        return tutoringOfferRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!tutorProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "TutorProfile owner not found with id: " + ownerId
            );
        }
        return tutoringOfferRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutoringOffer getExistingOffer(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "TutoringOffer not found with id: " + id
                ));
    }

    private TutorProfile getExistingOwner(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "TutorProfile owner not found with id: " + ownerId
                ));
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
}
