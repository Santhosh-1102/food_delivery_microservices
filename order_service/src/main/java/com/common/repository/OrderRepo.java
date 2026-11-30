package com.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.common.model.Order;

@Repository
public interface OrderRepo extends JpaRepository<Order, Integer>{

}
