package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class TutoringOfferReplaceRequest {

    @NotBlank(message = "Offer title is required")
    @Size(max = 255, message = "Offer title must be at most 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @NotNull(message = "Topic tags list is required")
    private List<@NotBlank(message = "Tag must not be blank") String> topicTags;

    @NotNull(message = "Tutor ID is required")
    private Long tutorId;

    public TutoringOfferReplaceRequest() {
    }

    public TutoringOfferReplaceRequest(String title, String description, List<String> topicTags, Long tutorId) {
        this.title = title;
        this.description = description;
        this.topicTags = topicTags;
        this.tutorId = tutorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(List<String> topicTags) {
        this.topicTags = topicTags;
    }

    public Long getTutorId() {
        return tutorId;
    }

    public void setTutorId(Long tutorId) {
        this.tutorId = tutorId;
    }
}
