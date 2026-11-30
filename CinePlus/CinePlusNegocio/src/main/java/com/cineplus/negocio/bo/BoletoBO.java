package com.cineplus.negocio.bo;

import com.cineplus.cineplusservicioqr.IGeneradorQR;
import com.cineplus.dto.BoletoDTO;
import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.entidades.Boleto;
import com.cineplus.persistencia.dao.IBoletoDAO;
import com.cineplus.persistencia.uow.UnitOfWork;
import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de negocio de boletos y su codigo QR.
 *
 * @author Mario Perez
 */
public class BoletoBO {

    private static final int TAMANO_MAXIMO_PAGINA = 50;
    /** Tamano en pixeles del PNG del QR. */
    private static final int TAMANO_QR = 220;

    private final IGeneradorQR generadorQR;

    public BoletoBO(IGeneradorQR generadorQR) {
        this.generadorQR = generadorQR;
    }

    /** Boletos vigentes del usuario, paginados. */
    public ResultadoDTO<PaginaDTO<BoletoDTO>> listarBoletos(Integer idUsuario, int pagina, int tamano) throws Exception {
        if (idUsuario == null) {
            return ResultadoDTO.error("No se encontró el usuario.");
        }
        if (pagina < 0 || tamano < 1 || tamano > TAMANO_MAXIMO_PAGINA) {
            return ResultadoDTO.error("La página no es válida.");
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            IBoletoDAO dao = uow.boletoDAO();
            List<Boleto> boletos = dao.listarPorUsuario(idUsuario, pagina, tamano);
            long total = dao.contarPorUsuario(idUsuario);

            List<BoletoDTO> elementos = new ArrayList<>();
            for (Boleto boleto : boletos) {
                elementos.add(ConvertidorCompra.boletoADTO(boleto));
            }
            return ResultadoDTO.ok(new PaginaDTO<>(elementos, pagina, tamano, total));
        }
    }

    /** Imagen PNG del QR del boleto. */
    public ResultadoDTO<byte[]> generarQR(BoletoDTO boleto) throws Exception {
        if (boleto == null || boleto.codigo() == null || boleto.codigo().isBlank()) {
            return ResultadoDTO.error("No se encontró el boleto.");
        }
        return ResultadoDTO.ok(generadorQR.generarPng(boleto.codigo(), TAMANO_QR));
    }
}
