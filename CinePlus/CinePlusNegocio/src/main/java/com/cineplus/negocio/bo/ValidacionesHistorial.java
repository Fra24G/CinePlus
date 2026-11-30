package com.cineplus.negocio.bo;

import com.cineplus.dto.CancelacionDTO;
import com.cineplus.dto.FiltroComprasDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de validacion del modulo. Los mensajes se muestran tal cual en la pantalla.
 *
 * @author Mario Perez
 */
final class ValidacionesHistorial {

    private static final int TAMANO_MAXIMO_PAGINA = 50;
    private static final int MOTIVO_MINIMO = 5;
    private static final int MOTIVO_MAXIMO = 300;

    private ValidacionesHistorial() {
    }

    /** Valida filtros y paginacion en una sola pasada y devuelve la lista de errores. */
    static List<String> filtro(FiltroComprasDTO filtro) {
        List<String> errores = new ArrayList<>();
        if (filtro == null) {
            errores.add("Indica los filtros de búsqueda.");
            return errores;
        }
        if (filtro.desde() != null && filtro.hasta() != null && filtro.desde().isAfter(filtro.hasta())) {
            errores.add("La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        if (filtro.pagina() < 0) {
            errores.add("La página no es válida.");
        }
        if (filtro.tamano() < 1 || filtro.tamano() > TAMANO_MAXIMO_PAGINA) {
            errores.add("El tamaño de página debe ser de 1 a " + TAMANO_MAXIMO_PAGINA + ".");
        }
        return errores;
    }

    /** Valida la peticion de cancelacion en una sola pasada y devuelve la lista de errores. */
    static List<String> cancelacion(CancelacionDTO datos) {
        List<String> errores = new ArrayList<>();
        if (datos == null) {
            errores.add("Selecciona la compra que quieres cancelar.");
            return errores;
        }
        if (datos.idCompra() == null) {
            errores.add("Selecciona la compra que quieres cancelar.");
        }
        String motivo = datos.motivo() == null ? "" : datos.motivo().strip();
        if (motivo.length() < MOTIVO_MINIMO || motivo.length() > MOTIVO_MAXIMO) {
            errores.add("El motivo de cancelación debe tener de "
                    + MOTIVO_MINIMO + " a " + MOTIVO_MAXIMO + " caracteres.");
        }
        return errores;
    }
}
