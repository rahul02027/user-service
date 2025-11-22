package com.example.demo.model;

import lombok.Data;

@Data
public class ProductDto {
	private Long id;
    private String name;
    private String description;
    private Double price;
    private String brand;
    private String category;
    //private String sku;
    private String profileImagePath;
    //private Integer stockQuantity;
    private Boolean availabilityStatus;
    private Double averageRating;
}
