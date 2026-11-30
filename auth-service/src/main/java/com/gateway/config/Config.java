package com.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class Config {

	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity security) throws Exception {
		
		return security
			.csrf(csrf->csrf.disable())
			.authorizeHttpRequests(auth->auth.anyRequest().permitAll())
			.build();
	}
	
}
