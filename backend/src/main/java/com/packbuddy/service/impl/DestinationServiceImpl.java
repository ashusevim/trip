package com.packbuddy.service.impl;

import com.packbuddy.entities.Destination;
import com.packbuddy.repositories.DestinationRepository;
import com.packbuddy.service.DestinationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
//@AllArgsConstructor
public class DestinationServiceImpl implements DestinationService {

    private final DestinationRepository destinationRepository;
    

    public DestinationServiceImpl(DestinationRepository destinationRepository) {
		super();
		this.destinationRepository = destinationRepository;
	}

	@Override
    public List<Destination> getDestinationsByCategory(String category) {
        return destinationRepository.findByCategory(category);
    }

    @Override
    public List<Destination> getAllDestinations() {
        return destinationRepository.findAll();
    }
}