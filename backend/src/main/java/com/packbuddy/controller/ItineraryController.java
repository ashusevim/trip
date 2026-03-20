package com.packbuddy.controller;

import com.packbuddy.entities.Itinerary;
import com.packbuddy.repositories.ItineraryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/itineraries")
public class ItineraryController {

    private final ItineraryRepository itineraryRepository;

    public ItineraryController(ItineraryRepository itineraryRepository) {
        this.itineraryRepository = itineraryRepository;
    }

    /** Template day-by-day activities for a destination (public read). */
    @GetMapping("/destination/{destinationId}")
    public ResponseEntity<List<Itinerary>> listByDestination(@PathVariable Long destinationId) {
        return ResponseEntity.ok(itineraryRepository.findByDestinationDestinationIdOrderByDayNumberAsc(destinationId));
    }
}
