package com.rithika.travelapi.dto;

import com.rithika.travelapi.model.Destination;
import java.math.BigDecimal;

public class DestinationResponse {

    private final Long id;
    private final String name;
    private final String country;
    private final String description;
    private final BigDecimal pricePerPerson;
    private final int capacity;

    public DestinationResponse(Destination d) {
        this.id = d.getId();
        this.name = d.getName();
        this.country = d.getCountry();
        this.description = d.getDescription();
        this.pricePerPerson = d.getPricePerPerson();
        this.capacity = d.getCapacity();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPricePerPerson() {
        return pricePerPerson;
    }

    public int getCapacity() {
        return capacity;
    }
}
