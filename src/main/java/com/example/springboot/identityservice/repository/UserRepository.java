package com.example.springboot.identityservice.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.springboot.identityservice.entity.User;

/**
 * UserRepository
 */
@Repository 
public interface UserRepository extends JpaRepository<User, String> {


    
} 
