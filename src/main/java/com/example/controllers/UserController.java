package com.example.controllers;

import com.example.dto.auth.LogInDto;
import com.example.dto.auth.RegisterDto;
import com.example.dto.auth.TokenDto;
import com.example.services.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody RegisterDto registerDto) {
        authenticationService.register(registerDto);
        return new ResponseEntity(HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public TokenDto login(@RequestBody LogInDto loginDto) {
        var token = authenticationService.loginIn(loginDto);
        return new TokenDto(token);
    }

}
