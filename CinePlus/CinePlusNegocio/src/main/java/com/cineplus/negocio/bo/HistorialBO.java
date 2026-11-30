package com.cineplus.negocio.bo;

import com.cineplus.dto.CancelacionDTO;
import com.cineplus.dto.CompraDTO;
import com.cineplus.dto.FiltroComprasDTO;
import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.TransaccionDTO;
import com.cineplus.entidades.Compra;
import com.cineplus.entidades.Usuario;
import com.cineplus.entidades.enums.EstadoPago;
import com.cineplus.negocio.compra.ReglasPrecio;
import com.cineplus.persistencia.dao.ICompraDAO;
import com.cineplus.persistencia.uow.UnitOfWork;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Objeto de negocio del historial, detalle, cancelacion y transacciones.
 *
 * @author Mario Perez
 */
public class HistorialBO {

    private static final String NO_ENCONTRADA = "No se encontró la compra.";
    private static final String NO_CANCELABLE = "Esta compra ya no se puede cancelar.";

    /** Compras del usuario con filtros y paginacion. */
    public ResultadoDTO<PaginaDTO<CompraDTO>> consultarHistorial(Integer idUsuario, FiltroComprasDTO filtro) throws Exception {
        List<String> errores = ValidacionesHistorial.filtro(filtro);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }
        ResultadoDTO<EstadoPago> estadoRes = estado(filtro.estado());
        if (!estadoRes.exitoso()) {
            return ResultadoDTO.error(estadoRes.mensaje());
        }
        EstadoPago estado = estadoRes.dato();

