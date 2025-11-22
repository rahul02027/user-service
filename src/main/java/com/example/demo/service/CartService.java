package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.AddCartItemRequest;
import com.example.demo.model.Cart;
import com.example.demo.model.CartItem;
import com.example.demo.model.CartItemDto;
import com.example.demo.model.Person;
import com.example.demo.model.ProductDto;
import com.example.demo.model.UpdateCartItemRequest;
import com.example.demo.proxy.ProductServiceProxy;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.PersonRepository;

@Service
public class CartService {

	@Autowired
	CartItemRepository cartItemRepository;
	@Autowired
	CartRepository cartRepository;
	@Autowired
	PersonRepository personRepository;
	ProductServiceProxy productServiceProxy;
	
    @Autowired
    public CartService(ProductServiceProxy productServiceProxy) {
        this.productServiceProxy = productServiceProxy;
    }
	
	public CartService()
	{

	}
    public Person getCurrentPerson() {
        String userName = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return personRepository.findByUsername(userName).orElse(null);
    }
	
			
	public List<CartItemDto> getAllItems() {
		// TODO Auto-generated method stub
	    String userName = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
	    Person person = personRepository.findByUsername(userName)
	            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

	    Cart cart = cartRepository.findByPersonId(person.getId())
	            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
	    
	    List<CartItemDto> dtoList = new ArrayList<>();
	    for (CartItem item : cart.getItems()) {    	
	        ProductDto productDto = productServiceProxy.getProductById(item.getProductId());    
	        CartItemDto cartItemDto = new CartItemDto(item.getId(), item.getProductId(),productDto.getProfileImagePath(),productDto.getName(),item.getQuantity(),productDto.getPrice());
	        dtoList.add(cartItemDto);
	    }
	    
		return dtoList;
	}

	public void addItem(AddCartItemRequest request) {
		// TODO Auto-generated method stub
		
		Person person = getCurrentPerson();
		Cart cart = cartRepository.findByPersonId(person.getId())
		        .orElseGet(() -> {
		            Cart newCart = new Cart();
		            newCart.setPerson(person);
		            return cartRepository.save(newCart);
		        });

		    // Step 2: Check if item already exists in cart
		    Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), request.getProductId());

		    if (existingItemOpt.isPresent()) {
		        // Update quantity
		        CartItem existingItem = existingItemOpt.get();
		        existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
		        cartItemRepository.save(existingItem);
		    } else {
		        // Add new item
		        CartItem newItem = new CartItem();
		        newItem.setCart(cart);
		        newItem.setProductId(request.getProductId());
		        newItem.setQuantity(request.getQuantity());
		        cartItemRepository.save(newItem);
		    }
	}

	public void updateItem(Long itemId, UpdateCartItemRequest request) {
		// TODO Auto-generated method stub
		Person person = getCurrentPerson();
		Optional<Cart>cartOpt = cartRepository.findByPersonId(person.getId());
		if(cartOpt.isEmpty())
			return;
		Cart cart = cartOpt.get();
		CartItem cartItem = cartItemRepository.findById(itemId)
				.filter(item -> item.getCart().getId().equals(cart.getId()))
				.orElseThrow(() -> new ResourceNotFoundException("Item doesn't exist"));

		cartItem.setQuantity(request.getQuantity());
		cartItemRepository.save(cartItem);
		
	}

	public void removeItem(Long itemId) {
		// TODO Auto-generated method stub
		Person person = getCurrentPerson();
		Optional<Cart>cartOpt = cartRepository.findByPersonId(person.getId());
		if(cartOpt.isEmpty())
			return;
		Cart cart = cartOpt.get();
		
		CartItem cartItem = cartItemRepository.findById(itemId)
				.filter(item -> item.getCart().getId().equals(cart.getId()))
				.orElseThrow(() -> new ResourceNotFoundException("Item doesn't exist"));
		cartItemRepository.deleteById(itemId);
		
	}

	public void clearCart() {
		// TODO Auto-generated method stub
		Person person = getCurrentPerson();
		Optional<Cart>cartOpt = cartRepository.findByPersonId(person.getId());
		if(cartOpt.isEmpty())
			return;
		Cart cart = cartOpt.get();
		cartItemRepository.deleteAll(cart.getItems());
		cart.getItems().clear();
		cartRepository.save(cart); 
	}

	public double calculateTotalPrice(List<CartItemDto> items) {
		// TODO Auto-generated method stub
		return items.stream().mapToDouble(item -> item.getItemPrice()).sum();
	}
	
	
}
