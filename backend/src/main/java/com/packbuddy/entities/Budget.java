package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "PB_BUDGET")
@Data
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long budgetId;

    private Double estimatedCost;
    private Double actualCost;
    private String currency;

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip;
}
