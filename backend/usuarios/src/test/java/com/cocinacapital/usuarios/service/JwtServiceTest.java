
package com.cocinacapital.usuarios.service;

import com.cocinacapital.usuarios.entity.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService service;

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    @BeforeEach
    void setUp() {
        service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", SECRET);
    }

    @Test
    void generarToken_yExtraerId() {
        String token = service.generarToken(42L);

        assertNotNull(token);
        assertEquals("42", service.extractId(token));
    }

    @Test
    void validateToken_usuarioCoincide() {
        String token = service.generarToken(1L);

        Usuario usuario = new Usuario();
        usuario.setUsuarioID(1L);
        usuario.setEmail("ana@outlook.com");

        assertTrue(service.validateToken(token, usuario));
    }

    @Test
    void validateToken_idNoCoincide() {
        String token = service.generarToken(1L);

        Usuario usuario = new Usuario();
        usuario.setUsuarioID(2L);
        usuario.setEmail("ana@outlook.com");

        assertFalse(service.validateToken(token, usuario));
    }

    @Test
    void validateToken_userDetailsNoEsUsuario() {
        String token = service.generarToken(1L);

        UserDetails userDetails = User.withUsername("ana@outlook.com")
                .password("hash")
                .authorities("USER")
                .build();

        assertFalse(service.validateToken(token, userDetails));
    }

    @Test
    void extractId_firmaInvalida() {
        String token = service.generarToken(1L);

        JwtService other = new JwtService();

        String anotherSecret = Base64.getEncoder()
                .encodeToString("abcdef0123456789abcdef0123456789".getBytes());

        ReflectionTestUtils.setField(other, "secretKey", anotherSecret);

        assertThrows(
                JwtException.class,
                () -> other.extractId(token)
        );
    }
}