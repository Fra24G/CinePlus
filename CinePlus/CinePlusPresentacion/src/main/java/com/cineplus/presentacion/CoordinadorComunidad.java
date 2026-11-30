package com.cineplus.presentacion;

import com.cineplus.dto.NuevaResenaDTO;
import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.ResenaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.presentacion.formularios.FrmComunidad;
import com.cineplus.presentacion.formularios.FrmPublicarResena;
import com.cineplus.presentacion.formularios.FrmResenasPelicula;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinador del modulo de Comunidad y resenas.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class CoordinadorComunidad {

    private static final int TAMANO_COMUNIDAD = 6;
    private static final int TAMANO_PELICULA = 10;

    private final CoordinadorAplicacion app;

    public CoordinadorComunidad(CoordinadorAplicacion app) {
        this.app = app;
    }

    /** Cambia a FrmComunidad y carga la pagina 0. */
    public void abrir() {
        app.cambiar(new FrmComunidad(app));
    }

    /** Carga las resenas mas recientes paginadas. */
    public void cargarRecientes(FrmComunidad vista, int pagina) {
        vista.ocupado(true);
        app.ejecutar(
                vista,
                () -> {
                    PaginaDTO<ResenaDTO> resenas =
                            app.fachada().listarResenasRecientes(pagina, TAMANO_COMUNIDAD);
                    // Datos completos de cada pelicula (poster, sinopsis...) para las tarjetas
                    Map<Integer, PeliculaDTO> peliculas = new HashMap<>();
                    for (ResenaDTO resena : resenas.elementos()) {
                        if (!peliculas.containsKey(resena.idPelicula())) {
                            ResultadoDTO<PeliculaDTO> resPelicula =
                                    app.fachada().obtenerPelicula(resena.idPelicula());
                            if (resPelicula.exitoso()) {
                                peliculas.put(resena.idPelicula(), resPelicula.dato());
                            }
                        }
                    }
                    return new Muro(resenas, peliculas);
                },
                muro -> {
                    vista.ocupado(false);
                    vista.mostrarResenas(muro.resenas(), muro.peliculas());
                },
                error -> {
                    vista.ocupado(false);
                    vista.mostrarError(error);
                });
    }

    /** Resenas del muro junto con las peliculas a las que pertenecen. */
    private record Muro(PaginaDTO<ResenaDTO> resenas, Map<Integer, PeliculaDTO> peliculas) {
    }

    /** Cambia a FrmResenasPelicula(pelicula). */
    public void abrirResenas(PeliculaDTO pelicula) {
        app.cambiar(new FrmResenasPelicula(app, pelicula));
    }

    /** Carga las resenas de una pelicula especifica. */
    public void cargarResenas(FrmResenasPelicula vista, PeliculaDTO pelicula, int pagina) {
        if (pelicula == null || pelicula.idPelicula() == null) {
            vista.mostrarResenas(new PaginaDTO<>(List.of(), 0, TAMANO_PELICULA, 0));
            return;
        }
        vista.ocupado(true);
        app.ejecutar(
                vista,
                () -> app.fachada().listarResenas(pelicula.idPelicula(), pagina, TAMANO_PELICULA),
                resultado -> {
                    vista.ocupado(false);
                    vista.mostrarResenas(resultado);
                },
                error -> {
                    vista.ocupado(false);
                    vista.mostrarError(error);
                });
    }

    /** Requiere sesion (si no, login); cambia a FrmPublicarResena. */
    public void abrirPublicar(PeliculaDTO pelicula) {
        if (app.sesion() == null) {
            app.login();
            return;
        }
        app.cambiar(new FrmPublicarResena(app, pelicula));
    }

    /**
     * Boton "Publicar reseña" del muro: pide elegir una pelicula de la cartelera
     * y abre el formulario.
     */
    public void elegirParaPublicar(FrmComunidad vista) {
        if (app.sesion() == null) {
            app.login();
            return;
        }
        vista.ocupado(true);
        app.ejecutar(
                vista,
                () -> app.fachada().consultarCarteleraLocal(),
                peliculas -> {
                    vista.ocupado(false);
                    PeliculaDTO elegida = vista.pedirPelicula(peliculas);
                    if (elegida != null) {
                        abrirPublicar(elegida);
                    }
                },
                error -> {
                    vista.ocupado(false);
                    vista.mostrarError(error);
                });
    }

    /** Publica una nueva resena y muestra confirmacion. */
    public void publicar(FrmPublicarResena vista, NuevaResenaDTO datos) {
        vista.ocupado(true);
        app.ejecutarResultado(
                vista,
                () -> app.fachada().publicarResena(datos),
                resena -> app.confirmar("¡Se realizó la operación con éxito!", this::abrir),
                error -> {
                    vista.ocupado(false);
                    vista.mostrarError(error);
                });
    }
}
