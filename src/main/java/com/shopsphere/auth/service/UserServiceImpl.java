package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.RegisterRequest;
import com.shopsphere.auth.dto.UserResponse;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.exception.DuplicateEmailException;
import com.shopsphere.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /*
    RegisterRequest
       ↓
Check email
       ↓
Create User
       ↓
Hash password using BCrypt
       ↓
Set role = USER
       ↓
Save User
       ↓
Convert User to UserResponse
       ↓
Return response

     */

    @Override
    public UserResponse registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();//user
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));//Hash password using BCrypt
        user.setRole("USER");

        user = userRepository.save(user);//Save User

        UserResponse response = new UserResponse();//Convert User to UserResponse

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());

        return response;//Return response
    }
}