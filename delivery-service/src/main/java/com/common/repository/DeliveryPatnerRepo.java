package com.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.common.model.DeliveryPatner;

@Repository
public interface DeliveryPatnerRepo extends JpaRepository<DeliveryPatner, Integer>{

	Optional<DeliveryPatner> findFirstByAvailableTrue();
}
