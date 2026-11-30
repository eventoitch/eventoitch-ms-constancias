package itch.tpw.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import itch.tpw.entity.ConfiguracionConstancia;

public interface ConfiguracionConstanciaRepository extends JpaRepository<ConfiguracionConstancia, Long> {

    Optional<ConfiguracionConstancia> findByEventoId(Long eventoId);
}
