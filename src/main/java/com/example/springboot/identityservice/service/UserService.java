package com.example.springboot.identityservice.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import com.example.springboot.identityservice.dto.request.UserCreationRequest;
import com.example.springboot.identityservice.entity.User;
import com.example.springboot.identityservice.repository.UserRepository;

@Service 
public class UserService {
    @Autowired 
    private UserRepository userRepository;

    public User createUser(UserCreationRequest request){
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(request.getPassword());
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setDob(request.getDob());
       return userRepository.save(newUser);
    }

    public User getUserById(String userId) {
        User user = userRepository.findById(userId).orElseThrow(()-> new RuntimeException("User does not exist"));
        return user;
    }

    public List<User> getAllUsers() {
        
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'getAllUsers'");
        return userRepository.findAll();
    }

}
