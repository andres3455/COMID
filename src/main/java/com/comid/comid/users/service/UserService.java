package com.comid.comid.users.service;

import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;


public interface UserService {

    UserResponse registerUser(UserRegistrationRequest request);

    UserResponse findById(Long userId);

}
