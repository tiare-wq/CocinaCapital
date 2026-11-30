package com.cocinacapital.usuarios.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TarjetaDto {

    @NotNull(message = "El número de tarjeta es obligatorio")
    @Pattern(
        regexp = "\\d{15,19}",
        message = "El número de tarjeta debe contener entre 15 y 19 dígitos"
    )
    private String nroTarjeta;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    @Future(message = "La tarjeta debe tener una fecha de vencimiento futura")
    private LocalDate fechaVencimiento;

    @NotNull(message = "Debe indicar si la tarjeta es prioritaria")
    private Boolean prioritaria;
}
