package com.cocina_capital.ms_promocion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TicketRequest(

    @NotNull
    @Positive
    Long promocionId

) {}