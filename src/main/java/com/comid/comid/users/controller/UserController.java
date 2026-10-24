package com.comid.comid.users.controller;

import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;
import com.comid.comid.users.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping ("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request
    ) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping ("/{id}")
    public ResponseEntity<UserResponse> findById(
        @PathVariable Long id
    ){
        return ResponseEntity.ok(userService.findById(id));
    }
    
}
