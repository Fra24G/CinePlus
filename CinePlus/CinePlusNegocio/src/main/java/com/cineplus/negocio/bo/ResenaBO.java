package com.cineplus.negocio.bo;

import com.cineplus.dto.NuevaResenaDTO;
import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.PeliculaExternaDTO;
import com.cineplus.dto.ResenaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.entidades.Pelicula;
import com.cineplus.entidades.Resena;
import com.cineplus.entidades.Usuario;
import com.cineplus.persistencia.uow.UnitOfWork;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Objeto de negocio de las resenas de la comunidad.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class ResenaBO {

    private final PeliculaBO peliculaBO;

    public ResenaBO(PeliculaBO peliculaBO) {
        this.peliculaBO = peliculaBO;
    }

    /** Resenas mas recientes paginadas. */
    public PaginaDTO<ResenaDTO> listarRecientes(int pagina, int tamano) throws Exception {
        int pag = Math.max(0, pagina);
        int tam = tamano <= 0 ? 10 : tamano;
        try (UnitOfWork uow = new UnitOfWork()) {
            List<ResenaDTO> elementos = uow.resenaDAO().listarRecientes(pag, tam)
                    .stream()
                    .map(this::aDTO)
                    .toList();
            long total = uow.resenaDAO().contarTodas();
            return new PaginaDTO<>(elementos, pag, tam, total);
        }
    }

    /** Resenas de una pelicula paginadas. */
    public PaginaDTO<ResenaDTO> listarPorPelicula(Integer idPelicula, int pagina, int tamano) throws Exception {
        int pag = Math.max(0, pagina);
        int tam = tamano <= 0 ? 10 : tamano;
        if (idPelicula == null) {
            return new PaginaDTO<>(List.of(), pag, tam, 0);
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            List<ResenaDTO> elementos = uow.resenaDAO().listarPorPelicula(idPelicula, pag, tam)
                    .stream()
                    .map(this::aDTO)
                    .toList();
            long total = uow.resenaDAO().contarPorPelicula(idPelicula);
            return new PaginaDTO<>(elementos, pag, tam, total);
        }
    }

    /** Publica una resena e importa la pelicula al catalogo si viene solo de TMDB. */
    public ResultadoDTO<ResenaDTO> publicar(Integer idUsuario, NuevaResenaDTO datos) throws Exception {
        if (idUsuario == null) {
            return ResultadoDTO.error("Inicia sesión para continuar.");
        }
        List<String> errores = ValidacionesResena.resena(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        // Si viene de TMDB y aun no esta en el catalogo local, se consulta el servicio
        // externo ANTES de abrir el UnitOfWork para no retener una conexion durante
        // una llamada HTTP, y despues se guarda junto con la resena en la misma transaccion.
        Integer idPelicula = datos.idPelicula();
        String idExterno = datos.idExterno() != null ? datos.idExterno().trim() : null;
        PeliculaExternaDTO detalleExterno = null;

        if (idPelicula == null) {
            Optional<PeliculaDTO> existente = peliculaBO.buscarPorIdExterno(idExterno);
            if (existente.isPresent()) {
                idPelicula = existente.get().idPelicula();
            } else {
                detalleExterno = peliculaBO.obtenerDetalleExterno(idExterno);
            }
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();

            Optional<Usuario> optUsuario = uow.usuarioDAO().buscarPorId(idUsuario);
            if (optUsuario.isEmpty()) {
                return ResultadoDTO.error("No se encontró el usuario.");
            }

            Pelicula pelicula;
            if (idPelicula != null) {
                Optional<Pelicula> optPelicula = uow.peliculaDAO().buscarPorId(idPelicula);
                if (optPelicula.isEmpty()) {
                    return ResultadoDTO.error("No se encontró la película.");
                }
                pelicula = optPelicula.get();
            } else {
                Optional<Pelicula> yaImportada = uow.peliculaDAO().buscarPorIdExterno(idExterno);
                if (yaImportada.isPresent()) {
                    pelicula = yaImportada.get();
                } else {
                    ResultadoDTO<Pelicula> importada =
                            peliculaBO.insertarDesdeExterno(uow, idExterno, detalleExterno, false);
                    if (!importada.exitoso()) {
                        return ResultadoDTO.error(importada.mensaje());
                    }
                    pelicula = importada.dato();
                }
            }

            if (uow.resenaDAO().existeDeUsuario(idUsuario, pelicula.getIdPelicula())) {
                return ResultadoDTO.error("Ya publicaste una reseña de esta película.");
            }

            Resena nueva = new Resena();
            nueva.setUsuario(optUsuario.get());
            nueva.setPelicula(pelicula);
            nueva.setCalificacion(datos.calificacion());
            nueva.setComentario(datos.comentario().trim());
            nueva.setFecha(LocalDateTime.now());

            uow.resenaDAO().insertar(nueva);
            uow.commit();
            return ResultadoDTO.ok(aDTO(nueva));
        }
    }

    private ResenaDTO aDTO(Resena resena) {
        return new ResenaDTO(
                resena.getIdResena(),
                resena.getPelicula().getIdPelicula(),
                resena.getPelicula().getTitulo(),
                resena.getUsuario().getNombreMostrado(),
                resena.getCalificacion(),
                resena.getComentario(),
                resena.getFecha());
    }
}
