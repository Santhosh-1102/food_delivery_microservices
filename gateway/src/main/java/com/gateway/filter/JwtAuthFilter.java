package com.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.gateway.utils.JwtUtils;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

	private static final List<String> PUBLIC_PATH_PREFIXES = List.of(
			"/auth",
			"/auth-service",
			"/actuator"
	);

	private final JwtUtils jwtUtils;

	public JwtAuthFilter(JwtUtils jwtUtils) {
		this.jwtUtils = jwtUtils;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		if (isPublicPath(path)) {
			return chain.filter(exchange);
		}

		String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return unauthorized(exchange, "Missing or invalid Authorization header");
		}

		String token = authHeader.substring(7).trim();
		if (token.isEmpty() || !jwtUtils.isTokenValid(token)) {
			return unauthorized(exchange, "Invalid or expired JWT token");
		}

		String username = jwtUtils.extractUsername(token);
		String role = jwtUtils.extractRole(token);

		ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
				.header("X-Authenticated-User", username != null ? username : "")
				.header("X-Authenticated-Role", role)
				.build();

		return chain.filter(exchange.mutate().request(mutatedRequest).build());
	}

	private boolean isPublicPath(String path) {
		return PUBLIC_PATH_PREFIXES.stream()
				.anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
	}

	private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(HttpStatus.UNAUTHORIZED);
		response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
		byte[] bytes = ("{\"success\":false,\"message\":\"" + message + "\"}")
				.getBytes(StandardCharsets.UTF_8);
		DataBuffer buffer = response.bufferFactory().wrap(bytes);
		return response.writeWith(Mono.just(buffer));
	}

	@Override
	public int getOrder() {
		return -1;
	}
}
