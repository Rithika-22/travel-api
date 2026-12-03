package com.rithika.travelapi.service;

import com.rithika.travelapi.dto.BookingRequest;
import com.rithika.travelapi.exception.ConflictException;
import com.rithika.travelapi.exception.NotFoundException;
import com.rithika.travelapi.model.AppUser;
import com.rithika.travelapi.model.Booking;
import com.rithika.travelapi.model.BookingStatus;
import com.rithika.travelapi.model.Destination;
import com.rithika.travelapi.repository.AppUserRepository;
import com.rithika.travelapi.repository.BookingRepository;
import com.rithika.travelapi.repository.DestinationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final DestinationRepository destinations;
    private final AppUserRepository users;

    public BookingService(BookingRepository bookings,
                          DestinationRepository destinations,
                          AppUserRepository users) {
        this.bookings = bookings;
        this.destinations = destinations;
        this.users = users;
    }

    @Transactional
    public Booking book(BookingRequest request, String username) {
        AppUser customer = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("no such user: " + username));

        Destination destination = destinations.findById(request.getDestinationId())
                .orElseThrow(() -> new NotFoundException(
                        "no destination with id " + request.getDestinationId()));

        int remaining = placesRemaining(destination, request.getTravelDate());
        if (request.getTravellers() > remaining) {
            throw new ConflictException(
                    "only " + remaining + " place(s) left on that date");
        }

        // The price is calculated here and stored on the booking, so a later
        // change to the destination price does not rewrite what was agreed.
        BigDecimal total = destination.getPricePerPerson()
                .multiply(BigDecimal.valueOf(request.getTravellers()));

        return bookings.save(new Booking(
                destination, customer, request.getTravelDate(),
                request.getTravellers(), total));
    }

    @Transactional(readOnly = true)
    public List<Booking> listMine(String username) {
        return bookings.findByCustomerUsernameOrderByCreatedAtDesc(username);
    }

    /**
     * Loads a booking by id AND username, so one customer cannot read
     * another's booking by guessing an id.
     *
     * Returns 404 rather than 403 when the booking belongs to someone else: a
     * 403 would confirm that the id exists, which leaks information about
     * other customers' data.
     */
    @Transactional(readOnly = true)
    public Booking getMine(Long id, String username) {
        return bookings.findByIdAndCustomerUsername(id, username)
                .orElseThrow(() -> new NotFoundException("no booking with id " + id));
    }

    /**
     * Cancels a booking, which releases its places back to the destination --
     * only CONFIRMED bookings count against capacity.
     *
     * There is no save() call because the entity is loaded inside a
     * transaction and is therefore managed by the persistence context:
     * Hibernate detects the change and flushes it when the transaction
     * commits.
     */
    @Transactional
    public Booking cancel(Long id, String username) {
        Booking booking = getMine(id, username);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ConflictException("that booking is already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return booking;
    }

    @Transactional(readOnly = true)
    public int placesRemaining(Long destinationId, LocalDate date) {
        Destination destination = destinations.findById(destinationId)
                .orElseThrow(() -> new NotFoundException(
                        "no destination with id " + destinationId));
        return placesRemaining(destination, date);
    }

    /** Capacity minus the travellers already confirmed for that date. */
    private int placesRemaining(Destination destination, LocalDate date) {
        int booked = bookings.countBookedTravellers(
                destination.getId(), date, BookingStatus.CONFIRMED);
        return destination.getCapacity() - booked;
    }
}
