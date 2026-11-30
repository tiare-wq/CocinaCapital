package com.cocina_capital.ms_productos.dto;

import com.cocina_capital.ms_productos.entity.*;
import java.math.BigDecimal;

public record ProductoResponse(Long id, String nombre, String descr, Long localId, BigDecimal precio,
        Categoria categoria, String subtipo, boolean disponible) {
    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescr(), p.getLocalId(), p.getPrecio(),
                p.getCategoria(), p.getSubtipo(), p.isDisponible());
    }
}
