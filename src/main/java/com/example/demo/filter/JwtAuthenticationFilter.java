package com.example.demo.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.demo.security.JWTUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
	@Autowired
	JWTUtil jwtUtil;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		String authHeader = request.getHeader("Authorization");
		
		
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
	        String token = authHeader.substring(7);
	        try {
	            // validate token and set authentication
	            if (!jwtUtil.validateToken(token)) {
	                 response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	                 return;
	            }
	            
	            String username = jwtUtil.extractUsername(token);    
	            String role = jwtUtil.extractRole(token);
	            
	            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
	            
	            if (role != null && !role.isEmpty()) {
	                authorities.add(new SimpleGrantedAuthority(role));
	            }
	            
	            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, null ,authorities);
	            SecurityContextHolder.getContext().setAuthentication(authentication);
	            
	        }catch (Exception e) {
	            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	            return;
	        }
	    }
		
		filterChain.doFilter(request, response);

	}

}
