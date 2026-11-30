package com.cocina_capital.ms_productos.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false, length = 2000)
    private String descr;
    @Column(nullable = false)
    private Long localId;
    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal precio;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;
    @Column(nullable = false)
    private String subtipo;
    @Column(nullable = false)
    private boolean disponible = true;

    protected Producto() {
    }

    public Producto(String nombre, String descr, Long localId, BigDecimal precio, Categoria categoria, String subtipo) {
        actualizar(nombre, descr, localId, precio, categoria, subtipo);
    }

    public void actualizar(String nombre, String descr, Long localId, BigDecimal precio, Categoria categoria,
            String subtipo) {
        this.nombre = nombre;
        this.descr = descr;
        this.localId = localId;
        this.precio = precio;
        this.categoria = categoria;
        this.subtipo = subtipo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescr() {
        return descr;
    }

    public Long getLocalId() {
        return localId;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getSubtipo() {
        return subtipo;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
