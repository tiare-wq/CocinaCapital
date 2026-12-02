package com.cocina_capital.ms_promocion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ValidarTicketRequest(

    @NotBlank
    @Size(max = 100)
    String codigoQr

) {}