package com.rithika.travelapi.service;

import com.rithika.travelapi.dto.ReviewRequest;
import com.rithika.travelapi.exception.NotFoundException;
import com.rithika.travelapi.model.AppUser;
import com.rithika.travelapi.model.Destination;
import com.rithika.travelapi.model.Review;
import com.rithika.travelapi.repository.AppUserRepository;
import com.rithika.travelapi.repository.DestinationRepository;
import com.rithika.travelapi.repository.ReviewRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DestinationService {

    private final DestinationRepository destinations;
    private final ReviewRepository reviews;
    private final AppUserRepository users;

    public DestinationService(DestinationRepository destinations,
                              ReviewRepository reviews,
                              AppUserRepository users) {
        this.destinations = destinations;
        this.reviews = reviews;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<Destination> listAll() {
        return destinations.findAll();
    }

    @Transactional(readOnly = true)
    public List<Destination> listByCountry(String country) {
        return destinations.findByCountryIgnoreCaseOrderByNameAsc(country);
    }

    @Transactional(readOnly = true)
    public Destination getOne(Long id) {
        return destinations.findById(id)
                .orElseThrow(() -> new NotFoundException("no destination with id " + id));
    }

    @Transactional(readOnly = true)
    public List<Review> reviewsFor(Long destinationId) {
        return reviews.findByDestinationIdOrderByCreatedAtDesc(destinationId);
    }

    /** Average rating, or 0 when a destination has no reviews yet. */
    @Transactional(readOnly = true)
    public double averageRating(Long destinationId) {
        Double average = reviews.averageRatingFor(destinationId);
        return average == null ? 0d : Math.round(average * 10) / 10d;
    }

    /**
     * The 1-5 range is not re-checked here because @Min and @Max on
     * ReviewRequest are enforced by @Valid in the controller, which rejects a
     * bad rating with 400 before this method is ever reached.
     */
    @Transactional
    public Review addReview(Long destinationId, ReviewRequest request, String username) {
        Destination destination = getOne(destinationId);
        AppUser author = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("no such user: " + username));
        return reviews.save(new Review(
                destination, author, request.getRating(), request.getComment()));
    }
}
