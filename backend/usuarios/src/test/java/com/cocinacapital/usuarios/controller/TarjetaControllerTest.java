/* 
package com.cocinacapital.usuarios.controller;

import com.cocinacapital.usuarios.dto.TarjetaDto;
import com.cocinacapital.usuarios.service.TarjetaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;

@WebMvcTest(TarjetaController.class)
class TarjetaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarjetaService tarjetaService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private Jwt jwtToken;

    @BeforeEach
        void setUp() {
        Instant now = Instant.now();

        jwtToken = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("15")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        }

    // AGREGAR TARJETA

    @Test
    void agregarTarjeta_deberiaRetornarCreated() throws Exception {

        Long id = 15L;

        String request = """
                {
                    "nroTarjeta": 1234567890123456,
                    "fechaVencimiento": "2030-12-31",
                    "prioritaria": true
                }
                """;

        when(tarjetaService.agregarTarjeta(
                any(TarjetaDto.class), eq(id)))
                .thenReturn(null);

        mockMvc.perform(post("/api/v1/tarjeta")
                        .with(jwt().jwt(jwtToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        verify(tarjetaService).agregarTarjeta(
                any(TarjetaDto.class), eq(id));
    }

    @Test
    void agregarTarjeta_deberiaObtenerIdDesdeJwt() throws Exception {

        Long id = 15L;

        String request = """
                {
                    "nroTarjeta": 1234567890123456,
                    "fechaVencimiento": "2030-12-31",
                    "prioritaria": true
                }
                """;

        when(tarjetaService.agregarTarjeta(
                any(TarjetaDto.class), eq(id)))
                .thenReturn(null);

        mockMvc.perform(post("/api/v1/tarjeta")
                        .with(jwt().jwt(jwtToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        verify(tarjetaService).agregarTarjeta(
                any(TarjetaDto.class), eq(id));
    }

    // ELIMINAR TARJETA

    @Test
    void eliminarTarjeta_deberiaRetornarOk() throws Exception {

        Long id = 15L;
        String nroTarjeta = "1234567890123456";

        when(tarjetaService.eliminarTarjeta(nroTarjeta, id))
                .thenReturn(null);

        mockMvc.perform(delete(
                        "/api/v1/tarjeta/{nroTarjeta}", nroTarjeta)
                        .with(jwt().jwt(jwtToken)))
                .andExpect(status().isOk());

        verify(tarjetaService).eliminarTarjeta(nroTarjeta, id);
    }

    @Test
    void eliminarTarjeta_deberiaObtenerIdDesdeJwt() throws Exception {

        Long id = 15L;
        String nroTarjeta = "9876543210987654";

        when(tarjetaService.eliminarTarjeta(nroTarjeta, id))
                .thenReturn(null);

        mockMvc.perform(delete(
                        "/api/v1/tarjeta/{nroTarjeta}", nroTarjeta)
                        .with(jwt().jwt(jwtToken)))
                .andExpect(status().isOk());

        verify(tarjetaService).eliminarTarjeta(nroTarjeta, id);
    }
}
 */