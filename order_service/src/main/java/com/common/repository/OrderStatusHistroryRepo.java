package com.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.common.model.OrderStatusHistory;

public interface OrderStatusHistroryRepo extends JpaRepository<OrderStatusHistory, Long> {

	List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Integer orderId);
}
