package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.AuthResponse;
import com.cocinacapital.usuarios.dto.UsuarioDto;
import com.cocinacapital.usuarios.dto.UsuarioLogin;
import com.cocinacapital.usuarios.service.JwtService;
import com.cocinacapital.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock UsuarioService usuarioService;
    @Mock JwtService jwtService;
    @InjectMocks
    AuthController authController;

    @Test
    void login_debeResponder200ConUsuarioYToken() {
        UsuarioLogin request = new UsuarioLogin("ana@outlook.com", "password123");
        UsuarioDto usuario = new UsuarioDto();
        usuario.setUsuarioID(1L);
        usuario.setEmail("ana@outlook.com");

        Mockito.when(usuarioService.login("ana@outlook.com", "password123")).thenReturn(usuario);
        Mockito.when(jwtService.generarToken(1L)).thenReturn("jwt-test");

        ResponseEntity<AuthResponse> response = authController.login(request);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
        Assertions.assertSame(usuario, response.getBody().getUsuarioDto());
        Assertions.assertEquals("jwt-test", response.getBody().getToken());
        Mockito.verify(jwtService).generarToken(1L);
    }

    @Test
    void register_debeResponder201ConUsuarioYToken() {
        UsuarioDto request = new UsuarioDto();
        request.setEmail("ana@outlook.com");
        UsuarioDto creado = new UsuarioDto();
        creado.setUsuarioID(1L);
        creado.setEmail("ana@outlook.com");

        Mockito.when(usuarioService.crearUsuario(request)).thenReturn(creado);
        Mockito.when(jwtService.generarToken(1L)).thenReturn("jwt-test");

        ResponseEntity<AuthResponse> response = authController.register(request);

        Assertions.assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Assertions.assertNotNull(response.getBody());
        Assertions.assertSame(creado, response.getBody().getUsuarioDto());
        Assertions.assertEquals("jwt-test", response.getBody().getToken());
    }
}
