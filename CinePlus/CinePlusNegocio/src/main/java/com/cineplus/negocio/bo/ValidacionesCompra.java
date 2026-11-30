package com.cineplus.negocio.bo;

import com.cineplus.dto.SolicitudCompraDTO;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * Reglas de validación
 *
 * @author yakor
 */
final class ValidacionesCompra {

    /** 
     * Maximo de asientos en una sola compra. 
     */
    static final int MAX_ASIENTOS = 10;

    private ValidacionesCompra() {
    }

    /**
     * Valida datos de pago y 1 a 10 asientos en una sola pasada y devuelve la lista de errores.
     */
    static List<String> solicitud(SolicitudCompraDTO solicitud) {
        List<String> errores = new ArrayList<>();
        if (solicitud == null) {
            errores.add("Faltan los datos de la compra.");
            return errores;
        }
        if (solicitud.idFuncion() == null) {
            errores.add("Elige una función.");
        }

        List<Integer> asientos = solicitud.idsAsientos();
        if (asientos == null || asientos.isEmpty()) {
            errores.add("Elige al menos un asiento.");
        } else {
            if (asientos.size() > MAX_ASIENTOS) {
                errores.add("Puedes comprar máximo " + MAX_ASIENTOS + " asientos por compra.");
            }
            if (asientos.stream().anyMatch(Objects::isNull)
                    || new HashSet<>(asientos).size() != asientos.size()) {
                errores.add("No puedes elegir el mismo asiento dos veces.");
            }
        }

        if (solicitud.pago() == null) {
            errores.add("Elige un método de pago.");
        }
        return errores;
    }
}