        try (UnitOfWork uow = new UnitOfWork()) {
            ICompraDAO dao = uow.compraDAO();
            List<Compra> compras = dao.buscarPorUsuario(idUsuario, filtro.desde(), filtro.hasta(),
                    estado, filtro.pagina(), filtro.tamano());
            long total = dao.contarPorUsuario(idUsuario, filtro.desde(), filtro.hasta(), estado);

            // La conversion se hace dentro del UnitOfWork porque los boletos se cargan al pedirlos
            LocalDateTime ahora = LocalDateTime.now();
            List<CompraDTO> elementos = new ArrayList<>();
            for (Compra compra : compras) {
                elementos.add(ConvertidorCompra.aDTO(compra, esCancelable(compra, ahora)));
            }
            return ResultadoDTO.ok(new PaginaDTO<>(elementos, filtro.pagina(), filtro.tamano(), total));
        }
    }

    /** Detalle de una compra del usuario. */
    public ResultadoDTO<CompraDTO> obtener(Integer idUsuario, Integer idCompra) throws Exception {
        if (idCompra == null) {
            return ResultadoDTO.error(NO_ENCONTRADA);
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            ResultadoDTO<Compra> encontrada = buscarDelUsuario(uow, idUsuario, idCompra);
            if (!encontrada.exitoso()) {
                return ResultadoDTO.error(encontrada.mensaje());
            }
            Compra compra = encontrada.dato();
            return ResultadoDTO.ok(ConvertidorCompra.aDTO(compra, esCancelable(compra, LocalDateTime.now())));
        }
    }

    /** Cancela una compra (hasta 2 h antes) y ajusta los puntos. */
    public ResultadoDTO<CompraDTO> cancelar(Integer idUsuario, CancelacionDTO datos) throws Exception {
        List<String> errores = ValidacionesHistorial.cancelacion(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();
            LocalDateTime ahora = LocalDateTime.now();

            ResultadoDTO<Compra> encontrada = buscarDelUsuario(uow, idUsuario, datos.idCompra());
            if (!encontrada.exitoso()) {
                uow.rollback();
                return ResultadoDTO.error(encontrada.mensaje());
            }
            Compra compra = encontrada.dato();
            if (!esCancelable(compra, ahora)) {
                uow.rollback();
                return ResultadoDTO.error(NO_CANCELABLE);
            }

            compra.setEstadoPago(EstadoPago.CANCELADO);
            compra.setMotivoCancelacion(datos.motivo().strip());
            compra.setFechaCancelacion(ahora);

            // Se devuelven los puntos usados y se quitan los ganados, sin quedar en negativo
            Usuario usuario = compra.getUsuario();
            int puntos = valor(usuario.getPuntosAcumulados())
                    + valor(compra.getPuntosUsados())
                    - valor(compra.getPuntosGanados());
            usuario.setPuntosAcumulados(Math.max(0, puntos));

            Compra cancelada = uow.compraDAO().actualizar(compra);
            // Los asientos quedan libres solos: las compras canceladas no cuentan como ocupadas
            CompraDTO resultado = ConvertidorCompra.aDTO(cancelada, false);
            uow.commit();
            return ResultadoDTO.ok(resultado);
        }
    }

    /** Todas las compras para el admin. */
    public ResultadoDTO<PaginaDTO<TransaccionDTO>> listarTransacciones(FiltroComprasDTO filtro) throws Exception {
        List<String> errores = ValidacionesHistorial.filtro(filtro);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }
        ResultadoDTO<EstadoPago> estadoRes = estado(filtro.estado());
        if (!estadoRes.exitoso()) {
            return ResultadoDTO.error(estadoRes.mensaje());
        }
        EstadoPago estado = estadoRes.dato();

        try (UnitOfWork uow = new UnitOfWork()) {
            ICompraDAO dao = uow.compraDAO();
            List<Compra> compras = dao.buscarTodas(filtro.texto(), filtro.desde(), filtro.hasta(),
                    estado, filtro.pagina(), filtro.tamano());
            long total = dao.contarTodas(filtro.texto(), filtro.desde(), filtro.hasta(), estado);

            List<TransaccionDTO> elementos = new ArrayList<>();
            for (Compra compra : compras) {
                elementos.add(ConvertidorCompra.transaccionADTO(compra));
            }
            return ResultadoDTO.ok(new PaginaDTO<>(elementos, filtro.pagina(), filtro.tamano(), total));
        }
    }

    /** Busca la compra y revisa que sea del usuario; si no, responde como si no existiera. */
    private ResultadoDTO<Compra> buscarDelUsuario(UnitOfWork uow, Integer idUsuario, Integer idCompra) throws Exception {
        Optional<Compra> optCompra = uow.compraDAO().buscarPorId(idCompra);
        if (optCompra.isEmpty()) {
            return ResultadoDTO.error(NO_ENCONTRADA);
        }
        Compra compra = optCompra.get();
        if (idUsuario == null || compra.getUsuario() == null
                || !idUsuario.equals(compra.getUsuario().getIdUsuario())) {
            return ResultadoDTO.error(NO_ENCONTRADA);
        }
        return ResultadoDTO.ok(compra);
    }

    /** Solo las compras aprobadas y con 2 h o mas antes de la funcion. */
    private static boolean esCancelable(Compra compra, LocalDateTime ahora) {
        return compra.getEstadoPago() == EstadoPago.APROBADO
                && compra.getFuncion() != null
                && ReglasPrecio.esCancelable(compra.getFuncion().getFechaHora(), ahora);
    }

    private static int valor(Integer numero) {
        return numero != null ? numero : 0;
    }

    /**
     * Convierte el texto del filtro de estado a EstadoPago. Acepta el nombre
     * ("APROBADO") o la etiqueta ("Aprobado"). Vacio o null = sin filtro.
     */
    private static ResultadoDTO<EstadoPago> estado(String texto) {
        if (texto == null || texto.isBlank()) {
            return ResultadoDTO.ok(null);
        }
        String buscado = texto.strip();
        for (EstadoPago estado : EstadoPago.values()) {
            if (estado.name().equalsIgnoreCase(buscado) || estado.getEtiqueta().equalsIgnoreCase(buscado)) {
                return ResultadoDTO.ok(estado);
            }
        }
        return ResultadoDTO.error("El estado de la compra no es válido.");
    }
}
