
package com.cineplus.negocio.bo;

import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.PeliculaExternaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.entidades.Pelicula;
import com.cineplus.entidades.enums.Clasificacion;
import com.cineplus.persistencia.uow.UnitOfWork;
import com.cineplus.servicio.IServicioPeliculas;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;

/**
 * Objeto de negocio del catalogo local de peliculas
 */
public class PeliculaBO {

    private final IServicioPeliculas servicio;

    public PeliculaBO(IServicioPeliculas servicio) {
        this.servicio = servicio;
    }

    /** Peliculas de la BD en cartelera hoy */
    public List<PeliculaDTO> listarCartelera() throws Exception {
        try (UnitOfWork uow = new UnitOfWork()) {
            List<Pelicula> peliculas = uow.peliculaDAO().listarEnCartelera(LocalDate.now());

            List<PeliculaDTO> resultado = new ArrayList<>();

            for (Pelicula pelicula : peliculas) {
                resultado.add(aDTO(pelicula));
            }

            return resultado;
        }
    }

    /** Todo el catalogo para administracion */
    public List<PeliculaDTO> listarTodas() throws Exception {
        try (UnitOfWork uow = new UnitOfWork()) {
            List<Pelicula> peliculas = uow.peliculaDAO().listarTodas();

            List<PeliculaDTO> resultado = new ArrayList<>();

            for (Pelicula pelicula : peliculas) {
                resultado.add(aDTO(pelicula));
            }

            return resultado;
        }
    }

    /** Busca una pelicula por su id */
    public ResultadoDTO<PeliculaDTO> obtener(Integer idPelicula) throws Exception {
        if (idPelicula == null || idPelicula <= 0) {
            return ResultadoDTO.error("El id de la película no es válido.");
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            Optional<Pelicula> pelicula = uow.peliculaDAO().buscarPorId(idPelicula);

            if (pelicula.isEmpty()) {
                return ResultadoDTO.error("No se encontró la película.");
            }

            return ResultadoDTO.ok(aDTO(pelicula.get()));
        }
    }

