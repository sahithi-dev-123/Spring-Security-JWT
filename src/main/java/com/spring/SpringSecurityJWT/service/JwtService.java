package com.spring.SpringSecurityJWT.service;

import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	private static final String SECRET1 = "RyfrgtdsgZGxhdcgyjmgfndbertyghjkuihjggRANDOM_STRINGvgnfhdcgvhfn=\r\n";
	
	private String SECRET2;
	
	public JwtService() {
		SECRET2= generateSecretKey();
	}

	private String generateSecretKey() {
		// TODO Auto-generated method stub
		try {
			KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256"); //Algorithm
			SecretKey secKey = keyGen.generateKey();
			System.out.println("Secret Key : "+ secKey.toString());
			return Base64.getEncoder().encodeToString(secKey.getEncoded());
		}
		catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Error generating secret key",e);
		}
	}

	public String generateToken(String username) {
		// TODO Auto-generated method stub
		
		Map<String, Object> claims = new HashMap<>();
		
		
		return Jwts.builder()
				.setClaims(claims)
				.setSubject(username)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis()+1000*60*3))
				.signWith(getKey(), SignatureAlgorithm.HS256)
				.compact();   // 3 mins
	}

	private Key getKey() {
		// TODO Auto-generated method stub
		byte[] keyBytes = Decoders.BASE64.decode(SECRET2);
		
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String extractUserName(String token) {
		// TODO Auto-generated method stub
		return extractClaim(token, Claims::getSubject);
	}
	
	private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
		final Claims claims = extractAllClaims(token);
		return claimResolver.apply(claims);
	}
	
	private Claims extractAllClaims(String token) {
		return Jwts.parser().setSigningKey(getKey()).build().parseClaimsJws(token).getBody();
	}
	
	public boolean validateToken(String token, UserDetails userDetails) {
		final String userName = extractUserName(token);
		return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
	}
	
	
	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	private Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

}
