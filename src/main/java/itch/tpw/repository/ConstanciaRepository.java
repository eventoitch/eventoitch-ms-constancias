package itch.tpw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tpw.entity.Constancia;

public interface ConstanciaRepository extends JpaRepository<Constancia, Long> {

    Optional<Constancia> findByIdAndEstatus(Long id, Integer estatus);

    List<Constancia> findByEstatusOrderByFechaEmisionDesc(Integer estatus);

    Optional<Constancia> findByEventoIdAndEstudianteId(Long eventoId, Long estudianteId);

    Optional<Constancia> findByFolioUnicoAndEstatus(String folioUnico, Integer estatus);

    List<Constancia> findByEstudianteIdAndEstatus(Long estudianteId, Integer estatus);

    List<Constancia> findByEventoIdAndEstatus(Long eventoId, Integer estatus);
}