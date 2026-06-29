package com.tituladrive.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class OpcionTitulacionService {

    public static final String TESIS_PROFESIONAL = "Tesis Profesional";
    public static final String PROYECTO = "Proyecto";
    public static final String SEMINARIO = "Seminario de Titulación";
    public static final String POSGRADO = "Posgrado";
    public static final String PROMEDIO = "Promedio General Sobresaliente";
    public static final String MEMORIA_EXPERIENCIA = "Memoria de Experiencia Profesional";
    public static final String EGEL = "Examen General para el Egreso de Licenciatura (EGEL)";
    public static final String RESIDENCIA = "Residencia Profesional";
    public static final String MERITO = "Mérito Escolar";
    public static final String INTERVENCION = "Intervención en la Gestión Docente";
    public static final String MEMORIA_SERVICIO = "Memoria de Servicio Social";

    private static final List<String> OPCIONES = List.of(
            TESIS_PROFESIONAL,
            PROYECTO,
            SEMINARIO,
            POSGRADO,
            PROMEDIO,
            MEMORIA_EXPERIENCIA,
            EGEL,
            RESIDENCIA,
            MERITO,
            INTERVENCION,
            MEMORIA_SERVICIO
    );

    public List<String> obtenerOpciones() {
        return OPCIONES;
    }

    public boolean esOpcionValida(String opcion) {
        return opcion != null && OPCIONES.contains(opcion.trim());
    }

    public boolean documentoAplica(String reglaAplicacion, String opcionTitulacion) {
        if (reglaAplicacion == null || reglaAplicacion.isBlank()) {
            return true;
        }

        Set<String> grupos = gruposDeOpcion(opcionTitulacion);
        String[] reglas = reglaAplicacion.split(",");

        for (String regla : reglas) {
            String token = regla.trim().toUpperCase();
            if (token.equals("TODAS") || grupos.contains(token)) {
                return true;
            }
        }

        return false;
    }

    private Set<String> gruposDeOpcion(String opcionTitulacion) {
        if (opcionTitulacion == null) {
            return Set.of("TODAS");
        }

        return switch (opcionTitulacion.trim()) {
            case TESIS_PROFESIONAL -> Set.of("TODAS", "TRABAJO_ESCRITO", "COMITE_ESPECIAL", "TESIS");
            case PROYECTO -> Set.of("TODAS", "TRABAJO_ESCRITO", "COMITE_ESPECIAL", "PROYECTO");
            case SEMINARIO -> Set.of("TODAS", "SEMINARIO");
            case POSGRADO -> Set.of("TODAS", "COMITE_ESPECIAL", "POSGRADO");
            case PROMEDIO -> Set.of("TODAS", "PROMEDIO");
            case MEMORIA_EXPERIENCIA -> Set.of("TODAS", "TRABAJO_ESCRITO", "COMITE_ESPECIAL", "MEMORIA_EXPERIENCIA");
            case EGEL -> Set.of("TODAS", "CENEVAL", "EGEL");
            case RESIDENCIA -> Set.of("TODAS", "RESIDENCIA");
            case MERITO -> Set.of("TODAS", "MERITO");
            case INTERVENCION -> Set.of("TODAS", "TRABAJO_ESCRITO", "INTERVENCION");
            case MEMORIA_SERVICIO -> Set.of("TODAS", "TRABAJO_ESCRITO", "MEMORIA_SERVICIO");
            default -> Set.of("TODAS");
        };
    }
}
