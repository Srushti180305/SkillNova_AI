package com.skillnova.auth.dto;

import com.skillnova.auth.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class AuthResponse {
	
	private String token;
	private String email;
	private Role role;
	
}
