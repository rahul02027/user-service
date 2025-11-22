package com.example.demo.model;

import lombok.Data;

@Data
public class UserLoginResponse {
	
	private String message;
	
	public UserLoginResponse(String message)
	{
		this.message = message;
	}

}
