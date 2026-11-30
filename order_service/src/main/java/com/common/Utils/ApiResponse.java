package com.common.Utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

	 	private boolean success;
	    private String message;
	    private T data;
	    
	    public ApiResponse(boolean success, String message) {
	        this.success = success;
	        this.message = message;
	    }
}
