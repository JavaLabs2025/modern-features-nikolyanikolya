package com.example.services;

import com.example.dto.auth.LogInDto;
import com.example.dto.auth.RegisterDto;
import com.example.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public void register(RegisterDto request) {

        var user = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password())
        );

        userService.create(user);
    }

    public String loginIn(LogInDto request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        ));

        var user = userService
                .userDetailsService()
                .loadUserByUsername(request.username());

        return jwtService.generateToken(user);
    }
}
