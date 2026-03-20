package com.packbuddy.service;

import com.packbuddy.dto.TripRequestDto;
import com.packbuddy.entities.Trip;
import java.util.List;

public interface TripService {
    Trip createTrip(TripRequestDto tripRequestDto);
    List<Trip> getTripsByUserId(Long userId);
    Trip getTripByIdForUser(Long tripId, Long userId);
}