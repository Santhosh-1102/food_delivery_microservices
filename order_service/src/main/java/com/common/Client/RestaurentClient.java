package com.common.Client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.common.Utils.ApiResponse;
import com.common.dto.MenuItemResponse;
import com.common.dto.RestaurentDTO;

@FeignClient(name = "RESTAURENT-SERVICE")
public interface RestaurentClient {

    @GetMapping("/api/restaurent/{id}")
    RestaurentDTO getRestaurantById(@PathVariable("id") Integer id);

    @GetMapping("/api/restaurent/{restaurentId}/menu")
    ApiResponse<List<MenuItemResponse>> getMenu(@PathVariable("restaurentId") Integer restaurentId);
}
