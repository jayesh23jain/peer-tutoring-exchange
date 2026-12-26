package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    @Query(
            value = "SELECT DISTINCT p FROM TutorProfile p JOIN p.subjectTags t WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT p) FROM TutorProfile p JOIN p.subjectTags t WHERE LOWER(t) = LOWER(:tag)"
    )
    Page<TutorProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
