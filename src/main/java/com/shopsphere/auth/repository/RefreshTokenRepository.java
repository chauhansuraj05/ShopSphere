
package com.shopsphere.auth.repository;

import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.entity.User;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByUser(User user);
    List<RefreshToken> findAllByFamilyId(UUID familyId);
}
