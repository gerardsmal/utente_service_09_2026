package com.betacom.ut.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import com.betacom.ut.exceptions.AcademyException;
import com.betacom.ut.models.Utente;

import lombok.RequiredArgsConstructor;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder refreshJwtDecoder;

    @Value("${jwt.expiration-minutes:60}")
    private long expirationMinutes;
    
    @Value("${jwt.refresh-expiration-days}")
    private long refreshExpirationDays;
    
    public JwtService(
            JwtEncoder jwtEncoder,
            @Qualifier("refreshJwtDecoder")    // abbiamo due jwtEncoder per selezionare quello giusto
            JwtDecoder refreshJwtDecoder) {

        this.jwtEncoder = jwtEncoder;
        this.refreshJwtDecoder = refreshJwtDecoder;
    }
    /*
     * payload JWT
     * {
     *  "iss": "utente-service",   Servizio che ha emesso il token
     *  "sub": "testuser",         Username dell'utente
     *  "iat": 1793800000,         Data e ora di emissione
     *  "exp": 1793803600,         Data e ora di scadenza
     *  "userId": 1,               identificativo dell'utente
     *  "role": "USER"             Ruolo USER oppure ADMIN
     *  "type": "access"
     * }
     */
    public String generateToken(Utente utente) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("utente-service")
                .issuedAt(now)
                .expiresAt(now.plus(
                        expirationMinutes,
                        ChronoUnit.MINUTES))
                .subject(utente.getUserName())
                .claim("userId", utente.getId())
                .claim("role", utente.getRole().name())
                .claim("type", "access")     // per fare la differenza fra access token e refresh token
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
    
    public String generateRefreshToken(Utente utente) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("utente-service")
                .issuedAt(now)
                .expiresAt(now.plus(
                        refreshExpirationDays,
                        ChronoUnit.DAYS))
                .subject(utente.getUserName())
                .claim("type", "refresh")
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
    /*
     * Verifica della firma RSA
	 * Verifica della scadenza (exp)
	 * Verifica dell'issuer (utente-service)
	 * Verifica del claim type = refresh
     */
    public String validateRefreshToken(String token) {
        try {
            Jwt jwt = refreshJwtDecoder.decode(token);
            return jwt.getSubject();
        } catch (JwtException e) {
            throw new AcademyException("refresh_token_invalid");
        }
    }
}