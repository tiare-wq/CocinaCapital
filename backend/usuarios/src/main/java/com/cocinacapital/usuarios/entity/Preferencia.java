package com.cocinacapital.usuarios.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Getter
@NoArgsConstructor
@Setter

@Entity
@Table(name = "preferencia")
public class Preferencia {

    @Id
    private Long id;

    // me gustarí que solo los tipos de preferencia n se repítieran por usuario
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPreferencia tipoPreferencia;

    @Column(nullable = false)
    private List<SubtipoPreferencia> listaPreferencias;
}
