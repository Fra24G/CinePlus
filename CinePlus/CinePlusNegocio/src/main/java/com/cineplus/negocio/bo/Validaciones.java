package com.cineplus.negocio.bo;

import com.cineplus.dto.RegistroUsuarioDTO;
import com.cineplus.dto.ResultadoDTO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reglas de validacion de los datos de usuario.
 * Los mensajes se muestran tal cual en la pantalla.
 *
 */
final class Validaciones {

    private Validaciones() {
    }

    /** Valida el correo y lo devuelve normalizado (sin espacios y en minusculas). */
    static ResultadoDTO<String> correo(String correo) {
        String normalizado = correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
        if (normalizado.length() > 120 || !normalizado.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            return ResultadoDTO.error("Escribe un correo válido, por ejemplo nombre@correo.com.");
        }
        return ResultadoDTO.ok(normalizado);
    }

    /** Valida todos los datos del formulario de registro en una sola pasada y devuelve la lista de errores. */
    static List<String> registro(RegistroUsuarioDTO datos) {
        List<String> errores = new ArrayList<>();
        if (datos == null) {
            errores.add("Captura los datos de registro.");
            return errores;
        }
        if (datos.nombre() == null
                || datos.nombre().strip().length() < 2
                || datos.nombre().strip().length() > 100) {
            errores.add("Escribe tu nombre, de 2 a 100 caracteres.");
        }
        ResultadoDTO<String> correo = correo(datos.correo());
        if (!correo.exitoso()) {
            errores.add(correo.mensaje());
        }
        if (datos.contrasena() == null
                || datos.contrasena().length < 8
                || datos.contrasena().length > 128) {
            errores.add("Tu contraseña debe tener entre 8 y 128 caracteres.");
        }
        if (datos.fechaNacimiento() == null
                || datos.fechaNacimiento().isAfter(LocalDate.now())
                || datos.fechaNacimiento().isBefore(LocalDate.of(1900, 1, 1))) {
            errores.add("Revisa tu fecha de nacimiento.");
        }
        if (datos.nombreUsuario() != null && datos.nombreUsuario().strip().length() > 50) {
            errores.add("El nombre de usuario puede tener hasta 50 caracteres.");
        }
        if (datos.telefono() != null && !datos.telefono().isBlank()
                && !datos.telefono().strip().matches("[0-9+() -]{7,20}")) {
            errores.add("Revisa tu teléfono: solo números, de 7 a 20 caracteres.");
        }
        return errores;
    }

    /** Texto opcional: si esta vacio devuelve null, si no, sin espacios en los extremos. */
    static String textoOpcional(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }
}