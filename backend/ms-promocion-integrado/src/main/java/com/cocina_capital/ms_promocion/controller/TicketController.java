package com.cocina_capital.ms_promocion.controller;

import com.cocina_capital.ms_promocion.dto.*;
import com.cocina_capital.ms_promocion.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    private Long obtenerUsuarioId(Jwt jwt) {

        if (jwt == null || jwt.getSubject() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado"
            );
        }

        try {

            Long usuarioId = Long.valueOf(jwt.getSubject());

            if (usuarioId <= 0) {
                throw new NumberFormatException();
            }

            return usuarioId;

        } catch (NumberFormatException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ID de usuario inválido"
            );
        }
    }

    @PostMapping("/canjear")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse canjear(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TicketRequest request) {

        return service.canjear(
                obtenerUsuarioId(jwt),
                request.promocionId()
        );
    }

    @GetMapping("/mis-tickets")
    public List<TicketResponse> misTickets(
            @AuthenticationPrincipal Jwt jwt) {

        return service.obtenerMisTickets(
                obtenerUsuarioId(jwt)
        );
    }

    @PostMapping("/validar")
    public TicketResponse validar(
            @Valid @RequestBody ValidarTicketRequest request) {

        return service.validar(request.codigoQr());
    }
}