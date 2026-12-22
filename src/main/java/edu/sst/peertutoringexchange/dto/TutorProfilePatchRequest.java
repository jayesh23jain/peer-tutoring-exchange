package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partially updating an existing tutor profile via PATCH.
 * Null or omitted fields are ignored and preserve existing values.
 */
public class TutorProfilePatchRequest {

    @Size(max = 120, message = "Name must be at most 120 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;

    @Size(max = 1000, message = "Bio must be at most 1000 characters")
    private String bio;

    private List<@NotBlank(message = "Subject tags must not be blank") @Size(max = 60, message = "Each tag must be at most 60 characters") String> subjectTags;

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
