package com.example.demo.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JWTUtil {

	private SecretKey SECRET_KEY;

	@Value("${jwt.secret}")
	private String jwtSecret;

	@PostConstruct
	public void init() {

		
		byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
		SECRET_KEY = Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(String username , String role) {
		
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role); 
		long currentTime = System.currentTimeMillis();
		long expireTime = currentTime + 3600000;
		return Jwts.builder()
				.addClaims(claims)
				.setSubject(username)
				.setIssuedAt(new Date(currentTime))
				.setExpiration(new Date(expireTime))
				.signWith(SECRET_KEY)
				.compact();
	}
	
	public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }
	public String extractRole(String token) {
		return extractAllClaims(token).get("role" , String.class);
	}
	
	public boolean validateToken(String token) {
        return !extractUsername(token).equals(null) && !isTokenExpired(token);
    }
	
	private boolean isTokenExpired(String token) {
        try
        {
        	return extractAllClaims(token).getExpiration().before(new Date());
        }
		catch(ExpiredJwtException e)
        {
			return true;
        }
    }

	private Claims extractAllClaims(String token) {
		// TODO Auto-generated method stub
		try {
		return Jwts.parserBuilder()
	               .setSigningKey(SECRET_KEY)
	               .build()
	               .parseClaimsJws(token)
	               .getBody();
		}
		catch(Exception e)
		{
			System.err.println("exception during JWT parsing: " + e.getMessage());
			return null;
		}
	}
}
