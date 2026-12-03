package com.rithika.travelapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private AppUser customer;

    @Column(nullable = false)
    private LocalDate travelDate;

    @Column(nullable = false)
    private int travellers;

    /**
     * The price is stored on the booking rather than read from the destination
     * at display time. If the destination price changes next month, an existing
     * booking must still show what was actually agreed.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Booking() {
    }

    public Booking(Destination destination, AppUser customer, LocalDate travelDate,
                   int travellers, BigDecimal totalPrice) {
        this.destination = destination;
        this.customer = customer;
        this.travelDate = travelDate;
        this.travellers = travellers;
        this.totalPrice = totalPrice;
    }

    public Long getId() {
        return id;
    }

    public Destination getDestination() {
        return destination;
    }

    public AppUser getCustomer() {
        return customer;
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

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