    /** Busca varias peliculas por sus ids en un solo UnitOfWork */
    public Map<Integer, PeliculaDTO> obtenerVarias(Collection<Integer> ids) throws Exception {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            List<Pelicula> encontradas = uow.peliculaDAO().buscarPorIds(ids);
            Map<Integer, PeliculaDTO> resultado = new HashMap<>();
            for (Pelicula pelicula : encontradas) {
                resultado.put(pelicula.getIdPelicula(), aDTO(pelicula));
            }
            return resultado;
        }
    }

    /** Busca una pelicula externa solamente si esta en cartelera hoy */
    public Optional<PeliculaDTO> buscarEnCartelera(String idExterno)
            throws Exception {

        if (idExterno == null || idExterno.trim().isEmpty()) {
            return Optional.empty();
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            Optional<Pelicula> pelicula = uow.peliculaDAO().buscarPorIdExterno(idExterno.trim());

            if (pelicula.isEmpty()) {
                return Optional.empty();
            }

            if (!estaEnCartelera(pelicula.get(), LocalDate.now())) {
                return Optional.empty();
            }

            return Optional.of(aDTO(pelicula.get()));
        }
    }

    /** Busca una pelicula por su id externo, aunque no este en cartelera */
    public Optional<PeliculaDTO> buscarPorIdExterno(String idExterno)
            throws Exception {

        if (idExterno == null || idExterno.trim().isEmpty()) {
            return Optional.empty();
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            Optional<Pelicula> pelicula = uow.peliculaDAO().buscarPorIdExterno(idExterno.trim());

            if (pelicula.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(aDTO(pelicula.get()));
        }
    }

    /** Crea o actualiza una pelicula */
    public ResultadoDTO<PeliculaDTO> guardar(PeliculaDTO datos) throws Exception {
        List<String> errores = ValidacionesCatalogo.pelicula(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();

            Pelicula pelicula;
            boolean nueva = datos.idPelicula() == null;

            if (nueva) {
                // Si trae idExterno y ya existe en el catalogo no se duplica
                String externo = datos.idExterno();
                if (externo != null && !externo.isBlank()
                        && uow.peliculaDAO()
                                .buscarPorIdExterno(externo.trim()).isPresent()) {
                    return ResultadoDTO.error("Esa película ya está en el catálogo.");
                }
                pelicula = new Pelicula();
            } else {
                Optional<Pelicula> encontrada =
                        uow.peliculaDAO().buscarPorId(datos.idPelicula());

                if (encontrada.isEmpty()) {
                    return ResultadoDTO.error("No se encontró la película que deseas actualizar.");
                }

                pelicula = encontrada.get();

                // Evitar que otra pelicula tenga el mismo id externo
                String externo = datos.idExterno();

                if (externo != null && !externo.isBlank()) {
                    Optional<Pelicula> existente =
                            uow.peliculaDAO().buscarPorIdExterno(externo.trim());

                    if (existente.isPresent()
                            && !Objects.equals(
                                    existente.get().getIdPelicula(),
                                    pelicula.getIdPelicula())) {

                        return ResultadoDTO.error(
                                "Ese ID externo ya pertenece a otra película.");
                    }
                }
            }

            pelicula.setIdExterno(
                    datos.idExterno() == null || datos.idExterno().isBlank()
                    ? null : datos.idExterno().trim());
            pelicula.setTitulo(datos.titulo().trim());
            pelicula.setDirector(datos.director());
            pelicula.setGenero(datos.genero());
            pelicula.setDuracionMinutos(datos.duracionMinutos());
            pelicula.setFechaEstreno(datos.fechaEstreno());
            pelicula.setClasificacion(
                    Clasificacion.porEtiqueta(datos.clasificacion()));
            pelicula.setSinopsis(datos.sinopsis());
            pelicula.setImagen(datos.imagen());
            pelicula.setDisponible(datos.disponible());
            pelicula.setInicioCartelera(datos.inicioCartelera());
            pelicula.setFinCartelera(datos.finCartelera());

            if (nueva) {
                uow.peliculaDAO().insertar(pelicula);
            } else {
                uow.peliculaDAO().actualizar(pelicula);
            }

            uow.commit();

            return ResultadoDTO.ok(aDTO(pelicula));
        }
    }

    /** Importa una pelicula de TMDB sin duplicarla */
    public ResultadoDTO<PeliculaDTO> importar(String idExterno, boolean enCartelera)
            throws Exception {

        if (idExterno == null || idExterno.trim().isEmpty()) {
            return ResultadoDTO.error("El id externo de la película es obligatorio.");
        }

        idExterno = idExterno.trim();

        Optional<PeliculaDTO> existente = buscarPorIdExterno(idExterno);

        // Si ya existe, no se vuelve a insertar
        if (existente.isPresent()) {
            PeliculaDTO pelicula = existente.get();

            if (!enCartelera) {
                return ResultadoDTO.ok(pelicula);
            }

            PeliculaDTO actualizada = new PeliculaDTO(
                    pelicula.idPelicula(),
                    pelicula.idExterno(),
                    pelicula.titulo(),
                    pelicula.director(),
                    pelicula.genero(),
                    pelicula.duracionMinutos(),
                    pelicula.fechaEstreno(),
                    pelicula.clasificacion(),
                    pelicula.sinopsis(),
                    pelicula.imagen(),
                    true,
                    LocalDate.now(),
                    null);

            return guardar(actualizada);
        }

        PeliculaExternaDTO detalle = obtenerDetalleExterno(idExterno);

        String idGuardado = detalle.idExterno();

        if (idGuardado == null || idGuardado.trim().isEmpty()) {
            idGuardado = idExterno;
        }

        LocalDate inicio = enCartelera ? LocalDate.now() : null;

        PeliculaDTO nueva = new PeliculaDTO(
                null,
                idGuardado,
                detalle.titulo(),
                detalle.director(),
                detalle.genero(),
                detalle.duracionMinutos(),
                detalle.fechaEstreno(),
                detalle.clasificacion(),
                detalle.sinopsis(),
                detalle.imagen(),
                enCartelera,
                inicio,
                null);

        return guardar(nueva);
    }

    /**
     * Consulta los datos de la pelicula en el servicio externo (TMDB) sin abrir
     * conexion a la BD, para llamarlo antes de iniciar el UnitOfWork.
     */
    PeliculaExternaDTO obtenerDetalleExterno(String idExterno) throws Exception {
        if (servicio == null) {
            throw new Exception("El servicio de películas no está disponible.");
        }
        PeliculaExternaDTO detalle = servicio.obtenerDetalle(idExterno);
        if (detalle == null) {
            throw new Exception("No se pudo obtener la información de TMDB.");
        }
        return detalle;
    }

    /**
     * Crea la entidad Pelicula a partir de TMDB dentro de un UnitOfWork ya abierto,
     * para que operaciones compuestas (como publicar una resena) usen una sola transaccion.
     */
    ResultadoDTO<Pelicula> insertarDesdeExterno(
            UnitOfWork uow, String idExterno, PeliculaExternaDTO detalle, boolean enCartelera)
            throws Exception {

        String idGuardado = detalle.idExterno();
        if (idGuardado == null || idGuardado.trim().isEmpty()) {
            idGuardado = idExterno;
        } else {
            idGuardado = idGuardado.trim();
        }

        LocalDate inicio = enCartelera ? LocalDate.now() : null;
        PeliculaDTO datos = new PeliculaDTO(
                null,
                idGuardado,
                detalle.titulo(),
                detalle.director(),
                detalle.genero(),
                detalle.duracionMinutos(),
                detalle.fechaEstreno(),
                detalle.clasificacion(),
                detalle.sinopsis(),
                detalle.imagen(),
                enCartelera,
                inicio,
                null);

        List<String> errores = ValidacionesCatalogo.pelicula(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }

        Pelicula pelicula = new Pelicula();
        pelicula.setIdExterno(idGuardado);
        pelicula.setTitulo(datos.titulo().trim());
        pelicula.setDirector(datos.director());
        pelicula.setGenero(datos.genero());
        pelicula.setDuracionMinutos(datos.duracionMinutos());
        pelicula.setFechaEstreno(datos.fechaEstreno());
        pelicula.setClasificacion(Clasificacion.porEtiqueta(datos.clasificacion()));
        pelicula.setSinopsis(datos.sinopsis());
        pelicula.setImagen(datos.imagen());
        pelicula.setDisponible(datos.disponible());
        pelicula.setInicioCartelera(datos.inicioCartelera());
        pelicula.setFinCartelera(datos.finCartelera());

        return ResultadoDTO.ok(uow.peliculaDAO().insertar(pelicula));
    }

    /** Activa o desactiva una pelicula en cartelera */
    public ResultadoDTO<Void> cambiarDisponibilidad(Integer idPelicula, boolean disponible)
            throws Exception {

        if (idPelicula == null || idPelicula <= 0) {
            return ResultadoDTO.error("El id de la película no es válido.");
        }

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();

            Optional<Pelicula> encontrada = uow.peliculaDAO().buscarPorId(idPelicula);

            if (encontrada.isEmpty()) {
                return ResultadoDTO.error("No se encontró la película.");
            }

            Pelicula pelicula = encontrada.get();
            pelicula.setDisponible(disponible);

            if (disponible) {
                pelicula.setInicioCartelera(LocalDate.now());
                pelicula.setFinCartelera(null);
            }

            uow.peliculaDAO().actualizar(pelicula);
            uow.commit();
            return ResultadoDTO.ok();
        }
    }

    /** Comprueba si la pelicula esta disponible en la fecha indicada */
    private boolean estaEnCartelera(Pelicula pelicula, LocalDate fecha) {
        boolean inicioValido = pelicula.getInicioCartelera() == null
                || !fecha.isBefore(pelicula.getInicioCartelera());

        boolean finValido = pelicula.getFinCartelera() == null
                || !fecha.isAfter(pelicula.getFinCartelera());

        return Boolean.TRUE.equals(pelicula.getDisponible())
                && inicioValido
                && finValido;
    }

    /** Conversion de entidad a DTO */
    static PeliculaDTO aDTO(Pelicula pelicula) {
        return new PeliculaDTO(
                pelicula.getIdPelicula(),
                pelicula.getIdExterno(),
                pelicula.getTitulo(),
                pelicula.getDirector(),
                pelicula.getGenero(),
                pelicula.getDuracionMinutos() != null
                        ? pelicula.getDuracionMinutos()
                        : 0,
                pelicula.getFechaEstreno(),
                pelicula.getClasificacion() != null
                        ? pelicula.getClasificacion().getEtiqueta()
                        : "",
                pelicula.getSinopsis(),
                pelicula.getImagen(),
                Boolean.TRUE.equals(pelicula.getDisponible()),
                pelicula.getInicioCartelera(),
                pelicula.getFinCartelera());
    }
}
