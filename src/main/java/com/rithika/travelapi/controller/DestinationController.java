package com.rithika.travelapi.controller;

import com.rithika.travelapi.dto.DestinationResponse;
import com.rithika.travelapi.dto.ReviewRequest;
import com.rithika.travelapi.service.DestinationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final DestinationService service;

    public DestinationController(DestinationService service) {
        this.service = service;
    }

    @GetMapping
    public List<DestinationResponse> list(
            @RequestParam(required = false) String country) {
        var found = (country == null || country.isBlank())
                ? service.listAll()
                : service.listByCountry(country);
        return found.stream().map(DestinationResponse::new).toList();
    }

    @GetMapping("/{id}")
    public DestinationResponse getOne(@PathVariable Long id) {
        return new DestinationResponse(service.getOne(id));
    }

    @GetMapping("/{id}/rating")
    public Map<String, Object> rating(@PathVariable Long id) {
        service.getOne(id);   // 404 if the destination does not exist
        return Map.of("destinationId", id, "averageRating",
                service.averageRating(id));
    }

    @GetMapping("/{id}/reviews")
    public List<Map<String, Object>> reviews(@PathVariable Long id) {
        return service.reviewsFor(id).stream()
                .map(r -> Map.<String, Object>of(
                        "rating", r.getRating(),
                        "comment", r.getComment() == null ? "" : r.getComment(),
                        "author", r.getAuthor().getUsername()))
                .toList();
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<Map<String, Object>> addReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserDetails user) {
        var review = service.addReview(id, request, user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", review.getId(),
                "rating", review.getRating()));
    }
}
