package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partially updating an existing tutor profile via PATCH.
 * Omitted fields remain unchanged; explicit {@code null} values are rejected by the service.
 * Passing {@code []} for {@code subjectTags} clears all tags.
 */
public class TutorProfilePatchRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    private boolean nameProvided;

    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;
    private boolean emailProvided;

    @Size(min = 5, max = 1000, message = "Bio must be between 5 and 1000 characters")
    private String bio;
    private boolean bioProvided;

    @Size(max = 10, message = "Subject tags must contain at most 10 tags")
    private List<@NotBlank(message = "Subject tags must not be blank") @Size(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters") String> subjectTags;
    private boolean subjectTagsProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = DtoTrimUtils.trim(name);
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = DtoTrimUtils.trim(email);
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = DtoTrimUtils.trim(bio);
        this.bioProvided = true;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public List<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTags = DtoTrimUtils.trimList(subjectTags);
        this.subjectTagsProvided = true;
    }

    public boolean isSubjectTagsProvided() {
        return subjectTagsProvided;
    }
}
