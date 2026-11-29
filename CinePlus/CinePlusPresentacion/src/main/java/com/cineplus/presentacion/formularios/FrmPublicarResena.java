/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cineplus.presentacion.formularios;

import com.cineplus.dto.NuevaResenaDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.presentacion.CoordinadorAplicacion;
import com.cineplus.presentacion.EstiloStoryboard;
import com.cineplus.presentacion.TarjetaPelicula;
import com.cineplus.presentacion.IconoEstrellas;
import com.cineplus.presentacion.PanelEncabezado;
import com.cineplus.presentacion.PanelNavegacion;
import com.cineplus.presentacion.Seccion;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Pantalla F16: formulario para redactar y publicar una nueva resena.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmPublicarResena extends JFrame {

    private final CoordinadorAplicacion app;
    private final PeliculaDTO pelicula;

    private final JButton[] btnEstrellas = new JButton[5];
    private final JLabel lblCalificacion = new JLabel("Calificación: 5 / 5");
    private final JTextArea txtComentario = new JTextArea(6, 30) {
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            // Texto de ejemplo mientras no se ha escrito nada
            if (getText().isEmpty()) {
                g.setColor(Tema.TEXTO_SUAVE);
                g.setFont(getFont());
                g.drawString("Escribe tu reseña aquí...",
                        getInsets().left, getInsets().top + g.getFontMetrics().getAscent());
            }
        }
    };
    private javax.swing.JPanel cajaComentario;
    private final JLabel lblContador = new JLabel("0 / 500 caracteres (mínimo 10)");
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnCancelar = 
            EstiloStoryboard.boton("Volver", EstiloStoryboard.BOTON_GRIS);
    private final JButton btnPublicar = 
            EstiloStoryboard.boton("Publicar reseña", EstiloStoryboard.BOTON_ROJO);

    private int calificacionSeleccionada = 5;

    public FrmPublicarResena(CoordinadorAplicacion app, PeliculaDTO pelicula) {
        this.app = app;
        this.pelicula = pelicula;

        setTitle("CinePlus · Publicar Reseña");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.FONDO);

        JPanel cabecera = new JPanel(new BorderLayout(0, 18));
        cabecera.setOpaque(false);
        cabecera.add(EstiloStoryboard.encabezadoCliente(new PanelEncabezado((String t) -> { })),
                BorderLayout.NORTH);
        JLabel lblTitulo = new JLabel("Tu Reseña:");
        Tema.titulo(lblTitulo);
        cabecera.add(lblTitulo, BorderLayout.SOUTH);
        raiz.add(cabecera, BorderLayout.NORTH);

        // Tarjeta: poster a la izquierda y formulario a la derecha
        JPanel tarjeta = new EstiloStoryboard.Redondeado(
                EstiloStoryboard.PANEL_AZUL, EstiloStoryboard.BORDE, 22);
        tarjeta.setLayout(new BorderLayout(18, 0));
        tarjeta.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel columnaPoster = new JPanel(new BorderLayout());
        columnaPoster.setOpaque(false);
        columnaPoster.add(TarjetaPelicula.miniatura(pelicula, app, 210, 315), BorderLayout.NORTH);
        tarjeta.add(columnaPoster, BorderLayout.WEST);

        JPanel formulario = new JPanel(new BorderLayout(0, 10));
        formulario.setOpaque(false);

        JPanel superior = new JPanel(new BorderLayout(0, 8));
        superior.setOpaque(false);
        JLabel lblPelicula = EstiloStoryboard.etiqueta(
                nombreCompleto(pelicula), Font.BOLD, 16, Tema.TEXTO);
        lblPelicula.setHorizontalAlignment(SwingConstants.CENTER);
        lblPelicula.setPreferredSize(new Dimension(10, 24));
        superior.add(lblPelicula, BorderLayout.NORTH);

        // Selector de estrellas
        JPanel filaEstrellas = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        filaEstrellas.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            final int valor = i + 1;
            JButton estrella = new JButton();
            String ayuda = valor == 1 ? "1 estrella" : valor + " estrellas";
            estrella.setToolTipText(ayuda);
            estrella.getAccessibleContext().setAccessibleName(ayuda);
            estrella.setMargin(new Insets(2, 2, 2, 2));
            estrella.setBorderPainted(false);
            estrella.setContentAreaFilled(false);
            estrella.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            estrella.addActionListener(e -> seleccionarEstrellas(valor));
            btnEstrellas[i] = estrella;
            filaEstrellas.add(estrella);
        }
        lblCalificacion.setForeground(Tema.TEXTO_SUAVE);
        lblCalificacion.setBorder(new EmptyBorder(0, 10, 0, 0));
        filaEstrellas.add(lblCalificacion);
        superior.add(filaEstrellas, BorderLayout.SOUTH);
        formulario.add(superior, BorderLayout.NORTH);

        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        txtComentario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtComentario.setCaretColor(Tema.TEXTO);
        txtComentario.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarContador();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarContador();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarContador();
            }
        });
        cajaComentario = EstiloStoryboard.capsula(
                EstiloStoryboard.scroll(txtComentario), EstiloStoryboard.BURBUJA);
        txtComentario.setOpaque(false);
        txtComentario.setForeground(Tema.TEXTO);
        txtComentario.setBorder(new EmptyBorder(8, 8, 8, 8));
        formulario.add(cajaComentario, BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(10, 0));
        inferior.setOpaque(false);
        JPanel avisos = new JPanel(new GridLayout(2, 1));
        avisos.setOpaque(false);
        lblContador.setForeground(Tema.MUTED);
        lblContador.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(Tema.ERROR);
        avisos.add(lblContador);
        avisos.add(lblError);
        inferior.add(avisos, BorderLayout.CENTER);

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        filaBotones.setOpaque(false);
        btnCancelar.addActionListener(e -> {
            if (pelicula != null) {
                app.comunidad().abrirResenas(pelicula);
            } else {
                app.comunidad().abrir();
            }
        });
        btnPublicar.addActionListener(e -> enviarResena());
        filaBotones.add(btnCancelar);
        filaBotones.add(btnPublicar);
        inferior.add(filaBotones, BorderLayout.EAST);
        formulario.add(inferior, BorderLayout.SOUTH);

        tarjeta.add(formulario, BorderLayout.CENTER);
        tarjeta.setPreferredSize(new Dimension(800, 345));

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(tarjeta, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(new PanelNavegacion(app, Seccion.COMUNIDAD), BorderLayout.SOUTH);

        seleccionarEstrellas(5);
        EstiloStoryboard.mostrarEn(this, raiz);
    }

    private static String nombreCompleto(PeliculaDTO pelicula) {
        if (pelicula == null) {
            return "Película seleccionada";
        }
        String nombre = pelicula.titulo();
        if (pelicula.fechaEstreno() != null) {
            nombre += " - " + pelicula.fechaEstreno().getYear();
        }
        if (pelicula.director() != null && !pelicula.director().isBlank()) {
            nombre += " - " + pelicula.director();
        }
        return nombre;
    }

    private void seleccionarEstrellas(int valor) {
        this.calificacionSeleccionada = valor;
        for (int i = 0; i < 5; i++) {
            IconoEstrellas icono = IconoEstrellas.una(i < valor, 30);
            btnEstrellas[i].setIcon(icono);
            btnEstrellas[i].setDisabledIcon(icono);
        }
        lblCalificacion.setText("Calificación: " + valor + " / 5");
    }

    private void actualizarContador() {
        int longitud = txtComentario.getText().trim().length();
        lblContador.setText(longitud + " / 500 caracteres (mínimo 10)");
        lblContador.setForeground(longitud > 500 ? Tema.ERROR : Tema.MUTED);
        lblError.setText(" ");
    }

    private void enviarResena() {
        if (pelicula == null) {
            mostrarError("No se seleccionó ninguna película para reseñar.");
            return;
        }
        NuevaResenaDTO dto = new NuevaResenaDTO(
                pelicula.idPelicula(),
                pelicula.idExterno(),
                calificacionSeleccionada,
                txtComentario.getText());
        app.comunidad().publicar(this, dto);
    }

    public void ocupado(boolean cargando) {
        btnPublicar.setEnabled(!cargando);
        btnCancelar.setEnabled(!cargando);
        txtComentario.setEnabled(!cargando);
        for (JButton estrella : btnEstrellas) {
            estrella.setEnabled(!cargando);
        }
        setCursor(cargando ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        txtComentario.requestFocusInWindow();
    }
}
