package com.packbuddy.service;

import com.packbuddy.entities.Destination;
import java.util.List;

public interface DestinationService {
    List<Destination> getDestinationsByCategory(String category);
    List<Destination> getAllDestinations();
}