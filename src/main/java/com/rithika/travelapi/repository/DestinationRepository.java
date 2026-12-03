package com.rithika.travelapi.repository;

import com.rithika.travelapi.model.Destination;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByCountryIgnoreCaseOrderByNameAsc(String country);
}
