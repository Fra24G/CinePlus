
package com.cineplus.negocio.bo;

import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.GuardarFuncionDTO;
import com.cineplus.entidades.enums.Clasificacion;
import com.cineplus.entidades.enums.TipoFuncion;
import com.cineplus.entidades.enums.FormatoFuncion;
import java.util.ArrayList;
import java.util.List;

/**
 * Contiene las validaciones del catalogo de peliculas y funciones
 */
final class ValidacionesCatalogo {

    // Constructor privado porque esta clase solo contiene metodos estaticos.
    private ValidacionesCatalogo() {
    }

    /**
     * Valida todos los datos de una peli en una sola pasada y devuelve la lista de errores.
     */
    static List<String> pelicula(PeliculaDTO datos) {
        List<String> errores = new ArrayList<>();
        if (datos == null) {
            errores.add("Los datos de la película son obligatorios.");
            return errores;
        }

        // Validar el titulo
        if (datos.titulo() == null
                || datos.titulo().trim().isEmpty()
                || datos.titulo().trim().length() > 200) {
            errores.add("El título debe tener entre 1 y 200 caracteres.");
        }

        // Validar la duracion
        if (datos.duracionMinutos() < 1 || datos.duracionMinutos() > 600) {
            errores.add("La duración debe estar entre 1 y 600 minutos.");
        }

        // Verificar que la clasificacion exista
        if (Clasificacion.porEtiqueta(datos.clasificacion()) == null) {
            errores.add("La clasificación de la película no es válida.");
        }

        // La sinopsis puede estar vacia, pero no superar 2000 caracteres
        if (datos.sinopsis() != null && datos.sinopsis().length() > 2000) {
            errores.add("La sinopsis no puede superar los 2000 caracteres.");
        }

        // La fecha inicial no puede ser posterior a la fecha final
        if (datos.inicioCartelera() != null
                && datos.finCartelera() != null
                && datos.inicioCartelera().isAfter(datos.finCartelera())) {
            errores.add("La fecha inicial no puede ser posterior a la fecha final.");
        }
        return errores;
    }

    /**
     * Valida todos los datos de una funcion en una sola pasada y devuelve la lista de errores.
     */
    static List<String> funcion(GuardarFuncionDTO datos) {
        List<String> errores = new ArrayList<>();
        if (datos == null) {
            errores.add("Los datos de la función son obligatorios.");
            return errores;
        }

        // Verificar que se haya seleccionado una pelicula
        if (datos.idPelicula() == null || datos.idPelicula() <= 0) {
            errores.add("Debes seleccionar una película.");
        }

        // Verificar que se haya seleccionado una sala
        if (datos.idSala() == null || datos.idSala() <= 0) {
            errores.add("Debes seleccionar una sala.");
        }

        // La funcion debe programarse para una fecha futura
        if (datos.fechaHora() == null
                || !datos.fechaHora().isAfter(java.time.LocalDateTime.now())) {
            errores.add("La fecha y hora de la función deben ser futuras.");
        }

        // Comprobar que el tipo de funcion exista en el enum
        try {
            TipoFuncion.valueOf(datos.tipo());
        } catch (Exception e) {
            errores.add("El tipo de función no es válido.");
        }

        // Comprobar que el formato exista en el enum
        try {
            FormatoFuncion.valueOf(datos.formato());
        } catch (Exception e) {
            errores.add("El formato de la función no es válido.");
        }
        return errores;
    }
}
