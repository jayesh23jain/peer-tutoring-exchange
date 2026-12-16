package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial update DTO for TutorProfile.
 * Omitted fields and explicit null values leave the existing value unchanged.
 */
public class TutorProfilePatchRequest {

    @Size(max = 255, message = "Tutor name must be at most 255 characters")
    private String name;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must be at most 255 characters")
    private String email;

    @Size(max = 1000, message = "Bio must be at most 1000 characters")
    private String bio;

    private List<@NotBlank(message = "Tag must not be blank") String> subjectTags;

    public TutorProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTags = subjectTags;
    }
}
