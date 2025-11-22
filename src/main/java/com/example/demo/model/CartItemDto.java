package com.example.demo.model;

import lombok.Data;

@Data
public class CartItemDto {
	
	private Long itemId;
    private Long productId;
    private String productName;
    private String profileImagePath;
    private int quantity;
    private double unitPrice;
    private double itemPrice;

    public CartItemDto() {}

    public CartItemDto(Long itemId, Long productId, String profileImagePath, String productName, int quantity, double unitPrice) {
        this.itemId = itemId;
        this.productId = productId;
        this.profileImagePath = "http://product-service/uploads/" + profileImagePath;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.itemPrice = unitPrice * quantity;
    }
}
