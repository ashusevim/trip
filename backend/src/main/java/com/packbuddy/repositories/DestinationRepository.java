package com.packbuddy.repositories;

import com.packbuddy.entities.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {
    // Spring creates the SQL: SELECT * FROM pb_destination WHERE category = ?
    List<Destination> findByCategory(String category);
}