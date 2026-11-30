package com.cineplus.presentacion;

import com.cineplus.dto.ResenaDTO;
import java.awt.Font;
import java.util.Comparator;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;

/**
 * Menu "Filtros" de las pantallas de resenas. Actua sobre las resenas de la
 * pagina que se esta mostrando.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class MenuFiltros {

    private final JButton boton = new JButton("Filtros");
    private int estrellas;
    private boolean mejoresPrimero;

    public MenuFiltros(Runnable alCambiar) {
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setFont(Tema.fuente(Font.BOLD, 15));
        boton.setForeground(Tema.TEXTO);
        boton.setToolTipText("Filtrar las reseñas de esta página");

        JPopupMenu menu = new JPopupMenu();
        ButtonGroup calificaciones = new ButtonGroup();
        for (int valor = 0; valor <= 5; valor++) {
            int elegido = valor;
            String texto = valor == 0 ? "Todas las calificaciones"
                    : valor == 1 ? "Solo 1 estrella" : "Solo " + valor + " estrellas";
            JRadioButtonMenuItem opcion = new JRadioButtonMenuItem(texto, valor == 0);
            opcion.addActionListener(e -> {
                estrellas = elegido;
                alCambiar.run();
            });
            calificaciones.add(opcion);
            menu.add(opcion);
        }
        menu.addSeparator();
        ButtonGroup orden = new ButtonGroup();
        for (boolean mejores : new boolean[]{false, true}) {
            JRadioButtonMenuItem opcion = new JRadioButtonMenuItem(
                    mejores ? "Mejor calificadas primero" : "Más recientes primero", !mejores);
            opcion.addActionListener(e -> {
                mejoresPrimero = mejores;
                alCambiar.run();
            });
            orden.add(opcion);
            menu.add(opcion);
        }
        boton.addActionListener(e -> menu.show(boton, 0, boton.getHeight()));
    }

    public JButton boton() {
        return boton;
    }

    public List<ResenaDTO> aplicar(List<ResenaDTO> resenas) {
        List<ResenaDTO> resultado = resenas.stream()
                .filter(r -> estrellas == 0 || r.calificacion() == estrellas)
                .toList();
        if (!mejoresPrimero) {
            return resultado;
        }
        // sorted es estable: entre iguales se conserva el orden por fecha
        return resultado.stream()
                .sorted(Comparator.comparingInt(ResenaDTO::calificacion).reversed())
                .toList();
    }
}
