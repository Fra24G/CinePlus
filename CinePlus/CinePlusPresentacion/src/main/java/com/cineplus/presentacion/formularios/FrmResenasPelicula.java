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
import com.cineplus.presentacion.IconoEstrellas;
import com.cineplus.presentacion.PanelEncabezado;
import com.cineplus.presentacion.PanelNavegacion;
import com.cineplus.presentacion.Seccion;
import com.cineplus.presentacion.TarjetaPelicula;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla F16: detalle de una pelicula y listado paginado de sus resenas.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmResenasPelicula extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CoordinadorAplicacion app;
    private final PeliculaDTO pelicula;

    private final JPanel pnlLista = new EstiloStoryboard.PanelAjustable();
    private final MenuFiltros filtros = new MenuFiltros(this::renderizarTarjetas);
    private final JLabel lblResumen = new JLabel("Cargando reseñas...");
    private final JLabel lblPagina = new JLabel("Página 1 de 1");
    private final JButton btnAnterior = EstiloStoryboard.boton("<", EstiloStoryboard.CAMPO_VINO);
    private final JButton btnSiguiente = EstiloStoryboard.boton(">", EstiloStoryboard.CAMPO_VINO);
    private final JButton btnEscribir = 
            EstiloStoryboard.boton("Publicar reseña", EstiloStoryboard.BOTON_ROJO);

    private List<ResenaDTO> resenasActuales = List.of();
    private String filtroTexto = "";
    private int paginaActual = 0;
    private int totalPaginas = 1;

    public FrmResenasPelicula(CoordinadorAplicacion app, PeliculaDTO pelicula) {
        this.app = app;
        this.pelicula = pelicula;

        setTitle("CinePlus · Reseñas de " + (pelicula != null ? pelicula.titulo() : "Película"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.FONDO);

        raiz.add(EstiloStoryboard.encabezadoCliente(
                new PanelEncabezado(this::filtrarLocalmente)), BorderLayout.NORTH);

        // Panel grande: titulo y acciones arriba, pelicula a la izquierda y resenas a la derecha
        JPanel contenedor = new EstiloStoryboard.Redondeado(EstiloStoryboard.PANEL_AZUL, null, 24);
        contenedor.setLayout(new BorderLayout(0, 14));
        contenedor.setBorder(new EmptyBorder(14, 18, 12, 18));

        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setOpaque(false);
        JLabel lblTitulo = new JLabel("Todas las reseñas de:");
        Tema.titulo(lblTitulo);
        barraTitulo.add(lblTitulo, BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        btnEscribir.addActionListener(e -> app.comunidad().abrirPublicar(pelicula));
        acciones.add(btnEscribir);
        acciones.add(filtros.boton());
        barraTitulo.add(acciones, BorderLayout.EAST);
        contenedor.add(barraTitulo, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(20, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearPanelPelicula(), BorderLayout.WEST);
        cuerpo.add(crearPanelResenas(), BorderLayout.CENTER);
        contenedor.add(cuerpo, BorderLayout.CENTER);
        raiz.add(contenedor, BorderLayout.CENTER);

        // Barra inferior de navegacion
        raiz.add(new PanelNavegacion(app, Seccion.COMUNIDAD), BorderLayout.SOUTH);

        EstiloStoryboard.mostrarEn(this, raiz);

        SwingUtilities.invokeLater(() -> app.comunidad().cargarResenas(this, pelicula, 0));
    }

    private JPanel crearPanelPelicula() {
        JPanel lateral = new JPanel(new BorderLayout(0, 12));
        lateral.setOpaque(false);
        lateral.setPreferredSize(new Dimension(320, 0));
        if (pelicula == null) {
            return lateral;
        }

        JPanel ficha = new EstiloStoryboard.Redondeado(EstiloStoryboard.BURBUJA, null, 18);
        ficha.setLayout(new BorderLayout(12, 0));
        ficha.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel columnaPoster = new JPanel(new BorderLayout());
        columnaPoster.setOpaque(false);
        columnaPoster.add(TarjetaPelicula.miniatura(pelicula, app, 100, 148), BorderLayout.NORTH);
        ficha.add(columnaPoster, BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        String anio = pelicula.fechaEstreno() != null
                ? " - " + pelicula.fechaEstreno().getYear() : "";
        agregarDato(textos, pelicula.titulo() + anio, Font.BOLD, 15, Tema.TEXTO);
        agregarDato(textos, pelicula.director(), Font.BOLD, 14, Tema.TEXTO_SUAVE);
        agregarDato(textos, pelicula.genero(), Font.PLAIN, 13, Tema.MUTED);
        String duracion = pelicula.duracionMinutos() > 0
                ? pelicula.duracionMinutos() + " min" : "";
        String clasificacion = pelicula.clasificacion() == null ? "" : pelicula.clasificacion();
        agregarDato(textos, clasificacion.isBlank() || duracion.isEmpty()
                ? clasificacion + duracion : clasificacion + " · " + duracion,
                Font.PLAIN, 13, Tema.MUTED);
        ficha.add(textos, BorderLayout.CENTER);
        ficha.setPreferredSize(new Dimension(320, 170));
        lateral.add(ficha, BorderLayout.NORTH);

        if (pelicula.sinopsis() != null && !pelicula.sinopsis().isBlank()) {
            JTextPane sinopsis = EstiloStoryboard.parrafo(pelicula.sinopsis(), false, Tema.MUTED, 12);
            JPanel envoltura = new EstiloStoryboard.PanelAjustable();
            envoltura.setLayout(new BorderLayout());
            envoltura.add(sinopsis);
            lateral.add(EstiloStoryboard.scroll(envoltura), BorderLayout.CENTER);
        }
        return lateral;
    }

    private JPanel crearPanelResenas() {
        JPanel derecho = new JPanel(new BorderLayout(0, 8));
        derecho.setOpaque(false);

        pnlLista.setLayout(new BoxLayout(pnlLista, BoxLayout.Y_AXIS));
        derecho.add(EstiloStoryboard.scroll(pnlLista), BorderLayout.CENTER);

        // Paginacion
        JPanel paginacion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        paginacion.setOpaque(false);
        lblPagina.setForeground(Tema.MUTED);
        lblResumen.setForeground(Tema.MUTED);

        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                app.comunidad().cargarResenas(this, pelicula, paginaActual - 1);
            }
        });
        btnSiguiente.addActionListener(e -> {
            if (paginaActual + 1 < totalPaginas) {
                app.comunidad().cargarResenas(this, pelicula, paginaActual + 1);
            }
        });

        paginacion.add(btnAnterior);
        paginacion.add(lblPagina);
        paginacion.add(btnSiguiente);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(lblResumen, BorderLayout.WEST);
        pie.add(paginacion, BorderLayout.EAST);
        derecho.add(pie, BorderLayout.SOUTH);

        return derecho;
    }

    public void ocupado(boolean cargando) {
        btnEscribir.setEnabled(!cargando);
        btnAnterior.setEnabled(!cargando && paginaActual > 0);
        btnSiguiente.setEnabled(!cargando && paginaActual + 1 < totalPaginas);
        setCursor(cargando ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    public void mostrarResenas(PaginaDTO<ResenaDTO> pagina) {
        this.resenasActuales = pagina.elementos();
        this.paginaActual = pagina.pagina();
        this.totalPaginas = Math.max(1, pagina.totalPaginas());

        lblResumen.setText(pagina.total() == 1
                ? "1 reseña publicada"
                : pagina.total() + " reseñas publicadas");
        lblPagina.setText("Página " + (paginaActual + 1) + " de " + totalPaginas);
        btnAnterior.setEnabled(paginaActual > 0);
        btnSiguiente.setEnabled(paginaActual + 1 < totalPaginas);

        renderizarTarjetas();
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "CinePlus", JOptionPane.ERROR_MESSAGE);
    }

    private void filtrarLocalmente(String texto) {
        this.filtroTexto = texto == null ? "" : texto.trim().toLowerCase();
        renderizarTarjetas();
    }

    private void renderizarTarjetas() {
        pnlLista.removeAll();
        List<ResenaDTO> visibles = filtros.aplicar(resenasActuales).stream()
                .filter(r -> filtroTexto.isEmpty()
                        || (r.autor() != null && r.autor().toLowerCase().contains(filtroTexto))
                        || (r.comentario() != null && r.comentario().toLowerCase().contains(filtroTexto)))
                .toList();

        if (visibles.isEmpty()) {
            JLabel vacio = new JLabel(resenasActuales.isEmpty()
                    ? "Aún no hay reseñas. ¡Sé el primero en opinar!"
                    : "Ninguna reseña de esta página coincide.");
            vacio.setForeground(Tema.MUTED);
            vacio.setBorder(new EmptyBorder(24, 4, 24, 4));
            pnlLista.add(vacio);
        } else {
            for (ResenaDTO r : visibles) {
                pnlLista.add(crearFilaResena(r));
                pnlLista.add(Box.createVerticalStrut(12));
            }
        }
        pnlLista.revalidate();
        pnlLista.repaint();
    }

    /** Avatar y usuario a la izquierda; burbuja con estrellas, comentario y fecha. */
    private JPanel crearFilaResena(ResenaDTO r) {
        JPanel fila = new JPanel(new BorderLayout(12, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel usuario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 18));
        usuario.setOpaque(false);
        usuario.setPreferredSize(new Dimension(170, 80));
        usuario.add(EstiloStoryboard.avatar(40));
        JLabel nombre = EstiloStoryboard.etiqueta(r.autor(), Font.BOLD, 14, Tema.TEXTO);
        nombre.setToolTipText(r.autor());
        nombre.setPreferredSize(new Dimension(110, 22));
        usuario.add(nombre);
        fila.add(usuario, BorderLayout.WEST);

        JPanel burbuja = new EstiloStoryboard.Redondeado(EstiloStoryboard.BURBUJA, null, 18);
        burbuja.setLayout(new BorderLayout(0, 6));
        burbuja.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel estrellas = new JLabel(
                IconoEstrellas.calificacion(r.calificacion(), 16), SwingConstants.CENTER);
        estrellas.getAccessibleContext().setAccessibleName(
                "Calificación: " + r.calificacion() + " de 5");
        burbuja.add(estrellas, BorderLayout.NORTH);

        // Alto segun el largo del comentario (unos 36 caracteres por linea en la ventana minima)
        String comentario = r.comentario() == null ? "" : r.comentario();
        int lineas = (int) comentario.lines()
                .mapToInt(linea -> 1 + linea.length() / 36).sum();
        JTextPane texto = EstiloStoryboard.parrafo(comentario, true, Tema.TEXTO, 13);
        texto.setPreferredSize(new Dimension(10, Math.max(1, lineas) * 19 + 4));
        burbuja.add(texto, BorderLayout.CENTER);

        String fechaStr = r.fecha() != null ? r.fecha().format(FORMATO_FECHA) : "";
        burbuja.add(EstiloStoryboard.etiqueta(fechaStr, Font.BOLD, 12, Tema.TEXTO_SUAVE),
                BorderLayout.SOUTH);
        fila.add(burbuja, BorderLayout.CENTER);
        return fila;
    }

    private static void agregarDato(JPanel panel, String texto, int estilo, int tamano,
            java.awt.Color color) {
        if (texto == null || texto.isBlank()) {
            return;
        }
        JLabel dato = EstiloStoryboard.etiqueta(texto, estilo, tamano, color);
        dato.setToolTipText(texto);
        panel.add(dato);
        panel.add(Box.createVerticalStrut(6));
    }
}
