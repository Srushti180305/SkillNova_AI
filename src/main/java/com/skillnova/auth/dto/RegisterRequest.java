package com.skillnova.auth.dto;

import com.skillnova.auth.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RegisterRequest {
	@NotBlank(message="name is required")
	private String name;
	@NotBlank(message="email is required")
	@Email(message="email should be valid")
	private String email;
	@NotBlank(message="Password is required")
	private String password;
	
	private Role role;
												

}
