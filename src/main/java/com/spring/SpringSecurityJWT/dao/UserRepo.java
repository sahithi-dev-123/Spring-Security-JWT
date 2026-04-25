package com.spring.SpringSecurityJWT.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.SpringSecurityJWT.model.User;

public interface UserRepo extends JpaRepository<User, Integer>{
	
	User findByUsername(String username);

}
