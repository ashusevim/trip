package com.packbuddy.controller;

import com.packbuddy.entities.Destination;
import com.packbuddy.service.DestinationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
//@AllArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;
    
    public DestinationController(DestinationService destinationService) {
		super();
		this.destinationService = destinationService;
	}

	@GetMapping
    public ResponseEntity<List<Destination>> getDestinations(
            @RequestParam(required = false) String category) {
        
        List<Destination> destinations;
        if (category != null && !category.isEmpty()) {
            destinations = destinationService.getDestinationsByCategory(category);
        } else {
            destinations = destinationService.getAllDestinations();
        }
        return ResponseEntity.ok(destinations);
    }
}