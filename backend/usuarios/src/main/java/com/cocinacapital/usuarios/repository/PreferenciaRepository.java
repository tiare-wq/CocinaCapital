package com.cocinacapital.usuarios.repository;

import com.cocinacapital.usuarios.entity.Preferencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenciaRepository extends JpaRepository<Preferencia, Long> {
}
