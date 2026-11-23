package itch.tpw.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import itch.tpw.entity.PlantillaConstancia;

@Component
public class PlantillaUsada {

    //decide la plantilla segun el tipo de usuario de ms-usuarios
    public PlantillaConstancia tipoPlantilla(String tipoUsuario) {
        if (tipoUsuario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario no tiene tipo asignado");
        }
        return switch (tipoUsuario.toUpperCase()) {
            case "ESTUDIANTE" -> PlantillaConstancia.PARTICIPACION;
            case "DOCENTE", "INVITADO" -> PlantillaConstancia.PONENTE;
            case "ORGANIZADOR" -> PlantillaConstancia.RECONOCIMIENTO;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se emiten constancias para usuarios de tipo " + tipoUsuario);
        };
    }
}