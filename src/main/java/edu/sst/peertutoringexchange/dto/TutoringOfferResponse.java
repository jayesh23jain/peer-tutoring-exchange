package edu.sst.peertutoringexchange.dto;

import java.util.List;

/**
 * Response DTO representing a persisted tutoring offer.
 */
public class TutoringOfferResponse {

    private final Long id;
    private final String title;
    private final String description;
    private final List<String> topicTags;
    private final Long tutorId;

    public TutoringOfferResponse(Long id, String title, String description, List<String> topicTags, Long tutorId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.topicTags = List.copyOf(topicTags);
        this.tutorId = tutorId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTopicTags() {
        return topicTags;
    }

    public Long getTutorId() {
        return tutorId;
    }
}
