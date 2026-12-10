
package com.shopsphere.auth.service;

import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenFamilyService {

    private final RefreshTokenRepository refreshTokenRepository;

    // Revokes every refresh token belonging to the same login session
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeFamily(UUID familyId) {

        List<RefreshToken> tokens =
                refreshTokenRepository.findAllByFamilyId(familyId);

        for (RefreshToken token : tokens) {
            token.setRevoked(true);
        }

        refreshTokenRepository.saveAll(tokens);
    }
}
