
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.LoginRequest;
import com.shopsphere.auth.dto.LoginResponse;
import com.shopsphere.auth.dto.RefreshTokenRequest;
import com.shopsphere.auth.dto.RefreshTokenResponse;
import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.entity.User;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.auth.exception.RefreshTokenException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;


    @Override
    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        String accessToken = jwtService.generateToken(user.getEmail());

        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer"
        );
    }


    @Override
    @Transactional(noRollbackFor = RefreshTokenException.class)
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {

        RefreshToken oldToken = refreshTokenService.validateRefreshToken(
                request.getRefreshToken()
        );

        User user = oldToken.getUser();

        refreshTokenService.revokeRefreshToken(request.getRefreshToken());

        String newAccessToken = jwtService.generateToken(user.getEmail());

        String newRefreshToken = refreshTokenService.createRefreshToken(
                user,
                oldToken.getFamilyId()
        );

        return new RefreshTokenResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer"
        );
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {

        refreshTokenService.revokeRefreshToken(
                request.getRefreshToken()
        );
    }

}
