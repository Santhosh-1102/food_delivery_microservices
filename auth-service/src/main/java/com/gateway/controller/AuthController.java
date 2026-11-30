package com.gateway.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gateway.dto.user;
import com.gateway.utils.JwtUtils;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private JwtUtils utils;

	@PostMapping({ "", "/login" })
	public ResponseEntity<?> login(@RequestBody(required = false) user users) {
		if (users != null
				&& "santhosh".equals(users.getUsername())
				&& "1234".equals(users.getPassword())) {

			String token = utils.generateJwtToken(
					users.getUsername(),
					"ROLE_USER"
			);

			return ResponseEntity.ok(token);
		}

		return ResponseEntity
				.status(HttpStatus.UNAUTHORIZED)
				.body("Invalid username or password");
	}
}
