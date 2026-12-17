package com.comid.comid.users.controller;

import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;
import com.comid.comid.users.service.UserService;
import com.comid.comid.roles.dto.RoleResponse;
import com.comid.comid.users.dto.UserProfileCreationRequest;
import com.comid.comid.users.dto.UserProfileUpdateRequest;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // PROTEGIDO

    @PostMapping("/me/profile")
    public ResponseEntity<UserResponse> createMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserProfileCreationRequest request) {

        // Get authenticated identity from the validated JWT
        UUID authUserId;

        try {
            authUserId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user identifier");
        }

        // Get email from the verified JWT
        String email = jwt.getClaimAsString("email");

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The authenticated account must have an email");
        }

        // Create or retrieve the linked COMID profile
        UserResponse response = userService.createProfileForAuthenticatedUser(
                authUserId,
                email,
                request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(
            @AuthenticationPrincipal Jwt jwt) {

        UUID authUserId;

        try {
            authUserId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user identifier");
        }

        UserResponse response = userService.findByAuthUserId(authUserId);

        return ResponseEntity.ok(response);

    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserProfileUpdateRequest request) {

        UUID authUserId;

        try {
            authUserId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user identifier");
        }

        UserResponse response = userService.updateAuthenticatedUserProfile(
                authUserId,
                request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me/roles")
    public ResponseEntity<List<RoleResponse>> getMyRoles(
            @AuthenticationPrincipal Jwt jwt) {

        UUID authUserId;

        try {
            authUserId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user identifier");
        }

        List<RoleResponse> roles = userService.findRolesByAuthUserId(authUserId);

        return ResponseEntity.ok(roles);
    }
}
