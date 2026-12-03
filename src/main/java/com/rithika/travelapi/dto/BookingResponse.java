package com.rithika.travelapi.dto;

import com.rithika.travelapi.model.Booking;
import com.rithika.travelapi.model.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingResponse {

    private final Long id;
    private final String destinationName;
    private final LocalDate travelDate;
    private final int travellers;
    private final BigDecimal totalPrice;
    private final BookingStatus status;

    public BookingResponse(Booking booking) {
        this.id = booking.getId();
        this.destinationName = booking.getDestination().getName();
        this.travelDate = booking.getTravelDate();
        this.travellers = booking.getTravellers();
        this.totalPrice = booking.getTotalPrice();
        this.status = booking.getStatus();
    }

    public Long getId() {
        return id;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public int getTravellers() {
        return travellers;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
