package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for fully replacing an existing tutor profile via PUT.
 */
public class TutorProfileReplaceRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;

    @NotBlank(message = "Bio is required")
    @Size(min = 5, max = 1000, message = "Bio must be between 5 and 1000 characters")
    private String bio;

    @NotNull(message = "Subject tags are required")
    @Size(max = 10, message = "Subject tags must contain at most 10 tags")
    private List<@NotBlank(message = "Subject tags must not be blank") @Size(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters") String> subjectTags;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = DtoTrimUtils.trim(name);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = DtoTrimUtils.trim(email);
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = DtoTrimUtils.trim(bio);
    }

    public List<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTags = DtoTrimUtils.trimList(subjectTags);
    }
}
