package com.cocina_capital.ms_promocion.dto;

import java.time.LocalDateTime;

public record TicketResponse(

    Long id,
    Long usuarioId,
    Long promocionId,
    String codigoQr,
    LocalDateTime fechaCanje,
    LocalDateTime fechaValidacion,
    boolean utilizado

) {}