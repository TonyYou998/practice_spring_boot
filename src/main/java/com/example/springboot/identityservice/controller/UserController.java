package com.example.springboot.identityservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



import com.example.springboot.identityservice.dto.request.UserCreationRequest;
import com.example.springboot.identityservice.entity.User;
import com.example.springboot.identityservice.service.UserService;

@RestController 
@RequestMapping("/users")
public class UserController {
    @Autowired 
    private UserService userService;

    @PostMapping
    public User createUser(@RequestBody UserCreationRequest request){
       User user =  userService.createUser(request);
        return  user;
    }

    @GetMapping("/{userId}")
    public User getUser(@PathVariable String userId){
        User user = userService.getUserById(userId);
        return user;
    }
    @GetMapping()
    public List<User> getUsers(){
        return  userService.getAllUsers();
    }
}
