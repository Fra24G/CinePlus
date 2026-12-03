package com.cineplus.negocio;

import com.cineplus.cineplusservicioqr.GeneradorQR;
import com.cineplus.cineplusservicioqr.IGeneradorQR;
import com.cineplus.dto.ActualizarPerfilDTO;
import com.cineplus.dto.AsientoDTO;
import com.cineplus.dto.BoletoDTO;
import com.cineplus.dto.CancelacionDTO;
import com.cineplus.dto.CarteleraDTO;
import com.cineplus.dto.CineDTO;
import com.cineplus.dto.CompraDTO;
import com.cineplus.dto.CotizacionDTO;
import com.cineplus.dto.CredencialesDTO;
import com.cineplus.dto.DatosPagoDTO;
import com.cineplus.dto.FiltroComprasDTO;
import com.cineplus.dto.FuncionDTO;
import com.cineplus.dto.GuardarFuncionDTO;
import com.cineplus.dto.MembresiaDTO;
import com.cineplus.dto.NuevaResenaDTO;
import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.PerfilDTO;
import com.cineplus.dto.PlanDTO;
import com.cineplus.dto.RegistroUsuarioDTO;
import com.cineplus.dto.ResenaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.ResumenAdminDTO;
import com.cineplus.dto.SalaDTO;
import com.cineplus.dto.SesionDTO;
import com.cineplus.dto.SolicitudCompraDTO;
import com.cineplus.dto.TransaccionDTO;
import com.cineplus.dto.UsuarioDTO;
import com.cineplus.negocio.bo.AdminBO;
import com.cineplus.negocio.bo.BoletoBO;
import com.cineplus.negocio.bo.CarteleraBO;
import com.cineplus.negocio.bo.CineBO;
import com.cineplus.negocio.bo.CompraBO;
import com.cineplus.negocio.bo.FuncionBO;
import com.cineplus.negocio.bo.HistorialBO;
import com.cineplus.negocio.bo.MembresiaBO;
import com.cineplus.negocio.bo.PeliculaBO;
import com.cineplus.negocio.bo.ResenaBO;
import com.cineplus.negocio.bo.UsuarioBO;
import com.cineplus.negocio.carga.CargaInicial;
import com.cineplus.negocio.control.ControlCompra;
import com.cineplus.negocio.control.ControlMembresia;
import com.cineplus.negocio.control.ControlRegistro;
import com.cineplus.negocio.control.ControlUsuario;
import com.cineplus.persistencia.conexion.ConexionBD;
import com.cineplus.servicio.IServicioPeliculas;
import com.cineplus.servicio.ServicioPeliculasTmdb;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * PATRON FACHADA.
 * Unica puerta de entrada a la logica de negocio: Presentacion solo conoce esta clase
 * y los DTOs. Por dentro coordina los controles y los objetos de negocio.
 * Cada metodo toma al usuario de la sesion (nunca de la pantalla) y los metodos
 * de administracion exigen el rol ADMIN.
 * Queda cerrada despues del Flujo 0: un metodo nuevo se pide al Desarrollador 1.
 *
 * @author luisf
 */
public class FachadaNegocio {

    private final IServicioPeliculas servicioPeliculas;
    private final UsuarioBO usuarioBO;
    private final ControlRegistro registro;
    private final ControlUsuario usuario;
    private final CarteleraBO cartelera;
    private final PeliculaBO peliculaBO;
    private final CineBO cineBO;
    private final FuncionBO funcionBO;
    private final CompraBO compraBO;
    private final BoletoBO boletoBO;
    private final HistorialBO historialBO;
    private final MembresiaBO membresiaBO;
    private final ResenaBO resenaBO;
    private final AdminBO adminBO;
    private final ControlCompra controlCompra;
    private final ControlMembresia controlMembresia;
    private final CargaInicial cargaInicial;

    /** Fachada normal: usa TMDB como servicio de peliculas y el generador de QR. */
    public FachadaNegocio() {
        this(new ServicioPeliculasTmdb(), new GeneradorQR());
    }

    /** Inyeccion por constructor: los servicios externos se pueden cambiar (por ejemplo, para pruebas). */
    public FachadaNegocio(IServicioPeliculas servicioPeliculas, IGeneradorQR generadorQR) {
        this.servicioPeliculas = servicioPeliculas;
        this.usuarioBO = new UsuarioBO();
        this.registro = new ControlRegistro(usuarioBO);
        this.usuario = new ControlUsuario(usuarioBO);
        this.cartelera = new CarteleraBO(servicioPeliculas);
        this.peliculaBO = new PeliculaBO(servicioPeliculas);
        this.cineBO = new CineBO();
        this.funcionBO = new FuncionBO();
        this.compraBO = new CompraBO();
        this.boletoBO = new BoletoBO(generadorQR);
        this.historialBO = new HistorialBO();
        this.membresiaBO = new MembresiaBO();
        this.resenaBO = new ResenaBO(peliculaBO);
        this.adminBO = new AdminBO();
        this.controlCompra = new ControlCompra(compraBO, membresiaBO, usuarioBO, usuario);
        this.controlMembresia = new ControlMembresia(membresiaBO, usuarioBO, usuario);
        this.cargaInicial = new CargaInicial();
    }

