package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.LoginRequest;

public interface AuthService {

    String login(LoginRequest request);

}