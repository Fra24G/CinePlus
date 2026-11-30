package com.cineplus.dto;

import java.util.List;

/**
 * Resultado de una operación de negocio (patrón Result + Notification).
 * Separa los errores esperados de validación/usuario (acumulables en una lista)
 * de las excepciones técnicas del sistema.
 *
 * @author luisf
 */
public record ResultadoDTO<T>(
        boolean exitoso,
        T dato,
        List<String> errores) {

    public ResultadoDTO {
        errores = errores == null ? List.of() : List.copyOf(errores);
    }

    /** Operación exitosa con dato de retorno. */
    public static <T> ResultadoDTO<T> ok(T dato) {
        return new ResultadoDTO<>(true, dato, List.of());
    }

    /** Operación exitosa sin dato de retorno (reemplaza métodos void). */
    public static ResultadoDTO<Void> ok() {
        return new ResultadoDTO<>(true, null, List.of());
    }

    /** Operación rechazada con un solo mensaje de error para el usuario. */
    public static <T> ResultadoDTO<T> error(String mensaje) {
        return new ResultadoDTO<>(false, null,
                (mensaje == null || mensaje.isBlank()) ? List.of() : List.of(mensaje));
    }

    /** Operación rechazada con una lista de errores de validación en una sola pasada. */
    public static <T> ResultadoDTO<T> errores(List<String> errores) {
        return new ResultadoDTO<>(false, null, errores);
    }

    /** Todos los errores unidos en un solo texto para mostrar en pantalla. */
    public String mensaje() {
        return errores.isEmpty() ? null : String.join(" • ", errores);
    }
}