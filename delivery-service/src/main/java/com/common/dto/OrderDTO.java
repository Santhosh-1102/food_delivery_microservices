package com.common.dto;

import com.common.model.OrderStaus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

	 private Integer orederId;

//    private Integer userId;

    private Integer restaurantId;

    private Double totalAmount;

    private OrderStaus status;

//    private LocalDateTime localTime;
}
