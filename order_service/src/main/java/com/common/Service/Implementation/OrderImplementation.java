package com.common.Service.Implementation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.common.Client.RestaurentClient;
import com.common.Exception.InvalidOrderStatusException;
import com.common.Exception.MenuIsNotFoundException;
import com.common.Exception.OrderIdIsNotFoundException;
import com.common.Service.OrderService;
import com.common.Utils.ApiResponse;
import com.common.Utils.OrderStatusValidator;
import com.common.dto.MenuItemResponse;
import com.common.dto.OrderDTO;
import com.common.dto.OrderHistoryDTO;
import com.common.dto.OrderItemRequest;
import com.common.dto.OrderRequest;
import com.common.dto.RestaurentDTO;
import com.common.model.Order;
import com.common.model.OrderItems;
import com.common.model.OrderStatus;
import com.common.model.OrderStatusHistory;
import com.common.repository.OrderItemRepo;
import com.common.repository.OrderRepo;
import com.common.repository.OrderStatusHistroryRepo;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderImplementation implements OrderService {

	private final RestaurentClient restaurentClient;
	private final OrderRepo orderRepo;
	private final OrderItemRepo orderItemRepo;
	private final OrderStatusValidator orderStatusValidator;
	private final OrderStatusHistroryRepo history;

	@Override
	public RestaurentDTO validateRestaurant(Integer restaurantId) {
		try {
			return restaurentClient.getRestaurantById(restaurantId);
		} catch (FeignException.NotFound ex) {
			throw new MenuIsNotFoundException("Restaurant not found with id: " + restaurantId);
		}
	}

	@Override
	@Transactional
	public OrderDTO getMenu(Integer restaurentId, OrderRequest request) {
		if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
			throw new IllegalArgumentException("Order request must contain at least one item");
		}

		RestaurentDTO restaurant = validateRestaurant(restaurentId);
		if (restaurant == null) {
			throw new MenuIsNotFoundException("Restaurant not found with id: " + restaurentId);
		}
		if (Boolean.FALSE.equals(restaurant.getOpen())) {
			throw new IllegalArgumentException("Restaurant is currently closed: " + restaurentId);
		}

		ApiResponse<List<MenuItemResponse>> orderMenu;
		try {
			orderMenu = restaurentClient.getMenu(restaurentId);
		} catch (FeignException.NotFound ex) {
			throw new MenuIsNotFoundException("Menu not found for restaurant id: " + restaurentId);
		}

		List<MenuItemResponse> menu = (orderMenu != null && orderMenu.getData() != null)
				? orderMenu.getData()
				: List.of();

		Map<Integer, MenuItemResponse> menuMap = menu.stream()
				.collect(Collectors.toMap(MenuItemResponse::getId, item -> item, (a, b) -> a));

		double totalAmount = 0;
		List<OrderItems> itemsToSave = new ArrayList<>();

		for (OrderItemRequest item : request.getItems()) {
			if (item.getMenuItemId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
				throw new IllegalArgumentException("Each order item must specify a valid menuItemId and positive quantity");
			}

			MenuItemResponse menuItem = menuMap.get(item.getMenuItemId());
			if (menuItem == null) {
				throw new MenuIsNotFoundException("Menu item is not available: " + item.getMenuItemId());
			}
			if (!Boolean.TRUE.equals(menuItem.getAvailable())) {
				throw new MenuIsNotFoundException("Menu item is out of stock: " + menuItem.getName());
			}

			double linePrice = menuItem.getPrice() * item.getQuantity();
			totalAmount += linePrice;

			itemsToSave.add(OrderItems.builder()
					.foodItemId(menuItem.getId())
					.quantity(item.getQuantity())
					.price(menuItem.getPrice())
					.build());
		}

		Order order = new Order();
		order.setRestaurantId(restaurentId);
		order.setTotalAmount(totalAmount);
		order.setStatus(OrderStatus.CONFIRMED);

		Order savedOrder = orderRepo.save(order);

		for (OrderItems orderItem : itemsToSave) {
			orderItem.setOrderId(savedOrder.getOrederId());
		}
		orderItemRepo.saveAll(itemsToSave);

		OrderStatusHistory initialHistory = new OrderStatusHistory();
		initialHistory.setOrderId(savedOrder.getOrederId());
		initialHistory.setStatus(OrderStatus.CONFIRMED);
		initialHistory.setChangedAt(LocalDateTime.now());
		history.save(initialHistory);

		return mapToResponse(savedOrder);
	}

	private OrderDTO mapToResponse(Order order) {
		return new OrderDTO(
				order.getOrederId(),
				order.getRestaurantId(),
				order.getTotalAmount(),
				order.getStatus()
		);
	}

	@Override
	public OrderDTO getOrderById(Integer orderId) {
		Order order = orderRepo.findById(orderId)
				.orElseThrow(() -> new OrderIdIsNotFoundException("Order id is not found: " + orderId));
		return mapToResponse(order);
	}

	@Override
	@Transactional
	public Order updateOrderStatus(Integer orderId, OrderStatus status) {
		Order order = orderRepo.findById(orderId)
				.orElseThrow(() -> new OrderIdIsNotFoundException("Order is not found: " + orderId));

		if (status == null || !orderStatusValidator.isValid(order.getStatus(), status)) {
			throw new InvalidOrderStatusException(
					"Invalid Status Change From " + order.getStatus() + " to " + status
			);
		}

		OrderStatusHistory orderHistory = new OrderStatusHistory();
		orderHistory.setOrderId(orderId);
		orderHistory.setStatus(status);
		orderHistory.setChangedAt(LocalDateTime.now());
		history.save(orderHistory);

		order.setStatus(status);
		order.setUpdatedAt(LocalDateTime.now());
		return orderRepo.save(order);
	}

	@Override
	public List<OrderHistoryDTO> getOrderStatusHistory(Integer orderId) {
		if (!orderRepo.existsById(orderId)) {
			throw new OrderIdIsNotFoundException("Order is not found: " + orderId);
		}
		return history.findByOrderIdOrderByChangedAtAsc(orderId)
				.stream()
				.map(h -> new OrderHistoryDTO(h.getStatus(), h.getChangedAt()))
				.toList();
	}
}
