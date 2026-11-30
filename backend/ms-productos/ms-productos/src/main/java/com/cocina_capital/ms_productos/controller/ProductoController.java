package com.cocina_capital.ms_productos.controller;

import com.cocina_capital.ms_productos.dto.*;
import com.cocina_capital.ms_productos.entity.Categoria;
import com.cocina_capital.ms_productos.service.ProductoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/productos")

public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) Long localId,
            @RequestParam(required = false) Categoria categoria, @RequestParam(required = false) Boolean disponible) {
        return service.listar(localId, categoria, disponible);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest d) {
        return service.crear(d);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest d) {
        return service.actualizar(id, d);
    }

    public record EstadoRequest(@NotNull Boolean disponible) {
    }

    @PatchMapping("/{id}/estado")
    public ProductoResponse estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest d) {
        return service.estado(id, d.disponible());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
