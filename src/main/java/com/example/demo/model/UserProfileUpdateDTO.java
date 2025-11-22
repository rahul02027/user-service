package com.example.demo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserProfileUpdateDTO {
	@NotBlank(message = "Full name is mandatory")
    @Size(min = 2, max = 100)
    private String fullName;

    @Email(message = "Invalid email format")
    private String email;

    @Size(max = 13)
    private String phone;

    @Size(max = 255)
    private String address;
}
