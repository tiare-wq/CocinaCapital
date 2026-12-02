package com.cocina_capital.ms_promocion.service;

import com.cocina_capital.ms_promocion.dto.*;
import com.cocina_capital.ms_promocion.entity.Ticket;
import com.cocina_capital.ms_promocion.repository.TicketRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository repository;
    private final PromocionService promocionService;

    private final SecureRandom random = new SecureRandom();

    public TicketService(
            TicketRepository repository,
            PromocionService promocionService) {

        this.repository = repository;
        this.promocionService = promocionService;
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(
                ZoneId.of("America/Santiago"));
    }

    private String generarCodigoQr() {

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        return "COCINACAPITAL:TICKET:"
                + Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(bytes);
    }

    private TicketResponse respuesta(Ticket ticket) {

        return new TicketResponse(
                ticket.getId(),
                ticket.getUsuarioId(),
                ticket.getPromocionId(),
                ticket.getCodigoQr(),
                ticket.getFechaCanje(),
                ticket.getFechaValidacion(),
                ticket.isUtilizado()
        );
    }

    @Transactional
    public TicketResponse canjear(
            Long usuarioId,
            Long promocionId) {

        if (repository.existsByUsuarioIdAndPromocionId(
                usuarioId, promocionId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya tienes un ticket para esta promoción"
            );
        }

        var promocion = promocionService.obtener(promocionId);

        if (!promocion.activa()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La promoción no está activa"
            );
        }

        Ticket ticket = new Ticket();

        ticket.setUsuarioId(usuarioId);
        ticket.setPromocionId(promocionId);
        ticket.setCodigoQr(generarCodigoQr());
        ticket.setFechaCanje(ahora());
        ticket.setUtilizado(false);

        try {

            return respuesta(repository.saveAndFlush(ticket));

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se pudo registrar el ticket",
                    e
            );
        }
    }

    public List<TicketResponse> obtenerMisTickets(
            Long usuarioId) {

        return repository
                .findByUsuarioIdOrderByFechaCanjeDesc(usuarioId)
                .stream()
                .map(this::respuesta)
                .toList();
    }

    @Transactional
    public TicketResponse validar(String codigoQr) {

        Ticket ticket = repository
                .buscarParaValidar(codigoQr.trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ticket inexistente"
                        )
                );

        if (ticket.isUtilizado()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El ticket ya fue utilizado"
            );
        }

        var promocion = promocionService.obtener(
                ticket.getPromocionId()
        );

        if (!promocion.activa()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La promoción ya no está activa"
            );
        }

        ticket.setUtilizado(true);
        ticket.setFechaValidacion(ahora());

        return respuesta(repository.save(ticket));
    }
}