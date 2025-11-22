package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name="users")
@Entity
public class Person {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	
	@Column(unique = true,nullable = false)
	private String username;
	@Column(nullable = false)
	private String password;
	@Column(nullable = false)
    private String fullName;
	
    private String phone;
	@Column(nullable = false, unique = true)
    private String email;
    private String address;
    @ManyToOne(fetch = FetchType.LAZY)   // Many Persons to One Role
    @JoinColumn(name = "role_id") 
	private Role role;
	
    @OneToOne(mappedBy = "person" , orphanRemoval = true, fetch = FetchType.LAZY)
	private Cart cart;
	
	
}
