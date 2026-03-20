package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
//@Table(name = "PB_WEATHER")
@Data
public class WeatherInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long weatherId;

    private Double temperature;
    private String condition;
    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "destination_id")
    private Destination destination;
}
