package com.cocinacapital.usuarios.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "preferencia",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_usuario_tipo_preferencia",
                        columnNames = {"usuario_id", "tipo_preferencia"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Preferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_preferencia", nullable = false)
    private TipoPreferencia tipoPreferencia;

    @Convert(converter = SubtipoPreferenciaConverter.class)
    @Column(name = "subtipos", columnDefinition = "TEXT")
    private List<SubtipoPreferencia> subtipoPreferencias = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}