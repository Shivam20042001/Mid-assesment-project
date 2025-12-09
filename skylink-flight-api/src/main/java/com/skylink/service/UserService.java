package com.skylink.service;

import com.skylink.dto.UserRegistrationRequest;
import com.skylink.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(UserRegistrationRequest request);

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UserRegistrationRequest request);
}
