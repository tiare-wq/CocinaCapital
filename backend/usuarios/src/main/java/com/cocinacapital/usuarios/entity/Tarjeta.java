package com.cocinacapital.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
@NoArgsConstructor
@Setter

@Entity
@Table(name = "tarjeta")
public class Tarjeta {

    @Id
    private Long id;

    @Column(name = "nro_tarjeta", nullable = false, unique = true)
    private Long nroTarjeta;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(nullable = false)
    private Boolean prioritaria;
}
