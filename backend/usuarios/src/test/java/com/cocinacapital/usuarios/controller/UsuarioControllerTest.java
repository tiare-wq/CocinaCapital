package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.EmailDto;
import com.cocinacapital.usuarios.dto.UsuarioDto;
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
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock UsuarioService usuarioService;
    @InjectMocks
    UsuarioController usuarioController;

    @Test
    void obtenerUsuarioPorEmail_debeResponder200() {
        EmailDto request = new EmailDto("ana@outlook.com");
        UsuarioDto esperado = new UsuarioDto();
        esperado.setEmail("ana@outlook.com");
        Mockito.when(usuarioService.obtenerUsuarioByEmail("ana@outlook.com")).thenReturn(esperado);

        ResponseEntity<UsuarioDto> response =
                usuarioController.obtenerUsuarioPorEmail(request);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertSame(esperado, response.getBody());
    }

    @Test
    void actualizarUsuario_debeUsarSubjectDelJwtComoId() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("15")
                .build();
        UsuarioDto request = new UsuarioDto();
        UsuarioDto esperado = new UsuarioDto();
        esperado.setId(15L);

        Mockito.when(usuarioService.actualizarUsuario(15L, request)).thenReturn(esperado);

        ResponseEntity<UsuarioDto> response =
                usuarioController.actualizarUsuario(jwt, request);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertSame(esperado, response.getBody());
        Mockito.verify(usuarioService).actualizarUsuario(15L, request);
    }
}
