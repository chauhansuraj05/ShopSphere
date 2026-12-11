
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.RegisterRequest;
import com.shopsphere.auth.dto.UserResponse;
import com.shopsphere.auth.dto.ChangePasswordRequest;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    UserResponse getCurrentUser(String email);
}
