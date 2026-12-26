package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partially updating an existing tutoring offer via PATCH.
 * Omitted fields remain unchanged; explicit {@code null} values are rejected by the service.
 * Passing {@code []} for {@code topicTags} clears all tags.
 */
public class TutoringOfferPatchRequest {

    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;
    private boolean titleProvided;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "Topic tags must contain at most 10 tags")
    private List<@NotBlank(message = "Topic tags must not be blank") @Size(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters") String> topicTags;
    private boolean topicTagsProvided;

    @Positive(message = "Tutor ID must be a positive integer")
    private Long tutorId;
    private boolean tutorIdProvided;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = DtoTrimUtils.trim(title);
        this.titleProvided = true;
    }

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = DtoTrimUtils.trim(description);
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(List<String> topicTags) {
        this.topicTags = DtoTrimUtils.trimList(topicTags);
        this.topicTagsProvided = true;
    }

    public boolean isTopicTagsProvided() {
        return topicTagsProvided;
    }

    public Long getTutorId() {
        return tutorId;
    }

    public void setTutorId(Long tutorId) {
        this.tutorId = tutorId;
        this.tutorIdProvided = true;
    }

    public boolean isTutorIdProvided() {
        return tutorIdProvided;
    }
}
