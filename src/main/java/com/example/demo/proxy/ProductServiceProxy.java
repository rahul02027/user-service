package com.example.demo.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.model.ProductDto;
@Component
@FeignClient(name = "product-service")
public interface ProductServiceProxy {
	@GetMapping("/api/products/{id}")
	ProductDto getProductById(@PathVariable("id") Long id);
}
