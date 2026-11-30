package com.common.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.common.dto.OrderDTO;

@FeignClient(name = "ORDER-SERVICE")
public interface OrderClient {

	@GetMapping("/api/order/fetch-order/{orderId}")
	OrderDTO getOrderById(@PathVariable("orderId") Integer orderId);
}
