package com.packbuddy.controller;

import com.packbuddy.dto.TripGeminiInsightResponse;
import com.packbuddy.dto.TripRequestDto;
import com.packbuddy.entities.Trip;
import com.packbuddy.entities.User;
import com.packbuddy.repositories.UserRepository;
import com.packbuddy.service.GeminiService;
import com.packbuddy.service.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;
    private final UserRepository userRepository;
    private final GeminiService geminiService;

    public TripController(
            TripService tripService,
            UserRepository userRepository,
            GeminiService geminiService) {
        this.tripService = tripService;
        this.userRepository = userRepository;
        this.geminiService = geminiService;
    }

    // 1. Endpoint to Plan/Create a Trip
    @PostMapping("/plan")
    public ResponseEntity<Trip> planTrip(@RequestBody TripRequestDto tripRequestDto) {
        Trip savedTrip = tripService.createTrip(tripRequestDto);
        return ResponseEntity.ok(savedTrip);
    }

    // 2. Endpoint to see all trips for a specific user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Trip>> getUserTrips(@PathVariable Long userId) {
        return ResponseEntity.ok(tripService.getTripsByUserId(userId));
    }

    /** Trip + destination + day-by-day itineraries (owner only). */
    @GetMapping("/{tripId}")
    public ResponseEntity<Trip> getTrip(@PathVariable Long tripId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Trip trip = tripService.getTripByIdForUser(tripId, user.getUserId());
        return ResponseEntity.ok(trip);
    }

    /**
     * Gemini-powered ideas for things to do and practical tips (same auth as {@link #getTrip(Long)}).
     */
    @GetMapping("/{tripId}/gemini-insights")
    public ResponseEntity<TripGeminiInsightResponse> getGeminiInsights(@PathVariable Long tripId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Trip trip = tripService.getTripByIdForUser(tripId, user.getUserId());
        TripGeminiInsightResponse body = geminiService.buildInsightsForTrip(trip);
        return ResponseEntity.ok(body);
    }
}