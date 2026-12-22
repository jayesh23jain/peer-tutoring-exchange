package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a tutoring offer owned by an existing {@link TutorProfile}.
 */
@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tutoring_offer_tags", joinColumns = @JoinColumn(name = "tutoring_offer_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> topicTags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tutor_id", nullable = false)
    private TutorProfile owner;

    public TutoringOffer() {
    }

    public TutoringOffer(String title, String description, Set<String> topicTags, TutorProfile owner) {
        this.title = title;
        this.description = description;
        this.topicTags = topicTags != null ? new LinkedHashSet<>(topicTags) : new LinkedHashSet<>();
        this.owner = owner;
    }

    public Long getId() {
        return id;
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

    public Set<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(Set<String> topicTags) {
        this.topicTags.clear();
        if (topicTags != null) {
            this.topicTags.addAll(topicTags);
        }
    }

    public TutorProfile getOwner() {
        return owner;
    }

    public void setOwner(TutorProfile owner) {
        this.owner = owner;
    }
}
