package com.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.common.model.DeliveryAssignment;

@Repository
public interface DeliveryAssignmentRepo extends JpaRepository<DeliveryAssignment, Integer> {

	Optional<DeliveryAssignment> findByOrderId(Integer orderId);

	boolean existsByOrderId(Integer orderId);
}