    // ---------- Arranque ----------

    /** Carga los datos semilla si la base de datos esta vacia. */
    public void inicializarDatos() throws Exception {
        cargaInicial.ejecutar();
    }

    /**
     * Libera la conexion con la base de datos (cierra el pool de conexiones).
     * Se llama una sola vez, al terminar la aplicacion. Presentacion la usa para
     * no depender de clases de Persistencia.
     */
    public void cerrar() {
        ConexionBD.getInstancia().cerrar();
    }

    // ---------- Cuenta y sesion ----------

    /** Crea la cuenta y deja la sesion abierta. */
    public ResultadoDTO<SesionDTO> registrarCuenta(RegistroUsuarioDTO datos) throws Exception {
        usuario.cerrarSesion();
        ResultadoDTO<UsuarioDTO> creado = registro.registrarCuenta(datos);
        if (!creado.exitoso()) {
            return ResultadoDTO.error(creado.mensaje());
        }
        return ResultadoDTO.ok(usuario.abrirSesion(creado.dato()));
    }

    public ResultadoDTO<SesionDTO> autenticar(CredencialesDTO datos) throws Exception {
        return usuario.autenticar(datos);
    }

    public SesionDTO obtenerSesion() {
        return usuario.obtenerSesion();
    }

    public void cerrarSesion() {
        usuario.cerrarSesion();
    }

    // ---------- Catalogo y cartelera ----------

    /** Peliculas generales de TMDB para el carrusel de inicio. */
    public CarteleraDTO consultarCartelera() {
        return cartelera.consultar();
    }

    public byte[] obtenerPoster(PeliculaDTO pelicula) {
        return cartelera.obtenerPoster(pelicula);
    }

    /** Peliculas de la BD en cartelera hoy. */
    public List<PeliculaDTO> consultarCarteleraLocal() throws Exception {
        return peliculaBO.listarCartelera();
    }

    /** La pelicula de ese idExterno si hoy esta en cartelera (clic del carrusel). */
    public Optional<PeliculaDTO> buscarEnCartelera(String idExterno) throws Exception {
        return peliculaBO.buscarEnCartelera(idExterno);
    }

    /** La pelicula de ese idExterno si existe en el catalogo, este o no en cartelera. */
    public Optional<PeliculaDTO> buscarEnCatalogo(String idExterno) throws Exception {
        return peliculaBO.buscarPorIdExterno(idExterno);
    }

    /** Datos completos de una pelicula del catalogo local. */
    public ResultadoDTO<PeliculaDTO> obtenerPelicula(Integer idPelicula) throws Exception {
        return peliculaBO.obtener(idPelicula);
    }

    /** Datos completos de varias peliculas en una sola consulta (evita abrir un UnitOfWork por pelicula). */
    public Map<Integer, PeliculaDTO> obtenerPeliculas(Collection<Integer> ids) throws Exception {
        return peliculaBO.obtenerVarias(ids);
    }

    /** Busqueda en TMDB (para "Anadir a cartelera"). */
    public List<PeliculaDTO> buscarPeliculas(String texto) throws Exception {
        return cartelera.buscar(texto);
    }

    // ---------- Funciones y asientos ----------

    public List<CineDTO> listarCines() throws Exception {
        return cineBO.listarCines();
    }

    /** Funciones futuras de la pelicula en ese cine. */
    public ResultadoDTO<List<FuncionDTO>> listarFunciones(Integer idPelicula, Integer idCine) throws Exception {
        return funcionBO.listarPorPelicula(idPelicula, idCine);
    }

    /** Mapa de asientos con ocupados y precio. */
    public ResultadoDTO<List<AsientoDTO>> listarAsientos(Integer idFuncion) throws Exception {
        return funcionBO.listarAsientos(idFuncion);
    }

    // ---------- Compra ----------

    public ResultadoDTO<CotizacionDTO> cotizar(SolicitudCompraDTO solicitud) throws Exception {
        return controlCompra.cotizar(solicitud);
    }

    public ResultadoDTO<CompraDTO> comprar(SolicitudCompraDTO solicitud) throws Exception {
        return controlCompra.confirmar(solicitud);
    }

    // ---------- Boletos, historial y cancelacion ----------

