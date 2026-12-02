package com.cocina_capital.ms_promocion.repository;

import com.cocina_capital.ms_promocion.entity.Ticket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUsuarioIdOrderByFechaCanjeDesc(
            Long usuarioId
    );

    boolean existsByUsuarioIdAndPromocionId(
            Long usuarioId,
            Long promocionId
    );

    Optional<Ticket> findByCodigoQr(String codigoQr);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.codigoQr = :codigoQr")
    Optional<Ticket> buscarParaValidar(
            @Param("codigoQr") String codigoQr
    );
}