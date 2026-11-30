package com.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.common.DeliveryServiceApplication;
import com.common.client.OrderClient;
import com.common.dto.DeliveryAssignmentDTO;
import com.common.dto.OrderDTO;
import com.common.dto.PatnerDTO;
import com.common.exception.InvalidDeliveryStatusException;
import com.common.exception.OrderAssignedAlreadyException;
import com.common.model.DeliveryStatus;
import com.common.model.OrderStaus;
import com.common.repository.DeliveryPatnerRepo;
import com.common.service.DeliveryService;
import com.common.service.PatnerService;

@SpringBootTest(classes = DeliveryServiceApplication.class)
class DeliveryServiceApplicationTests {

	@Autowired
	private DeliveryService deliveryService;

	@Autowired
	private PatnerService patnerService;

	@Autowired
	private DeliveryPatnerRepo patnerRepo;

	@MockitoBean
	private OrderClient orderClient;

	@Test
	void contextLoads() {
	}

	@Test
	void assignAndCompleteDeliveryLifecycle() {
		PatnerDTO partner = patnerService.createPatner(
				new PatnerDTO(null, "Ravi", "9999999999", null)
		);
		assertNotNull(partner.getPatnerId());
		assertTrue(partner.getAvailable());

		when(orderClient.getOrderById(101))
				.thenReturn(new OrderDTO(101, 1, 400.0, OrderStaus.CONFIRMED));

		DeliveryAssignmentDTO assigned = deliveryService.assignDeliveryToPatner(101);
		assertEquals(DeliveryStatus.ASSIGNED, assigned.getStatus());
		assertEquals(101, assigned.getOrderId());

		assertThrows(OrderAssignedAlreadyException.class,
				() -> deliveryService.assignDeliveryToPatner(101));

		assertThrows(InvalidDeliveryStatusException.class,
				() -> deliveryService.updateDeliveryStatus(101, DeliveryStatus.DELIVERED));

		DeliveryAssignmentDTO pickedUp = deliveryService.updateDeliveryStatus(101, DeliveryStatus.PICKED_UP);
		assertEquals(DeliveryStatus.PICKED_UP, pickedUp.getStatus());

		DeliveryAssignmentDTO delivered = deliveryService.updateDeliveryStatus(101, DeliveryStatus.DELIVERED);
		assertEquals(DeliveryStatus.DELIVERED, delivered.getStatus());
		assertTrue(patnerRepo.findById(partner.getPatnerId()).orElseThrow().getAvailable());
	}
}
