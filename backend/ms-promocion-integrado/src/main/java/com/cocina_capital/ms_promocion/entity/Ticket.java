package com.cocina_capital.ms_promocion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "tickets",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_ticket_usuario_promocion",
            columnNames = {"usuario_id", "promocion_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "promocion_id", nullable = false)
    private Long promocionId;

    @Column(
        name = "codigo_qr",
        nullable = false,
        unique = true,
        length = 100
    )
    private String codigoQr;

    @Column(nullable = false)
    private LocalDateTime fechaCanje;

    private LocalDateTime fechaValidacion;

    @Column(nullable = false)
    private boolean utilizado = false;
}