package com.cocina_capital.ms_productos.service;

import com.cocina_capital.ms_productos.entity.*;
import com.cocina_capital.ms_productos.dto.*;
import com.cocina_capital.ms_productos.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    private static final Map<Categoria, Set<String>> TIPOS = Map.of(
            Categoria.ENTRADA, Set.of("ENSALADA", "SOPA", "CREMA", "SOPA_FRIA", "PATE", "APERTIVO_LIGERO"),
            Categoria.PLATO_PRINCIPAL, Set.of("CARNE", "AVE", "PESCADO_MARISCO", "PASTA", "ARROZ"),
            Categoria.GUARNICION, Set.of("ARROZ", "PAPAS", "VERDURAS"),
            Categoria.POSTRE, Set.of("DULCES", "TARTA", "HELADO", "REPOSTERIA"),
            Categoria.BEBIDA, Set.of("AGUA", "JUGO", "GASEOSA", "COCTEL", "CARTA_VINO"));

    private void validar(ProductoRequest d) {
        if (!TIPOS.get(d.categoria()).contains(d.subtipo()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subtipo incompatible con categoria");
    }

    private Producto buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long localId, Categoria categoria, Boolean disponible) {
        return repo.findAll().stream().filter(p -> localId == null || localId.equals(p.getLocalId()))
                .filter(p -> categoria == null || categoria == p.getCategoria())
                .filter(p -> disponible == null || disponible == p.isDisponible()).map(ProductoResponse::de).toList();
    }

    public ProductoResponse crear(ProductoRequest d) {
        validar(d);
        return ProductoResponse.de(
                repo.save(new Producto(d.nombre(), d.descr(), d.localId(), d.precio(), d.categoria(), d.subtipo())));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest d) {
        validar(d);
        Producto p = buscar(id);
        p.actualizar(d.nombre(), d.descr(), d.localId(), d.precio(), d.categoria(), d.subtipo());
        return ProductoResponse.de(p);
    }

    public ProductoResponse estado(Long id, boolean disponible) {
        Producto p = buscar(id);
        p.setDisponible(disponible);
        return ProductoResponse.de(p);
    }

    public void eliminar(Long id) {
        estado(id, false);
    }
}
