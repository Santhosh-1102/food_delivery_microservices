package com.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.common.utils.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(DeliveryPatnerIsNotAvailableException.class)
	public ResponseEntity<ApiResponse<Void>> handlePatnerIdException(DeliveryPatnerIsNotAvailableException ex) {
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(OrderAssignedAlreadyException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderAssignedException(OrderAssignedAlreadyException ex) {
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(OrderIdIsNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderIdNotFoundException(OrderIdIsNotFoundException ex) {
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(InvalidDeliveryStatusException.class)
	public ResponseEntity<ApiResponse<Void>> handleInvalidDeliveryStatus(InvalidDeliveryStatusException ex) {
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(OrderServiceUnavailableException.class)
	public ResponseEntity<ApiResponse<Void>> handleOrderServiceUnavailable(OrderServiceUnavailableException ex) {
		return ResponseEntity
				.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ApiResponse<>(false, ex.getMessage()));
	}
}
