package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
//@Table(name = "PB_SAVED_TRIP")
@Data
public class SavedTrip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long savedTripId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip;
}
