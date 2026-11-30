package com.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.common.OrderServiceApplication;
import com.common.Client.RestaurentClient;
import com.common.Service.OrderService;
import com.common.Utils.ApiResponse;
import com.common.dto.MenuItemResponse;
import com.common.dto.OrderDTO;
import com.common.dto.OrderHistoryDTO;
import com.common.dto.OrderItemRequest;
import com.common.dto.OrderRequest;
import com.common.dto.RestaurentDTO;
import com.common.model.Order;
import com.common.model.OrderStatus;
import com.common.repository.OrderItemRepo;

@SpringBootTest(classes = OrderServiceApplication.class)
class OrderServiceApplicationTests {

	@Autowired
	private OrderService orderService;

	@Autowired
	private OrderItemRepo orderItemRepo;

	@MockitoBean
	private RestaurentClient restaurentClient;

	@Test
	void contextLoads() {
	}

	@Test
	void placeOrderPersistsItemsAndTracksStatusHistory() {
		RestaurentDTO restaurant = new RestaurentDTO();
		restaurant.setId(1);
		restaurant.setName("Spice Garden");
		restaurant.setOpen(true);

		MenuItemResponse item1 = new MenuItemResponse();
		item1.setId(10);
		item1.setName("Biryani");
		item1.setPrice(200.0);
		item1.setAvailable(true);

		when(restaurentClient.getRestaurantById(1)).thenReturn(restaurant);
		when(restaurentClient.getMenu(1)).thenReturn(new ApiResponse<>(true, "SUCCESS", List.of(item1)));

		OrderItemRequest itemReq = new OrderItemRequest();
		itemReq.setMenuItemId(10);
		itemReq.setQuantity(2);

		OrderRequest req = new OrderRequest();
		req.setItems(List.of(itemReq));

		OrderDTO placed = orderService.getMenu(1, req);
		assertNotNull(placed.getOrederId());
		assertEquals(400.0, placed.getTotalAmount());
		assertEquals(OrderStatus.CONFIRMED, placed.getStatus());
		assertEquals(1, orderItemRepo.findAll().size());

		Order updated = orderService.updateOrderStatus(placed.getOrederId(), OrderStatus.PREPARING);
		assertEquals(OrderStatus.PREPARING, updated.getStatus());

		List<OrderHistoryDTO> history = orderService.getOrderStatusHistory(placed.getOrederId());
		assertEquals(2, history.size());
		assertEquals(OrderStatus.CONFIRMED, history.get(0).getStatus());
		assertEquals(OrderStatus.PREPARING, history.get(1).getStatus());
	}
}
