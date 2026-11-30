package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.EmailDto;
import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.service.UsuarioService;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<UsuarioDto> obtenerUsuarioPorEmail(@Valid @RequestBody EmailDto email) {
        UsuarioDto result = usuarioService.obtenerUsuarioByEmail(email.getEmail());
        return ResponseEntity.ok(result);
    }

    @PutMapping("/update")
    public ResponseEntity<UsuarioDto> actualizarUsuario(
            @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody UsuarioDto dto) {
        Long id = Long.parseLong(token.getSubject());
        UsuarioDto result = usuarioService.actualizarUsuario(id, dto);
        return ResponseEntity.ok(result);
    }

}
