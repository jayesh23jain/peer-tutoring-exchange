package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    @Query("SELECT DISTINCT o FROM TutoringOffer o JOIN o.topicTags t WHERE LOWER(t) = LOWER(:tag)")
    List<TutoringOffer> findDistinctByTag(@Param("tag") String tag);

    @Query("SELECT o FROM TutoringOffer o WHERE o.owner.id = :ownerId")
    List<TutoringOffer> findByOwner_Id(@Param("ownerId") Long ownerId);
}
