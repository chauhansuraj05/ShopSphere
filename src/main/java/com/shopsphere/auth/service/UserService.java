package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.RegisterRequest;
import com.shopsphere.auth.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);
}