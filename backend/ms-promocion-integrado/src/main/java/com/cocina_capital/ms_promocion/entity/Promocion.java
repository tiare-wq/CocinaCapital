package com.cocina_capital.ms_promocion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "promociones")
@Getter
@Setter
@NoArgsConstructor
public class Promocion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long localId;
    @ElementCollection
    @CollectionTable(name = "promocion_productos", joinColumns = @JoinColumn(name = "promocion_id"))
    @Column(name = "producto_id", nullable = false)
    private List<Long> productoIds;
    @Column(nullable = false)
    private String titulo;
    @Column(nullable = false, length = 2000)
    private String descripcion;
    @Column(nullable = false)
    private Integer descuento;
    private String imagen;
    @Column(nullable = false)
    private LocalDateTime fechaInicio;
    @Column(nullable = false)
    private LocalDateTime fechaTermino;
    @Column(nullable = false)
    private boolean habilitada = true;
}
