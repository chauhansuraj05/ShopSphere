
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.LoginRequest;
import com.shopsphere.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
