package com.cineplus.negocio.bo;

import com.cineplus.dto.NuevaResenaDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de validacion del modulo de resenas.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
final class ValidacionesResena {

    private ValidacionesResena() {
    }

    /** Valida una resena nueva en una sola pasada y devuelve la lista de errores. */
    static List<String> resena(NuevaResenaDTO datos) {
        List<String> errores = new ArrayList<>();
        if (datos == null) {
            errores.add("Los datos de la reseña son obligatorios.");
            return errores;
        }
        boolean tieneIdLocal = datos.idPelicula() != null;
        boolean tieneIdExterno = datos.idExterno() != null && !datos.idExterno().isBlank();
        if (!tieneIdLocal && !tieneIdExterno) {
            errores.add("Selecciona una película para reseñar.");
        }
        if (datos.calificacion() < 1 || datos.calificacion() > 5) {
            errores.add("La calificación debe estar entre 1 y 5 estrellas.");
        }
        String comentario = datos.comentario() == null ? "" : datos.comentario().trim();
        if (comentario.length() < 10 || comentario.length() > 500) {
            errores.add("El comentario debe tener entre 10 y 500 caracteres.");
        }
        return errores;
    }
}
