package com.rithika.travelapi.repository;

import com.rithika.travelapi.model.Booking;
import com.rithika.travelapi.model.BookingStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerUsernameOrderByCreatedAtDesc(String username);

    Optional<Booking> findByIdAndCustomerUsername(Long id, String username);

    /**
     * How many travellers are already booked on a destination for a date.
     * COALESCE so an empty result returns 0 rather than null.
     */
    @Query("SELECT COALESCE(SUM(b.travellers), 0) FROM Booking b "
            + "WHERE b.destination.id = :destinationId "
            + "AND b.travelDate = :travelDate "
            + "AND b.status = :status")
    int countBookedTravellers(@Param("destinationId") Long destinationId,
                              @Param("travelDate") LocalDate travelDate,
                              @Param("status") BookingStatus status);
}
