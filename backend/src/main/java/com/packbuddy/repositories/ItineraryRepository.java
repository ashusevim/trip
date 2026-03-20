package com.packbuddy.repositories;

import com.packbuddy.entities.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {

    List<Itinerary> findByDestinationDestinationIdOrderByDayNumberAsc(Long destinationId);
}
