package com.example.demo.model;

import lombok.Data;

@Data
public class UserProfileResponseDTO {
    
	private String username;
    private String fullName;
    private String email;
    private String phone;
    private String address;
}
