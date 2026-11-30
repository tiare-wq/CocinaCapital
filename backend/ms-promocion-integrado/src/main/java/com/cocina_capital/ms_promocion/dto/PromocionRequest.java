package com.cocina_capital.ms_promocion.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record PromocionRequest(@NotNull @Positive Long localId, @NotEmpty List<@NotNull @Positive Long> productoIds,
        @NotBlank @Size(max = 255) String titulo, @NotBlank @Size(max = 2000) String descripcion,
        @NotNull @Min(1) @Max(100) Integer descuento, @Size(max = 255) String imagen,
        @NotNull LocalDateTime fechaInicio, @NotNull LocalDateTime fechaTermino) {
}
