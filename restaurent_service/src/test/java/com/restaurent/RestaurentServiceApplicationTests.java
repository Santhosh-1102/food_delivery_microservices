package com.restaurent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.restaurent.dto.FoodItemDTO;
import com.restaurent.dto.RestaurentDTO;
import com.restaurent.exception.RestaurentException;
import com.restaurent.model.FoodCategory;
import com.restaurent.service.FoodItemService;
import com.restaurent.service.RestaurentService;

@SpringBootTest
class RestaurentServiceApplicationTests {

	@Autowired
	private RestaurentService restaurentService;

	@Autowired
	private FoodItemService foodItemService;

	@Test
	void contextLoads() {
	}

	@Test
	void createRestaurantAndAddMenuItemsWorksCleanly() {
		RestaurentDTO created = restaurentService.createRestaurent(
				RestaurentDTO.builder()
						.name("Spice Garden")
						.location("Hyderabad")
						.open(true)
						.build()
		);

		assertNotNull(created.getId());
		assertNotNull(created.getFoodItems());

		FoodItemDTO item = foodItemService.addFoodItemToRestaurent(
				created.getId(),
				FoodItemDTO.builder()
						.name("Paneer Biryani")
						.description("Aromatic rice")
						.price(250.0)
						.category(FoodCategory.VEG)
						.build()
		);

		assertNotNull(item.getId());
		assertEquals(true, item.getAvailable());

		List<FoodItemDTO> menu = foodItemService.getMenu(created.getId());
		assertEquals(1, menu.size());
		assertEquals(item.getId(), menu.get(0).getId());

		RestaurentDTO fetched = restaurentService.getRestaurentById(created.getId());
		assertEquals(1, fetched.getFoodItems().size());
		assertEquals(item.getId(), fetched.getFoodItems().get(0).getId());
	}

	@Test
	void missingRestaurantThrowsException() {
		assertThrows(RestaurentException.class, () -> restaurentService.getRestaurentById(99999));
	}
}