    public ResultadoDTO<PaginaDTO<BoletoDTO>> listarBoletos(int pagina, int tamano) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        return boletoBO.listarBoletos(actual.dato().idUsuario(), pagina, tamano);
    }

    public ResultadoDTO<byte[]> generarQR(BoletoDTO boleto) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        return boletoBO.generarQR(boleto);
    }

    public ResultadoDTO<PaginaDTO<CompraDTO>> consultarHistorial(FiltroComprasDTO filtro) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        return historialBO.consultarHistorial(actual.dato().idUsuario(), filtro);
    }

    public ResultadoDTO<CompraDTO> obtenerCompra(Integer idCompra) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        return historialBO.obtener(actual.dato().idUsuario(), idCompra);
    }

    /** Cancela la compra y refresca la sesion (los puntos cambian). */
    public ResultadoDTO<CompraDTO> cancelarCompra(CancelacionDTO datos) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        ResultadoDTO<CompraDTO> compra = historialBO.cancelar(actual.dato().idUsuario(), datos);
        if (compra.exitoso()) {
            ResultadoDTO<UsuarioDTO> fresco = usuarioBO.obtener(actual.dato().idUsuario());
            if (fresco.exitoso()) {
                usuario.refrescar(fresco.dato());
            }
        }
        return compra;
    }

    // ---------- Membresia y perfil ----------

    public List<PlanDTO> listarPlanes() {
        return membresiaBO.listarPlanes();
    }

    public ResultadoDTO<PerfilDTO> obtenerPerfil() throws Exception {
        return controlMembresia.obtenerPerfil();
    }

    public ResultadoDTO<MembresiaDTO> contratarPro(DatosPagoDTO pago) throws Exception {
        return controlMembresia.contratarPro(pago);
    }

    /** Actualiza el perfil y refresca la sesion. */
    public ResultadoDTO<UsuarioDTO> actualizarPerfil(ActualizarPerfilDTO datos) throws Exception {
        ResultadoDTO<UsuarioDTO> actual = usuario.verificarSesion();
        if (!actual.exitoso()) {
            return ResultadoDTO.error(actual.mensaje());
        }
        ResultadoDTO<UsuarioDTO> actualizado = usuarioBO.actualizarPerfil(actual.dato().idUsuario(), datos);
        if (actualizado.exitoso()) {
            usuario.refrescar(actualizado.dato());
        }
        return actualizado;
    }

    // ---------- Comunidad ----------

    public PaginaDTO<ResenaDTO> listarResenasRecientes(int pagina, int tamano) throws Exception {
        return resenaBO.listarRecientes(pagina, tamano);
    }

    public PaginaDTO<ResenaDTO> listarResenas(Integer idPelicula, int pagina, int tamano) throws Exception {
        return resenaBO.listarPorPelicula(idPelicula, pagina, tamano);
    }

    public ResultadoDTO<ResenaDTO> publicarResena(NuevaResenaDTO datos) throws Exception {
        ResultadoDTO<UsuarioDTO> sesion = usuario.verificarSesion();
        if (!sesion.exitoso()) {
            return ResultadoDTO.error(sesion.mensaje());
        }
        return resenaBO.publicar(sesion.dato().idUsuario(), datos);
    }

    // ---------- Administracion (todas exigen rol ADMIN) ----------

    public ResultadoDTO<ResumenAdminDTO> obtenerResumenAdmin() throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return ResultadoDTO.ok(adminBO.resumenSemana());
    }

    public ResultadoDTO<List<PeliculaDTO>> listarPeliculasAdmin() throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return ResultadoDTO.ok(peliculaBO.listarTodas());
    }

    public ResultadoDTO<PeliculaDTO> guardarPelicula(PeliculaDTO datos) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return peliculaBO.guardar(datos);
    }

    public ResultadoDTO<PeliculaDTO> importarPelicula(String idExterno) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return peliculaBO.importar(idExterno, true);
    }

    public ResultadoDTO<Void> cambiarDisponibilidad(Integer idPelicula, boolean disponible) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return peliculaBO.cambiarDisponibilidad(idPelicula, disponible);
    }

    /** Guarda el poster que sube el admin y devuelve la ruta "archivo:..." para PeliculaDTO.imagen. */
    public ResultadoDTO<String> subirPoster(byte[] imagen, String nombreArchivo) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return servicioPeliculas.guardarPosterLocal(imagen, nombreArchivo);
    }

    public ResultadoDTO<List<SalaDTO>> listarSalas(Integer idCine) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return cineBO.listarSalas(idCine);
    }

    public ResultadoDTO<List<FuncionDTO>> listarFuncionesAdmin(Integer idPelicula) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return funcionBO.listarPorPeliculaAdmin(idPelicula);
    }

    public ResultadoDTO<FuncionDTO> guardarFuncion(GuardarFuncionDTO datos) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return funcionBO.guardar(datos);
    }

    public ResultadoDTO<Void> eliminarFuncion(Integer idFuncion) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return funcionBO.eliminar(idFuncion);
    }

    public ResultadoDTO<PaginaDTO<TransaccionDTO>> listarTransacciones(FiltroComprasDTO filtro) throws Exception {
        ResultadoDTO<Void> admin = usuario.verificarAdmin();
        if (!admin.exitoso()) {
            return ResultadoDTO.error(admin.mensaje());
        }
        return historialBO.listarTransacciones(filtro);
    }
}
