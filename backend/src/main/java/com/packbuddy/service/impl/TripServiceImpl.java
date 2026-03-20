package com.packbuddy.service.impl;

import com.packbuddy.dto.TripRequestDto;
import com.packbuddy.entities.Destination;
import com.packbuddy.entities.Trip;
import com.packbuddy.entities.User;
import com.packbuddy.repositories.DestinationRepository;
import com.packbuddy.repositories.TripRepository;
import com.packbuddy.repositories.UserRepository;
import com.packbuddy.service.TripService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
//@AllArgsConstructor
public class TripServiceImpl implements TripService { // Ensure you name this TripServiceImpl

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;
   
    

    public TripServiceImpl(TripRepository tripRepository, UserRepository userRepository,
			DestinationRepository destinationRepository) {
		super();
		this.tripRepository = tripRepository;
		this.userRepository = userRepository;
		this.destinationRepository = destinationRepository;
	}

	@Override
    public Trip createTrip(TripRequestDto dto) {
        // 1. Fetch User and Destination
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Destination dest = destinationRepository.findById(dto.getDestinationId())
                .orElseThrow(() -> new RuntimeException("Destination not found"));

        // 2. Calculate Number of Days
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate());
        if (days <= 0) days = 1; // At least one day

        // 3. Calculate Estimated Cost
        // Calculation: (Price per person * Guests * Days)
        Double totalCost = dest.getBasePricePerPerson() * dto.getGuestCount() * days;

        // 4. Create and Map Entity
        Trip trip = new Trip();
        trip.setUser(user);
        trip.setDestination(dest);
        trip.setStartDate(dto.getStartDate());
        trip.setEndDate(dto.getEndDate());
        trip.setTotalBudget(totalCost);
        trip.setGuestCount(dto.getGuestCount());
        trip.setStatus("PLANNED");
        trip.setTripName("My Trip to " + dest.getCity());

        return tripRepository.save(trip);
    }

	@Override
    public List<Trip> getTripsByUserId(Long userId) {
        return tripRepository.findByUserUserId(userId);
    }

    @Override
    public Trip getTripByIdForUser(Long tripId, Long userId) {
        return tripRepository.findByTripIdAndUserIdWithDestination(tripId, userId)
                .orElseThrow(() -> new RuntimeException("Trip not found or access denied"));
    }
}