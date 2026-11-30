package com.common.Service;

import java.util.List;

import com.common.dto.OrderDTO;
import com.common.dto.OrderHistoryDTO;
import com.common.dto.OrderRequest;
import com.common.dto.RestaurentDTO;
import com.common.model.Order;
import com.common.model.OrderStatus;

public interface OrderService {
	
	RestaurentDTO validateRestaurant(Integer restaurantId);
	
	OrderDTO getMenu(Integer restaurentId,OrderRequest request);
	
	OrderDTO getOrderById(Integer orderId);
	
	Order updateOrderStatus(Integer orderId,OrderStatus status);
	
	List<OrderHistoryDTO> getOrderStatusHistory(Integer orderId);

}
