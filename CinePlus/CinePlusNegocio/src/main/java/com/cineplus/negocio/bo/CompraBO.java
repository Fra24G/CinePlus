package com.cineplus.negocio.bo;

import com.cineplus.dto.CompraDTO;
import com.cineplus.dto.CotizacionDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.SolicitudCompraDTO;
import com.cineplus.entidades.Asiento;
import com.cineplus.entidades.Compra;
import com.cineplus.entidades.Funcion;
import com.cineplus.entidades.Usuario;
import com.cineplus.entidades.enums.Clasificacion;
import com.cineplus.entidades.enums.EstadoPago;
import com.cineplus.negocio.compra.CompraBuilder;
import com.cineplus.negocio.compra.ReglasPrecio;
import com.cineplus.negocio.compra.pago.FabricaPago;
import com.cineplus.negocio.compra.pago.IEstrategiaPago;
import com.cineplus.negocio.compra.pago.ResultadoPago;
import com.cineplus.persistencia.uow.UnitOfWork;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Optional;

/**
 * bo de compra, cotización y compra
 *
 * @author yakor
 */
public class CompraBO {

    /** 
     * Calcula los montos y los puntos sin guardar nada. 
     */
    public ResultadoDTO<CotizacionDTO> cotizar(Integer idUsuario, SolicitudCompraDTO solicitud, boolean pro) throws Exception {
        List<String> errores = ValidacionesCompra.solicitud(solicitud);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            ResultadoDTO<Usuario> usuarioRes = buscarUsuario(uow, idUsuario);
            if (!usuarioRes.exitoso()) {
                return ResultadoDTO.error(usuarioRes.mensaje());
            }
            ResultadoDTO<Funcion> funcionRes = buscarFuncionVendible(uow, solicitud.idFuncion());
            if (!funcionRes.exitoso()) {
                return ResultadoDTO.error(funcionRes.mensaje());
            }
            ResultadoDTO<List<Asiento>> asientosRes = validarAsientos(uow, funcionRes.dato(), solicitud.idsAsientos());
            if (!asientosRes.exitoso()) {
                return ResultadoDTO.error(asientosRes.mensaje());
            }
            Usuario usuario = usuarioRes.dato();
            int puntos = puntosDe(usuario);

            return new CompraBuilder(usuario, funcionRes.dato())
                    .conAsientos(asientosRes.dato())
                    .conProductos(solicitud.productos())
                    .comoMiembroPro(pro)
                    .usandoPuntos(solicitud.pago().usarPuntos() ? puntos : 0)
                    .cotizacion(puntos);
        }
    }

    /** 
     * Valida, cobra y guarda la compra con los boletos y los puntos
     */
    public ResultadoDTO<CompraDTO> comprar(Integer idUsuario, SolicitudCompraDTO solicitud, boolean pro) throws Exception {
        List<String> errores = ValidacionesCompra.solicitud(solicitud);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();

            ResultadoDTO<Usuario> usuarioRes = buscarUsuario(uow, idUsuario);
            if (!usuarioRes.exitoso()) {
                return ResultadoDTO.error(usuarioRes.mensaje());
            }
            ResultadoDTO<Funcion> funcionRes = buscarFuncionVendible(uow, solicitud.idFuncion());
            if (!funcionRes.exitoso()) {
                return ResultadoDTO.error(funcionRes.mensaje());
            }
            Usuario usuario = usuarioRes.dato();
            Funcion funcion = funcionRes.dato();

            ResultadoDTO<List<Asiento>> asientosRes = validarAsientos(uow, funcion, solicitud.idsAsientos());
            if (!asientosRes.exitoso()) {
                return ResultadoDTO.error(asientosRes.mensaje());
            }
            String errorEdad = validarEdad(usuario, funcion);
            if (errorEdad != null) {
                return ResultadoDTO.error(errorEdad);
            }

            int puntos = puntosDe(usuario);
            CompraBuilder builder = new CompraBuilder(usuario, funcion)
                    .conAsientos(asientosRes.dato())
                    .conProductos(solicitud.productos())
                    .comoMiembroPro(pro)
                    .usandoPuntos(solicitud.pago().usarPuntos() ? puntos : 0);

            ResultadoDTO<Double> montoRes = builder.montoACobrar();
            if (!montoRes.exitoso()) {
                return ResultadoDTO.error(montoRes.mensaje());
            }
            double monto = montoRes.dato();

            ResultadoDTO<IEstrategiaPago> estrategiaRes = FabricaPago.para(solicitud.pago(), monto);
            if (!estrategiaRes.exitoso()) {
                return ResultadoDTO.error(estrategiaRes.mensaje());
            }
            ResultadoPago resultado = estrategiaRes.dato().cobrar(monto, solicitud.pago());

            if (resultado == null || !resultado.aprobado()) {
                if (resultado != null && resultado.ultimosDigitos() != null) {
                    uow.compraDAO().insertar(compraDenegada(builder, usuario, funcion, monto, resultado));
                    uow.commit();
                }
                return ResultadoDTO.error(resultado != null && resultado.mensaje() != null
                        ? resultado.mensaje()
                        : "El pago no fue aprobado. Comprueba tus datos e inténtalo de nuevo.");
            }

            ResultadoDTO<Compra> compraRes = builder.conPago(resultado).construir();
            if (!compraRes.exitoso()) {
                return ResultadoDTO.error(compraRes.mensaje());
            }
            Compra compra = compraRes.dato();
            uow.compraDAO().insertar(compra);

            usuario.setPuntosAcumulados(Math.max(0, puntos - compra.getPuntosUsados() + compra.getPuntosGanados()));
            uow.usuarioDAO().actualizar(usuario);

            uow.commit();
            return ResultadoDTO.ok(ConvertidorCompra.aDTO(compra,
                    ReglasPrecio.esCancelable(funcion.getFechaHora(), LocalDateTime.now())));
        }
    }

    private ResultadoDTO<List<Asiento>> validarAsientos(UnitOfWork uow, Funcion funcion, List<Integer> ids) throws Exception {
        List<Asiento> asientos = uow.asientoDAO().buscarPorIds(ids);
        if (asientos.size() != ids.size()) {
            return ResultadoDTO.error("Uno de los asientos elegidos ya no existe. Vuelve a elegir tus asientos.");
        }

        Integer idSala = funcion.getSala().getIdSala();
        List<Integer> ocupados = uow.boletoDAO().listarAsientosOcupados(funcion.getIdFuncion());
        for (Asiento asiento : asientos) {
            if (!idSala.equals(asiento.getSala().getIdSala())) {
                return ResultadoDTO.error("El asiento " + nombreAsiento(asiento) + " no pertenece a la sala de esta función.");
            }
            if (ocupados.contains(asiento.getIdAsiento())) {
                return ResultadoDTO.error("El asiento " + nombreAsiento(asiento) + " fue vendido. Selecciona otro.");
            }
        }
        return ResultadoDTO.ok(asientos);
    }

    private ResultadoDTO<Usuario> buscarUsuario(UnitOfWork uow, Integer idUsuario) throws Exception {
        if (idUsuario == null) {
            return ResultadoDTO.error("No se encontró el usuario.");
        }
        Optional<Usuario> opt = uow.usuarioDAO().buscarPorId(idUsuario);
        if (opt.isEmpty()) {
            return ResultadoDTO.error("No se encontró el usuario.");
        }
        return ResultadoDTO.ok(opt.get());
    }

    private ResultadoDTO<Funcion> buscarFuncionVendible(UnitOfWork uow, Integer idFuncion) throws Exception {
        Optional<Funcion> opt = uow.funcionDAO().buscarPorId(idFuncion);
        if (opt.isEmpty()) {
            return ResultadoDTO.error("La función ya no existe.");
        }
        Funcion funcion = opt.get();
        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            return ResultadoDTO.error("Esta función ya comenzó. Elige otro horario.");
        }
        return ResultadoDTO.ok(funcion);
    }

    private String validarEdad(Usuario usuario, Funcion funcion) {
        Clasificacion clasificacion = funcion.getPelicula().getClasificacion();
        if (clasificacion == null || clasificacion.getEdadMinima() <= 0) {
            return null;
        }
        LocalDate nacimiento = usuario.getFechaNacimiento();
        if (nacimiento == null
                || Period.between(nacimiento, LocalDate.now()).getYears() < clasificacion.getEdadMinima()) {
            return "Esta película es para mayores de " + clasificacion.getEdadMinima() + " años.";
        }
        return null;
    }

    private Compra compraDenegada(CompraBuilder builder, Usuario usuario, Funcion funcion, double monto,
            ResultadoPago resultado) {
        CotizacionDTO montos = builder.cotizacion(0).dato();

        Compra compra = new Compra();
        compra.setUsuario(usuario);
        compra.setFuncion(funcion);
        compra.setFechaCompra(LocalDateTime.now());
        compra.setSubtotalBoletos(montos.subtotal());
        compra.setCargoServicio(montos.cargoServicio());
        compra.setMontoTotal(montos.montoTotal());
        compra.setMontoCobrado(monto);
        compra.setPuntosUsados(0);
        compra.setDescuentoPuntos(0.0);
        compra.setPuntosGanados(0);
        if (resultado != null) {
            compra.setMetodoPago(resultado.metodo());
            compra.setUltimosDigitos(resultado.ultimosDigitos());
        }
        compra.setEstadoPago(EstadoPago.DENEGADO);
        return compra;
    }

    private static int puntosDe(Usuario usuario) {
        return usuario.getPuntosAcumulados() == null ? 0 : usuario.getPuntosAcumulados();
    }

    private static String nombreAsiento(Asiento asiento) {
        return asiento.getFila() + asiento.getNumero();
    }
}
