package com.comid.comid.users.service;

import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;
import java.util.UUID;
import com.comid.comid.users.dto.UserProfileCreationRequest;
import com.comid.comid.users.dto.UserProfileUpdateRequest;

import com.comid.comid.roles.dto.RoleResponse;
import java.util.List;
public interface UserService {

    UserResponse registerUser(UserRegistrationRequest request);

    UserResponse findById(Long userId);

    UserResponse findByAuthUserId(UUID authUserId);
    
    UserResponse createProfileForAuthenticatedUser(UUID authUserId, String email, UserProfileCreationRequest request);

    List <RoleResponse> findRolesByAuthUserId(UUID authuserId);

    UserResponse updateAuthenticatedUserProfile(UUID authUserId, UserProfileUpdateRequest request);
}
