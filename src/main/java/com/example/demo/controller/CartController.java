
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.AddCartItemRequest;
import com.example.demo.model.CartItemDto;
import com.example.demo.model.UpdateCartItemRequest;
import com.example.demo.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    
	private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    
 // Get all items in the cart
    @GetMapping("/")
    public ResponseEntity<List<CartItemDto>> getCartItems() {
        List<CartItemDto> items = cartService.getAllItems();
        return ResponseEntity.ok(items);
    }

    // Add item to the cart
    @PostMapping("/add")
    public ResponseEntity<Void> addItem(@RequestBody AddCartItemRequest request) {
        cartService.addItem(request);
        return ResponseEntity.ok().build();
    }

    // Update item quantity
    @PutMapping("/update/{itemId}")
    public ResponseEntity<?> updateItem(@PathVariable Long itemId, @RequestBody UpdateCartItemRequest request) {
        try {
    	cartService.updateItem(itemId, request);
        }
        catch (ResourceNotFoundException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
        return ResponseEntity.ok().build();
    }

    // Remove item from cart
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<?> removeItem(@PathVariable Long itemId) {
        try {
        	cartService.removeItem(itemId);
        }
    	catch(ResourceNotFoundException e)
        {
    		return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/total-price")
    public ResponseEntity<Double> getCartTotalPrice() {
        List<CartItemDto> items = cartService.getAllItems();
        double totalPrice = cartService.calculateTotalPrice(items);
        return ResponseEntity.ok(totalPrice);
    }

    // Clear the cart
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart();
        return ResponseEntity.noContent().build();
    }
}
