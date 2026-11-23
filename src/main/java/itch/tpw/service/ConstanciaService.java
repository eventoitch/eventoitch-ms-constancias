package itch.tpw.service;

import java.util.List;
import itch.tpw.dto.ConstanciaDto;

public interface ConstanciaService {

    //generar una constancia (o reactivarla si estaba revocada)
    ConstanciaDto createConstancia(ConstanciaDto constanciaDto);

    //buscar constancia por id
    ConstanciaDto getConstanciaById(Long id);

    //listar constancias vigentes
    List<ConstanciaDto> getAllConstancias();

    //verificar una constancia por su folio
    ConstanciaDto getConstanciaByFolio(String folio);

    //listar constancias de un estudiante
    List<ConstanciaDto> getConstanciasByEstudiante(Long estudianteId);

    //listar constancias de un evento
    List<ConstanciaDto> getConstanciasByEvento(Long eventoId);

    //revocar constancia (borrado logico)
    void deleteConstancia(Long id);
}