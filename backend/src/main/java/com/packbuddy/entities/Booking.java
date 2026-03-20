package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "PB_BOOKING")
@Data
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    private String bookingType;
    private String provider;
    private Double cost;
    private LocalDate bookingDate;

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip;
}
