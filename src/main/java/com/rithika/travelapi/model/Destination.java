package com.rithika.travelapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "destination")
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String country;

    @Column(length = 2000)
    private String description;

    /**
     * BigDecimal and not double. Money in a floating point type accumulates
     * rounding error -- 0.1 + 0.2 is not 0.3. Expect to be asked why.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerPerson;

    /** How many people can be booked in total. */
    @Column(nullable = false)
    private int capacity;

    protected Destination() {
    }

    public Destination(String name, String country, String description,
                       BigDecimal pricePerPerson, int capacity) {
        this.name = name;
        this.country = country;
        this.description = description;
        this.pricePerPerson = pricePerPerson;
        this.capacity = capacity;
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
