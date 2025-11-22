package com.example.demo.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.repository.PersonRepository;

@Configuration
public class ModelMapperConfig {
	
	 @Bean
	 public ModelMapper modelMapper() {
		 return new ModelMapper();
	 }
}
