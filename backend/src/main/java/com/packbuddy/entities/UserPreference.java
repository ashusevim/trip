package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
//@Table(name = "PB_USER_PREFERENCE")
@Data
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long preferenceId;

    private String travelType;
    private String foodPreference;
    private String budgetRange;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
