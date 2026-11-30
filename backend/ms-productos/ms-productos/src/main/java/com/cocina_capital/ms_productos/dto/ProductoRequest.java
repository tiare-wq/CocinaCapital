package com.cocina_capital.ms_productos.dto;

import com.cocina_capital.ms_productos.entity.Categoria;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(@NotBlank @Size(max = 255) String nombre, @NotBlank @Size(max = 2000) String descr,
        @NotNull @Positive Long localId,
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax(value = "100000", inclusive = false) @Digits(integer = 5, fraction = 2) BigDecimal precio,
        @NotNull Categoria categoria, @NotBlank String subtipo) {
}
