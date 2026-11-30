package com.common.dto;

import java.time.LocalDateTime;

import com.common.model.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderHistoryDTO {

	private OrderStatus status;
	private LocalDateTime changedAt;
}
