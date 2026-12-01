package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.AuthResponse;
import com.cocinacapital.usuarios.service.JwtService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.dto.UsuarioLogin;
import com.cocinacapital.usuarios.service.UsuarioService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor 
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody UsuarioLogin request) {
        UsuarioDto usuario = usuarioService.login(request.getEmail(), request.getPassword());
        String token = jwtService.generarToken(usuario.getUsuarioID());
        AuthResponse result = new AuthResponse(usuario, token);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody UsuarioDto request) {
        UsuarioDto usuario = usuarioService.crearUsuario(request);
        String token = jwtService.generarToken(usuario.getUsuarioID());
        AuthResponse result = new AuthResponse(usuario, token);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
}
