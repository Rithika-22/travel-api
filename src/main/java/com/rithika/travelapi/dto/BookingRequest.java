package com.rithika.travelapi.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class BookingRequest {

    @NotNull(message = "destinationId is required")
    private Long destinationId;

    @NotNull(message = "travelDate is required")
    @Future(message = "travelDate must be in the future")
    private LocalDate travelDate;

    @Min(value = 1, message = "at least one traveller is required")
    @Max(value = 20, message = "at most 20 travellers per booking")
    private int travellers;

    public Long getDestinationId() {
        return destinationId;
    }

    public void setDestinationId(Long destinationId) {
        this.destinationId = destinationId;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public int getTravellers() {
        return travellers;
    }

    public void setTravellers(int travellers) {
        this.travellers = travellers;
    }
}
