package com.cocinacapital.usuarios.repository;

import com.cocinacapital.usuarios.entity.Tarjeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TarjetaRepository extends JpaRepository<Tarjeta, Long> {

    Optional<Tarjeta> findByNroTarjeta(String nroTarjeta);
}
