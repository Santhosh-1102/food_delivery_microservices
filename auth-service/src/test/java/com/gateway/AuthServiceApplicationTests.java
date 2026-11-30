package com.gateway;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@AutoConfigureMockMvc
class AuthServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void loginSuccessReturnsJwtToken() throws Exception {
		MvcResult result = mockMvc.perform(post("/auth")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"santhosh\",\"password\":\"1234\"}"))
				.andExpect(status().isOk())
				.andReturn();

		String token = result.getResponse().getContentAsString();
		assertNotNull(token);
		assertFalse(token.isBlank());
	}

	@Test
	void loginFailureReturnsUnauthorized() throws Exception {
		mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"santhosh\",\"password\":\"wrong\"}"))
				.andExpect(status().isUnauthorized());
	}
}
