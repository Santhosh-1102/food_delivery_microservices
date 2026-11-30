package com.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import com.gateway.filter.JwtAuthFilter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@SpringBootTest
class GatewayApplicationTests {

	@Autowired
	private JwtAuthFilter jwtAuthFilter;

	@Test
	void contextLoads() {
	}

	@Test
	void publicAuthPathPassesWithoutToken() {
		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.post("/auth").build()
		);
		GatewayFilterChain chain = mock(GatewayFilterChain.class);
		when(chain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());

		jwtAuthFilter.filter(exchange, chain).block();
		assertTrue(exchange.getResponse().getStatusCode() == null);
	}

	@Test
	void protectedPathWithoutTokenReturnsUnauthorized() {
		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/api/order/fetch-order/1").build()
		);
		GatewayFilterChain chain = mock(GatewayFilterChain.class);

		jwtAuthFilter.filter(exchange, chain).block();
		assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
	}

	@Test
	void protectedPathWithValidTokenForwardsUserHeaders() {
		String secret = "food_delivery_backend_with_spring_boot_microservices";
		String token = Jwts.builder()
				.setSubject("santhosh")
				.claim("role", "ROLE_USER")
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 60_000))
				.signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
				.compact();

		MockServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/api/order/fetch-order/1")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
						.build()
		);

		final ServerWebExchange[] forwarded = new ServerWebExchange[1];
		GatewayFilterChain chain = ex -> {
			forwarded[0] = ex;
			return Mono.empty();
		};

		jwtAuthFilter.filter(exchange, chain).block();
		assertEquals("santhosh", forwarded[0].getRequest().getHeaders().getFirst("X-Authenticated-User"));
		assertEquals("ROLE_USER", forwarded[0].getRequest().getHeaders().getFirst("X-Authenticated-Role"));
	}
}
