package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class TutorProfileReplaceRequest {

    @NotBlank(message = "Tutor name is required")
    @Size(max = 255, message = "Tutor name must be at most 255 characters")
    private String name;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must be at most 255 characters")
    private String email;

    @NotBlank(message = "Bio is required")
    @Size(max = 1000, message = "Bio must be at most 1000 characters")
    private String bio;

    @NotNull(message = "Subject tags list is required")
    private List<@NotBlank(message = "Tag must not be blank") String> subjectTags;

    public TutorProfileReplaceRequest() {
    }

    public TutorProfileReplaceRequest(String name, String email, String bio, List<String> subjectTags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.subjectTags = subjectTags;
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
