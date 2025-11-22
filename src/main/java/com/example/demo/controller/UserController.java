package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.exception.UsernameAlreadyExistsException;
import com.example.demo.model.Person;
import com.example.demo.model.UserLoginRequest;
import com.example.demo.model.UserLoginResponse;
import com.example.demo.model.UserProfileResponseDTO;
import com.example.demo.model.UserProfileUpdateDTO;
import com.example.demo.model.UserRegistrationRequest;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users/")
public class UserController {
	

    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
	public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest request , BindingResult bindingResult)
	{
    	if(bindingResult.hasErrors())
    	{
    		return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
    	}
    	try {
            Person person = userService.registerUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(person);
        } catch (UsernameAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Registration failed: " + e.getMessage());
        }	}
	@PostMapping("/login")
	public ResponseEntity<UserLoginResponse>loginUser(@RequestBody UserLoginRequest request)
	{
		try {
			String token = userService.signInUser(request);
			return ResponseEntity.ok(new UserLoginResponse(token));
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new UserLoginResponse("Invalid credentials"));
		}
	
	}
	@GetMapping("/myprofile")
	public ResponseEntity<UserProfileResponseDTO> getMyProfile(){
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String userName = authentication.getName();
		UserProfileResponseDTO userProfile = userService.getUserProfile(userName);
		return ResponseEntity.ok(userProfile);
	}
	
	@PutMapping("/myprofile")
	public ResponseEntity<?>updateMyProfile(Authentication authentication , @Valid @RequestBody UserProfileUpdateDTO updateDTO , BindingResult bindingResult) {
		
		if(bindingResult.hasErrors())
		{
			return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
		}
		String userName = authentication.getName();
		userService.updateUserProfile(userName, updateDTO);
		return ResponseEntity.ok("Profile updated successfully");
	}
	
}
