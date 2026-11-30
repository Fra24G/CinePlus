/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cineplus.presentacion.formularios;

import com.cineplus.dto.PaginaDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.ResenaDTO;
import com.cineplus.presentacion.CoordinadorAplicacion;
import com.cineplus.presentacion.EstiloStoryboard;
import com.cineplus.presentacion.MenuFiltros;
import com.cineplus.presentacion.PanelEncabezado;
import com.cineplus.presentacion.PanelNavegacion;
import com.cineplus.presentacion.Seccion;
import com.cineplus.presentacion.TarjetaResena;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla F15: muro principal de Comunidad con las resenas mas recientes.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmComunidad extends JFrame {

    private final CoordinadorAplicacion app;

    private final JPanel pnlLista = new EstiloStoryboard.PanelAjustable();
    private final MenuFiltros filtros = new MenuFiltros(this::renderizarTarjetas);
    private final JButton btnPublicar =
            EstiloStoryboard.boton("Publicar reseña", EstiloStoryboard.BOTON_ROJO);
    private final JLabel lblResumen = new JLabel("Cargando reseñas de la comunidad...");
    private final JLabel lblPagina = new JLabel("Página 1 de 1");
    private final JButton btnAnterior = EstiloStoryboard.boton("<", EstiloStoryboard.CAMPO_VINO);
    private final JButton btnSiguiente = EstiloStoryboard.boton(">", EstiloStoryboard.CAMPO_VINO);

    private List<ResenaDTO> resenasActuales = List.of();
    private Map<Integer, PeliculaDTO> peliculas = Map.of();
    private String filtroTexto = "";
    private int paginaActual = 0;
    private int totalPaginas = 1;

    public FrmComunidad(CoordinadorAplicacion app) {
        this.app = app;

        setTitle("CinePlus · Comunidad");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.FONDO);

        // Cabecera: logo, buscador, "Recientes:" y acciones
        JPanel cabecera = new JPanel(new BorderLayout(0, 18));
        cabecera.setOpaque(false);
        cabecera.add(EstiloStoryboard.encabezadoCliente(
                new PanelEncabezado(this::filtrarLocalmente)), BorderLayout.NORTH);

        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setOpaque(false);
        JLabel lblTitulo = new JLabel("Recientes:");
        Tema.titulo(lblTitulo);
        barraTitulo.add(lblTitulo, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        btnPublicar.addActionListener(e -> app.comunidad().elegirParaPublicar(this));
        acciones.add(btnPublicar);
        acciones.add(filtros.boton());
        barraTitulo.add(acciones, BorderLayout.EAST);
        cabecera.add(barraTitulo, BorderLayout.SOUTH);
        raiz.add(cabecera, BorderLayout.NORTH);

        // Centro: tarjetas en dos columnas + paginacion
        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(EstiloStoryboard.scroll(pnlLista), BorderLayout.CENTER);

        JPanel paginacion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        paginacion.setOpaque(false);
        lblResumen.setForeground(Tema.MUTED);
        lblPagina.setForeground(Tema.MUTED);
        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                app.comunidad().cargarRecientes(this, paginaActual - 1);
            }
        });
        btnSiguiente.addActionListener(e -> {
            if (paginaActual + 1 < totalPaginas) {
                app.comunidad().cargarRecientes(this, paginaActual + 1);
            }
        });
        paginacion.add(btnAnterior);
        paginacion.add(lblPagina);
        paginacion.add(btnSiguiente);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(lblResumen, BorderLayout.WEST);
        pie.add(paginacion, BorderLayout.EAST);
        centro.add(pie, BorderLayout.SOUTH);
        raiz.add(centro, BorderLayout.CENTER);

        // Barra inferior de navegacion
        raiz.add(new PanelNavegacion(app, Seccion.COMUNIDAD), BorderLayout.SOUTH);

        EstiloStoryboard.mostrarEn(this, raiz);

        SwingUtilities.invokeLater(() -> app.comunidad().cargarRecientes(this, 0));
    }

    /** Pide al usuario la pelicula que quiere resenar; null si cancela. */
    public PeliculaDTO pedirPelicula(List<PeliculaDTO> disponibles) {
        if (disponibles.isEmpty()) {
            mostrarError("No hay películas en cartelera para reseñar.");
            return null;
        }
        JComboBox<String> opciones = new JComboBox<>(
                disponibles.stream().map(PeliculaDTO::titulo).toArray(String[]::new));
        int respuesta = JOptionPane.showConfirmDialog(this,
                new Object[]{"¿Qué película quieres reseñar?", opciones},
                "Publicar reseña", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return respuesta == JOptionPane.OK_OPTION && opciones.getSelectedIndex() >= 0
                ? disponibles.get(opciones.getSelectedIndex()) : null;
    }

    public void ocupado(boolean cargando) {
        btnPublicar.setEnabled(!cargando);
        btnAnterior.setEnabled(!cargando && paginaActual > 0);
        btnSiguiente.setEnabled(!cargando && paginaActual + 1 < totalPaginas);
        setCursor(cargando ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    public void mostrarResenas(PaginaDTO<ResenaDTO> pagina, Map<Integer, PeliculaDTO> peliculas) {
        this.peliculas = peliculas;
        this.resenasActuales = pagina.elementos();
        this.paginaActual = pagina.pagina();
        this.totalPaginas = Math.max(1, pagina.totalPaginas());

        lblResumen.setText(pagina.total() == 1
                ? "1 reseña compartida por la comunidad"
                : pagina.total() + " reseñas compartidas por la comunidad");
        lblPagina.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
        btnAnterior.setEnabled(paginaActual > 0);
        btnSiguiente.setEnabled(paginaActual + 1 < totalPaginas);

        renderizarTarjetas();
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CinePlus · Comunidad", JOptionPane.ERROR_MESSAGE);
    }

    private void filtrarLocalmente(String texto) {
        this.filtroTexto = texto == null ? "" : texto.trim().toLowerCase();
        renderizarTarjetas();
    }

    private void renderizarTarjetas() {
        pnlLista.removeAll();
        List<ResenaDTO> visibles = filtros.aplicar(resenasActuales).stream()
                .filter(this::coincideConBusqueda)
                .toList();

        if (visibles.isEmpty()) {
            pnlLista.setLayout(new BorderLayout());
            String mensaje = resenasActuales.isEmpty()
                    ? "No hay reseñas publicadas todavía."
                    : "Ninguna reseña de esta página coincide con la búsqueda o el filtro.";
            JLabel vacio = new JLabel(mensaje);
            vacio.setForeground(Tema.MUTED);
            vacio.setBorder(new EmptyBorder(24, 4, 24, 4));
            pnlLista.add(vacio, BorderLayout.NORTH);
        } else {
            pnlLista.setLayout(new GridLayout(0, 2, 16, 16));
            pnlLista.setBorder(new EmptyBorder(0, 0, 0, 8));
            for (ResenaDTO r : visibles) {
                pnlLista.add(new TarjetaResena(
                        r, peliculas.get(r.idPelicula()), app, this::abrirResenasDePelicula));
            }
        }
        pnlLista.revalidate();
        pnlLista.repaint();
    }

    private boolean coincideConBusqueda(ResenaDTO r) {
        PeliculaDTO pelicula = peliculas.get(r.idPelicula());
        return filtroTexto.isEmpty()
                || contiene(r.tituloPelicula())
                || contiene(r.autor())
                || contiene(r.comentario())
                || (pelicula != null && contiene(pelicula.director()));
    }

    private boolean contiene(String valor) {
        return valor != null && valor.toLowerCase().contains(filtroTexto);
    }

    private void abrirResenasDePelicula(ResenaDTO r) {
        PeliculaDTO pelicula = peliculas.get(r.idPelicula());
        if (pelicula != null) {
            app.comunidad().abrirResenas(pelicula);
        } else {
            mostrarError("No fue posible cargar los datos de la película.");
        }
    }
}
