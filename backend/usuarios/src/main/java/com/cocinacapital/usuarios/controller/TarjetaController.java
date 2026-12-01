package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.TarjetaDto;
import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.entity.Usuario;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.cocinacapital.usuarios.service.TarjetaService;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/tarjeta")
@RequiredArgsConstructor
public class TarjetaController {

    private final TarjetaService tarjetaService;

    @PostMapping
    public ResponseEntity<UsuarioDto> agregarTarjeta(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody TarjetaDto request) {
        Long id = usuario.getUsuarioID();
        UsuarioDto result = tarjetaService.agregarTarjeta(request, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @DeleteMapping("/{nroTarjeta}")
    public ResponseEntity<UsuarioDto> eliminarTarjeta(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable String nroTarjeta) {
        Long id = usuario.getUsuarioID();
        UsuarioDto result = tarjetaService.eliminarTarjeta(nroTarjeta, id);
        return ResponseEntity.ok(result);
    }

}
