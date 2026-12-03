package com.rithika.travelapi.repository;

import com.rithika.travelapi.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByDestinationIdOrderByCreatedAtDesc(Long destinationId);

    /**
     * Average rating for a destination. Spring Data cannot derive an average
     * from a method name, so this needs an explicit query. Returns null when
     * the destination has no reviews -- hence Double rather than double.
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.destination.id = :destinationId")
    Double averageRatingFor(@Param("destinationId") Long destinationId);
}
