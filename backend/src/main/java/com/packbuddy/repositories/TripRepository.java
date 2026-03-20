package com.packbuddy.repositories;

import com.packbuddy.entities.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByUserUserId(Long userId);

    @Query("SELECT DISTINCT t FROM Trip t JOIN FETCH t.destination d "
            + "WHERE t.tripId = :tripId AND t.user.userId = :userId")
    Optional<Trip> findByTripIdAndUserIdWithDestination(@Param("tripId") Long tripId, @Param("userId") Long userId);
}
