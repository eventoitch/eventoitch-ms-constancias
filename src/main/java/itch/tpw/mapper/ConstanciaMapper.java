package itch.tpw.mapper;

import itch.tpw.dto.ConstanciaDto;
import itch.tpw.entity.Constancia;

public class ConstanciaMapper {

    public static ConstanciaDto maptoConstanciaDto(Constancia c) {
        return new ConstanciaDto(c.getId(), c.getEstudianteId(), c.getEventoId(),
                c.getFolioUnico(), c.getFechaEmision(), c.getUrlDocumentoPDF(),
                c.getPlantillaUsada(), c.getPorcentajeAsistencia(), c.getEstatus());
    }

    public static Constancia maptoConstancia(ConstanciaDto dto) {
        Constancia c = new Constancia();
        c.setId(dto.getId());
        c.setEstudianteId(dto.getEstudianteId());
        c.setEventoId(dto.getEventoId());
        c.setFolioUnico(dto.getFolioUnico());
        c.setFechaEmision(dto.getFechaEmision());
        c.setUrlDocumentoPDF(dto.getUrlDocumentoPDF());
        c.setPlantillaUsada(dto.getPlantillaUsada());
        c.setPorcentajeAsistencia(dto.getPorcentajeAsistencia());
        c.setEstatus(dto.getEstatus());
        return c;
    }
}