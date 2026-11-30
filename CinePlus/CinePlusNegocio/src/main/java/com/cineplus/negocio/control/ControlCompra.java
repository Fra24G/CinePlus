package com.cineplus.negocio.control;

import com.cineplus.dto.CompraDTO;
import com.cineplus.dto.CotizacionDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.SolicitudCompraDTO;
import com.cineplus.dto.UsuarioDTO;
import com.cineplus.negocio.bo.CompraBO;
import com.cineplus.negocio.bo.MembresiaBO;
import com.cineplus.negocio.bo.UsuarioBO;

/**
 * 
 * @author yakor
 */
public class ControlCompra {

    private final CompraBO compraBO;
    private final MembresiaBO membresiaBO;
    private final UsuarioBO usuarioBO;
    private final ControlUsuario usuario;

    public ControlCompra(CompraBO compraBO, MembresiaBO membresiaBO, UsuarioBO usuarioBO,
            ControlUsuario usuario) {
        this.compraBO = compraBO;
        this.membresiaBO = membresiaBO;
        this.usuarioBO = usuarioBO;
        this.usuario = usuario;
    }

    /** 
     * Cotiza una compra del usuario 
     */
    public ResultadoDTO<CotizacionDTO> cotizar(SolicitudCompraDTO solicitud) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        boolean pro = membresiaBO.esPro(actual.dato().idUsuario());
        return compraBO.cotizar(actual.dato().idUsuario(), solicitud, pro);
    }

    /** 
     * compra y refresca los puntos 
     */
    public ResultadoDTO<CompraDTO> confirmar(SolicitudCompraDTO solicitud) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        boolean pro = membresiaBO.esPro(actual.dato().idUsuario());
        ResultadoDTO<CompraDTO> compra = compraBO.comprar(actual.dato().idUsuario(), solicitud, pro);
        if (compra.exitoso()) {
            ResultadoDTO<UsuarioDTO> fresco = usuarioBO.obtener(actual.dato().idUsuario());
            if (fresco.exitoso()) {
                usuario.refrescar(fresco.dato());
            }
        }
        return compra;
    }
}
