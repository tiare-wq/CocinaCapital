package com.cocina_capital.ms_promocion.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.cocina_capital.ms_promocion.entity.Promocion;
import com.cocina_capital.ms_promocion.dto.*;
import com.cocina_capital.ms_promocion.repository.PromocionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;
import com.cocina_capital.ms_promocion.client.ProductoClient;
import feign.FeignException;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class PromocionService {
    private final PromocionRepository repository;
    private final ProductoClient productos;

    public PromocionService(PromocionRepository repository, ProductoClient productos) {
        this.repository = repository;
        this.productos = productos;
    }

    private void validarProductos(Long localId, List<Long> ids) {
        for (Long id : new LinkedHashSet<>(ids)) {
            ProductoClient.ProductoDto producto;
            try {
                producto = productos.obtener(id);
            } catch (FeignException.NotFound e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto inexistente: " + id);
            } catch (FeignException e) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar ms-productos",
                        e);
            }
            if (producto == null || !id.equals(producto.id()) || !localId.equals(producto.localId())
                    || !Boolean.TRUE.equals(producto.disponible()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Producto no disponible o de otro local: " + id);
        }
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(ZoneId.of("America/Santiago"));
    }

    private boolean activa(Promocion p, LocalDateTime ahora) {

        if (!p.isHabilitada()
                || ahora.isBefore(p.getFechaInicio())
                || ahora.isAfter(p.getFechaTermino())) {
            return false;
        }

        try {
            validarProductos(
                    p.getLocalId(),
                    p.getProductoIds());

            return true;

        } catch (ResponseStatusException e) {

            if (e.getStatusCode().value() == 400) {
                return false;
            }

            throw e;
        }
    }

    private PromocionResponse respuesta(
            Promocion p, LocalDateTime ahora) {

        BigDecimal precioOriginal = BigDecimal.ZERO;
        boolean productosDisponibles = true;
        boolean precioCompleto = true;

        for (Long id : p.getProductoIds()) {

            ProductoClient.ProductoDto producto;

            try {
                producto = productos.obtener(id);

            } catch (FeignException.NotFound e) {
                productosDisponibles = false;
                precioCompleto = false;
                continue;

            } catch (FeignException e) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "No se pudo consultar ms-productos", e);
            }

            if (producto == null
                    || !id.equals(producto.id())
                    || !p.getLocalId().equals(producto.localId())) {

                productosDisponibles = false;
                precioCompleto = false;
                continue;
            }

            if (!Boolean.TRUE.equals(producto.disponible())) {
                productosDisponibles = false;
            }

            if (producto.precio() == null) {
                precioCompleto = false;
            } else {
                precioOriginal = precioOriginal.add(
                        producto.precio());
            }
        }

        boolean activa = p.isHabilitada()
                && !ahora.isBefore(p.getFechaInicio())
                && !ahora.isAfter(p.getFechaTermino())
                && productosDisponibles
                && precioCompleto;

        BigDecimal precioFinal = null;

        if (precioCompleto) {
            precioFinal = precioOriginal
                    .multiply(
                            BigDecimal.valueOf(100 - p.getDescuento()))
                    .divide(
                            BigDecimal.valueOf(100),
                            0,
                            RoundingMode.HALF_UP);
        }

        return new PromocionResponse(
                p.getId(),
                p.getLocalId(),
                List.copyOf(p.getProductoIds()),
                p.getTitulo(),
                p.getDescripcion(),
                p.getDescuento(),
                p.getImagen(),
                p.getFechaInicio(),
                p.getFechaTermino(),
                p.isHabilitada(),
                activa,
                precioCompleto ? precioOriginal : null,
                precioFinal);
    }

    private Promocion buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Promoción no encontrada"));
    }

    public List<PromocionResponse> listar(Boolean activa) {
        var ahora = ahora();
        return repository.findAll().stream().map(p -> respuesta(p, ahora))
                .filter(p -> activa == null || p.activa() == activa).toList();
    }

    public PromocionResponse obtener(Long id) {
        return respuesta(buscar(id), ahora());
    }

    private void aplicar(Promocion p, PromocionRequest r) {
        if (r.fechaTermino().isBefore(r.fechaInicio()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha de término anterior al inicio");
        validarProductos(r.localId(), r.productoIds());
        p.setLocalId(r.localId());
        p.setProductoIds(new ArrayList<>(new LinkedHashSet<>(r.productoIds())));
        p.setTitulo(r.titulo());
        p.setDescripcion(r.descripcion());
        p.setDescuento(r.descuento());
        p.setImagen(r.imagen());
        p.setFechaInicio(r.fechaInicio());
        p.setFechaTermino(r.fechaTermino());
    }

    @Transactional
    public PromocionResponse crear(PromocionRequest r) {
        var p = new Promocion();
        aplicar(p, r);
        return respuesta(repository.save(p), ahora());
    }

    @Transactional
    public PromocionResponse actualizar(Long id, PromocionRequest r) {
        var p = buscar(id);
        aplicar(p, r);
        return respuesta(repository.save(p), ahora());
    }

    @Transactional
    public PromocionResponse habilitar(Long id, boolean habilitada) {
        var p = buscar(id);
        if (habilitada)
            validarProductos(p.getLocalId(), p.getProductoIds());
        p.setHabilitada(habilitada);
        return respuesta(repository.save(p), ahora());
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }
}
