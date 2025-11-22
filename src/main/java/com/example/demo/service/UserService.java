package com.example.demo.service;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.exception.UsernameAlreadyExistsException;
import com.example.demo.model.Person;
import com.example.demo.model.Role;
import com.example.demo.model.UserLoginRequest;
import com.example.demo.model.UserProfileResponseDTO;
import com.example.demo.model.UserProfileUpdateDTO;
import com.example.demo.model.UserRegistrationRequest;
import com.example.demo.repository.PersonRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.security.JWTUtil;

@Service
public class UserService {
	
	@Autowired
	private PersonRepository personRepository;
    @Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private RoleRepository roleRepository;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JWTUtil jwtUtil;
	@Autowired
	private ModelMapper modelMapper;
	
	
	public UserProfileResponseDTO getUserProfile(String username) {
		Person person = personRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		return modelMapper.map(person, UserProfileResponseDTO.class);
	}
	
	public void updateUserProfile(String username , UserProfileUpdateDTO updateDTO) {
		Person person = personRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		modelMapper.map(updateDTO,person);
		personRepository.save(person);
	}
	
	public Person registerUser(UserRegistrationRequest request) {
		
		if (personRepository.findByUsername(request.getUsername()).isPresent()) {
	        throw new UsernameAlreadyExistsException("Username already exists: " + request.getUsername());
	    }
	    
	    Person person = new Person();
	    person.setUsername(request.getUsername());
	    person.setPassword(passwordEncoder.encode(request.getPassword()));
	    person.setFullName(request.getFullName());
	    person.setEmail(request.getEmail());
	    person.setPhone(request.getPhone());
	    person.setAddress(request.getAddress());
	    
	    Role personRole = roleRepository.findByRoleName("CUSTOMER")
	        .orElseThrow(() -> new RuntimeException("Role 'CUSTOMER' not found"));
	    person.setRole(personRole);
	    
	    return personRepository.save(person);
	}
	
	public String signInUser(UserLoginRequest request) throws Exception {
		
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
		String role = user.getAuthorities().iterator().next().getAuthority();
		String token = jwtUtil.generateToken(user.getUsername(), role);
		
		return token;
	}

}
