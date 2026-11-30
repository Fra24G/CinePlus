package com.cineplus.presentacion;

import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.ResenaDTO;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Tarjeta del muro de Comunidad (storyboard, pantalla 10): ficha de la pelicula
 * arriba, poster a la izquierda y calificacion, comentario, fecha y autor.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class TarjetaResena extends EstiloStoryboard.Redondeado {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TarjetaResena(ResenaDTO resena, PeliculaDTO pelicula, CoordinadorAplicacion app,
            Consumer<ResenaDTO> alSeleccionarPelicula) {
        super(EstiloStoryboard.PANEL_AZUL, EstiloStoryboard.BORDE, 22);
        setLayout(new BorderLayout(14, 12));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setPreferredSize(new Dimension(400, 270));

        String ficha = ficha(resena, pelicula);
        JLabel lblFicha = EstiloStoryboard.etiqueta(ficha, Font.BOLD, 15, Tema.TEXTO);
        lblFicha.setHorizontalAlignment(SwingConstants.CENTER);
        lblFicha.setToolTipText(ficha);
        lblFicha.setPreferredSize(new Dimension(10, 24));
        add(lblFicha, BorderLayout.NORTH);

        JPanel columnaPoster = new JPanel(new BorderLayout());
        columnaPoster.setOpaque(false);
        columnaPoster.add(TarjetaPelicula.miniatura(pelicula, app, 130, 195), BorderLayout.NORTH);
        add(columnaPoster, BorderLayout.WEST);

        JPanel detalle = new JPanel(new BorderLayout(0, 10));
        detalle.setOpaque(false);

        JLabel lblEstrellas = new JLabel(IconoEstrellas.calificacion(resena.calificacion(), 20));
        lblEstrellas.setToolTipText("Calificación: " + resena.calificacion() + " de 5");
        lblEstrellas.getAccessibleContext().setAccessibleName(lblEstrellas.getToolTipText());
        detalle.add(lblEstrellas, BorderLayout.NORTH);

        // El comentario completo se ve al pasar el mouse o al abrir la pelicula
        String comentario = resena.comentario() == null ? "" : resena.comentario();
        String corto = comentario.length() > 170
                ? comentario.substring(0, 167).strip() + "..." : comentario;
        JTextPane texto = EstiloStoryboard.parrafo(corto, true, Tema.TEXTO, 13);
        texto.setPreferredSize(new Dimension(10, 10));
        detalle.add(texto, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setOpaque(false);
        pie.add(EstiloStoryboard.etiqueta(
                resena.fecha() != null ? resena.fecha().format(FORMATO_FECHA) : "",
                Font.BOLD, 13, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        JLabel autor = EstiloStoryboard.etiqueta(resena.autor(), Font.BOLD, 14, Tema.TEXTO);
        autor.setHorizontalAlignment(SwingConstants.RIGHT);
        pie.add(autor, BorderLayout.CENTER);
        detalle.add(pie, BorderLayout.SOUTH);
        add(detalle, BorderLayout.CENTER);

        if (alSeleccionarPelicula != null && resena.idPelicula() != null) {
            MouseAdapter abrir = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alSeleccionarPelicula.accept(resena);
                }
            };
            // El texto y las etiquetas con ayuda reciben el mouse, por eso tambien escuchan
            for (java.awt.Component c : new java.awt.Component[]{this, lblFicha, lblEstrellas, texto}) {
                c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                c.addMouseListener(abrir);
            }
            texto.setToolTipText("Ver todas las reseñas de esta película");
        }
    }

    private static String ficha(ResenaDTO resena, PeliculaDTO pelicula) {
        StringBuilder ficha = new StringBuilder(
                resena.tituloPelicula() == null ? "" : resena.tituloPelicula());
        if (pelicula != null && pelicula.fechaEstreno() != null) {
            ficha.append(" - ").append(pelicula.fechaEstreno().getYear());
        }
        if (pelicula != null && pelicula.director() != null && !pelicula.director().isBlank()) {
            ficha.append(" - ").append(pelicula.director());
        }
        return ficha.toString();
    }
}
