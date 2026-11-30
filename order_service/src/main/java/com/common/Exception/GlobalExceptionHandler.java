package com.common.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.common.Utils.ApiResponse;

import feign.FeignException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderNotFound(OrderNotFoundException ex) {
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(OrderIdIsNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderIdNotFound(OrderIdIsNotFoundException ex) {
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(InvalidOrderStatusException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderStatus(InvalidOrderStatusException ex) {
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(MenuIsNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleMenuId(MenuIsNotFoundException ex) {
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(FeignException.class)
	public ResponseEntity<ApiResponse<Void>> handleFeignException(FeignException ex) {
		HttpStatus status = ex.status() == 404 ? HttpStatus.NOT_FOUND : HttpStatus.BAD_GATEWAY;
		return ResponseEntity
				.status(status)
				.body(new ApiResponse<>(false, "Downstream service error: " + ex.getMessage()));
	}
}
