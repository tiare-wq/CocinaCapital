package com.cocina_capital.ms_promocion.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

public record PromocionResponse(
    Long id,
    Long localId,
    List<Long> productoIds,
    String titulo,
    String descripcion,
    Integer descuento,
    String imagen,
    LocalDateTime fechaInicio,
    LocalDateTime fechaTermino,
    boolean habilitada,
    boolean activa,
    BigDecimal precioOriginal,
    BigDecimal precioFinal
) {}