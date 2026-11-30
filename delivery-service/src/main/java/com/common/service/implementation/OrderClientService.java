package com.common.service.implementation;

import org.springframework.stereotype.Service;

import com.common.client.OrderClient;
import com.common.dto.OrderDTO;
import com.common.exception.OrderIdIsNotFoundException;
import com.common.exception.OrderServiceUnavailableException;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderClientService {

	private final OrderClient client;

	@CircuitBreaker(name = "orderService", fallbackMethod = "orderFallback")
	@Retry(name = "orderService")
	public OrderDTO getOrder(Integer orderId) {
		try {
			return client.getOrderById(orderId);
		} catch (FeignException.NotFound ex) {
			throw new OrderIdIsNotFoundException("Order id is not found: " + orderId);
		}
	}

	public OrderDTO orderFallback(Integer orderId, Throwable ex) {
		if (ex instanceof OrderIdIsNotFoundException notFound) {
			throw notFound;
		}
		throw new OrderServiceUnavailableException("Order service is temporarily unavailable");
	}
}
