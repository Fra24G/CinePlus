package com.cineplus.negocio.compra.pago;

import com.cineplus.dto.DatosPagoDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.negocio.compra.ReglasPrecio;

/**
 * elige la estrategia de pago segun el metodo elegido y el monto a cobrar
 *
 * @author yakor
 */
public final class FabricaPago {

    private FabricaPago() {
    }

    public static ResultadoDTO<IEstrategiaPago> para(DatosPagoDTO datos, double monto) {
        if (datos == null) {
            return ResultadoDTO.error("Elige un método de pago.");
        }
        if (ReglasPrecio.redondear(monto) <= 0) {
            return ResultadoDTO.ok(new PagoPuntos());
        }
        if (datos.metodo() == null) {
            return ResultadoDTO.error("Elige un método de pago.");
        }
        IEstrategiaPago estrategia = switch (datos.metodo()) {
            case TARJETA -> new PagoTarjeta();
            case APPLE_GOOGLE_PAY -> new PagoBilletera();
        };
        return ResultadoDTO.ok(estrategia);
    }
}
