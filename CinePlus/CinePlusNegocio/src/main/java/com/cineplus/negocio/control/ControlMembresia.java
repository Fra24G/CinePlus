package com.cineplus.negocio.control;

import com.cineplus.dto.DatosPagoDTO;
import com.cineplus.dto.MembresiaDTO;
import com.cineplus.dto.PerfilDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.UsuarioDTO;
import com.cineplus.negocio.bo.MembresiaBO;
import com.cineplus.negocio.bo.UsuarioBO;
import java.util.Optional;

/**
 * Caso de uso de membresia y perfil. Toma al usuario de la sesion, nunca de la pantalla.
 *
 * @author Luis Guillermo Franco Murrieta
 */
public class ControlMembresia {

    private final MembresiaBO membresiaBO;
    private final UsuarioBO usuarioBO;
    private final ControlUsuario usuario;

    public ControlMembresia(MembresiaBO membresiaBO, UsuarioBO usuarioBO, ControlUsuario usuario) {
        this.membresiaBO = membresiaBO;
        this.usuarioBO = usuarioBO;
        this.usuario = usuario;
    }

    /**
     * Contrata CinePLUS Pro para el usuario de la sesion.
     */
    public ResultadoDTO<MembresiaDTO> contratarPro(DatosPagoDTO pago) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        return membresiaBO.contratarPro(actual.dato().idUsuario(), pago);
    }

    /**
     * Lee el usuario fresco (puntos al dia), refresca la sesion y arma el perfil
     * con la membresia activa (o null) y si es Pro.
     */
    public ResultadoDTO<PerfilDTO> obtenerPerfil() throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        ResultadoDTO<UsuarioDTO> fresco = usuarioBO.obtener(actual.dato().idUsuario());
        if (!fresco.exitoso()) {
            return ResultadoDTO.error(fresco.mensaje());
        }
        usuario.refrescar(fresco.dato());

        Optional<MembresiaDTO> activa = membresiaBO.obtenerActiva(fresco.dato().idUsuario());
        boolean pro = activa.map(MembresiaBO::esPlanPro).orElse(false);
        return ResultadoDTO.ok(new PerfilDTO(fresco.dato(), activa.orElse(null), pro));
    }
}
