package com.betacom.ut.services.implementations;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.betacom.ut.dto.input.LoginReq;
import com.betacom.ut.dto.output.LoginDTO;
import com.betacom.ut.dto.output.LoginResult;
import com.betacom.ut.exceptions.AcademyException;
import com.betacom.ut.models.Utente;
import com.betacom.ut.repositories.IUtenteRepository;
import com.betacom.ut.security.JwtService;
import com.betacom.ut.services.interfaces.IAuthServices;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthImpl implements IAuthServices{

    private final AuthenticationManager authenticationManager;
    private final IUtenteRepository utenteRepository;
    private final JwtService jwtService;

    @Override
    public LoginResult login(LoginReq req) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getUserName(),
                req.getPassword()
            )
        );

        Utente utente = utenteRepository
            .findByUserName(req.getUserName())
            .orElseThrow(() -> new UsernameNotFoundException("user_ntfnd"));
        
        String token = jwtService.generateToken(utente);


        LoginDTO dto = LoginDTO.builder()
        		.id(utente.getId())
        		.role(utente.getRole())
        		.accessToken(token)
        		.build();
        
        String refreshToken = jwtService.generateRefreshToken(utente);
        
        return new LoginResult(dto, refreshToken);

    }

    @Override
    public LoginDTO refresh(String refreshToken) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AcademyException("refresh_token_missing");
        }

        // Validazione del refresh token
        String userName = jwtService.validateRefreshToken(refreshToken);

        // Recupero dell'utente
        Utente utente = utenteRepository
                .findByUserName(userName)
                .orElseThrow(() -> new AcademyException("user_ntfnd"));

        // Generazione del nuovo access token
        String token = jwtService.generateToken(utente);

        return LoginDTO.builder()
                .id(utente.getId())
                .role(utente.getRole())
                .accessToken(token)
                .build();
    }
}
