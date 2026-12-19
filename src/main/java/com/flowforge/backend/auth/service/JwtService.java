package com.flowforge.backend.auth.service;

import com.flowforge.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    // Access-token lifetime in seconds.
    @Value("${app.jwt.expiration}")
    private long expirationSeconds;

    public String generateToken(User user) {

        Instant now = Instant.now();

        // Define the information stored inside the JWT.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("flow-forge")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("name", user.getName())
                .build();

        // Specify the signing algorithm.
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // Encode and cryptographically sign the JWT.
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
