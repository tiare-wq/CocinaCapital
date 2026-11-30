package com.cocina_capital.ms_promocion.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.math.BigDecimal;

@FeignClient(name = "ms-productos", url = "${productos.url}")
public interface ProductoClient {
    @GetMapping("/api/productos/{id}")
    ProductoDto obtener(@PathVariable("id") Long id);

    record ProductoDto(Long id, String nombre, Long localId, BigDecimal precio, Boolean disponible) {
    }
}
