package com.cocina_capital.ms_promocion.controller;

import com.cocina_capital.ms_promocion.dto.*;
import com.cocina_capital.ms_promocion.service.PromocionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/promociones")
public class PromocionController {
    private final PromocionService service;

    public PromocionController(PromocionService service) {
        this.service = service;
    }

    @GetMapping
    public List<PromocionResponse> listar() {
        return service.listar(null);
    }

    @GetMapping("/activas")
    public List<PromocionResponse> activas() {
        return service.listar(true);
    }

    @GetMapping("/inactivas")
    public List<PromocionResponse> inactivas() {
        return service.listar(false);
    }

    @GetMapping("/{id}")
    public PromocionResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PromocionResponse crear(@Valid @RequestBody PromocionRequest r) {
        return service.crear(r);
    }

    @PutMapping("/{id}")
    public PromocionResponse actualizar(@PathVariable Long id, @Valid @RequestBody PromocionRequest r) {
        return service.actualizar(id, r);
    }

    @PatchMapping("/{id}/estado")
    public PromocionResponse estado(@PathVariable Long id, @RequestParam boolean habilitada) {
        return service.habilitar(id, habilitada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
