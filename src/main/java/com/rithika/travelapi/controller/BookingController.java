package com.rithika.travelapi.controller;

import com.rithika.travelapi.dto.BookingRequest;
import com.rithika.travelapi.dto.BookingResponse;
import com.rithika.travelapi.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> book(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails user) {
        BookingResponse body =
                new BookingResponse(service.book(request, user.getUsername()));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping
    public List<BookingResponse> listMine(@AuthenticationPrincipal UserDetails user) {
        return service.listMine(user.getUsername()).stream()
                .map(BookingResponse::new).toList();
    }

    @GetMapping("/{id}")
    public BookingResponse getOne(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails user) {
        return new BookingResponse(service.getMine(id, user.getUsername()));
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails user) {
        return new BookingResponse(service.cancel(id, user.getUsername()));
    }
}
