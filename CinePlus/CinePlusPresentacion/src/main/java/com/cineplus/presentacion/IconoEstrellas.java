package com.cineplus.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Estrellas dibujadas con Java2D, para no depender de que la fuente tenga los
 * caracteres de estrella. Las primeras "llenas" van rellenas de dorado y el
 * resto solo con contorno.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class IconoEstrellas implements Icon {

    private static final Color ORO = new Color(0xe5a93c);
    private static final int SEPARACION = 3;

    private final int llenas;
    private final int total;
    private final int tamano;

    /** Calificacion de 0 a 5 mostrada con cinco estrellas. */
    public static IconoEstrellas calificacion(int puntos, int tamano) {
        return new IconoEstrellas(Math.max(0, Math.min(5, puntos)), 5, tamano);
    }

    /** Una sola estrella, rellena o vacia (para el selector). */
    public static IconoEstrellas una(boolean llena, int tamano) {
        return new IconoEstrellas(llena ? 1 : 0, 1, tamano);
    }

    private IconoEstrellas(int llenas, int total, int tamano) {
        this.llenas = llenas;
        this.total = total;
        this.tamano = tamano;
    }

    @Override
    public void paintIcon(Component componente, Graphics graficos, int x, int y) {
        Graphics2D lienzo = (Graphics2D) graficos.create();
        try {
            lienzo.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            lienzo.setRenderingHint(
                    RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            lienzo.setStroke(new BasicStroke(Math.max(1.2f, tamano / 14f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < total; i++) {
                Path2D estrella = crearEstrella(x + i * (tamano + SEPARACION), y, tamano);
                boolean llena = i < llenas;
                lienzo.setColor(llena ? ORO : Tema.MUTED);
                if (llena) {
                    lienzo.fill(estrella);
                }
                lienzo.draw(estrella);
            }
        } finally {
            lienzo.dispose();
        }
    }

    private static Path2D crearEstrella(double x, double y, double lado) {
        double centroX = x + lado / 2;
        double centroY = y + lado * 0.53;
        double radioExterior = lado * 0.48;
        double radioInterior = radioExterior * 0.45;
        Path2D figura = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angulo = -Math.PI / 2 + i * Math.PI / 5;
            double radio = i % 2 == 0 ? radioExterior : radioInterior;
            double px = centroX + radio * Math.cos(angulo);
            double py = centroY + radio * Math.sin(angulo);
            if (i == 0) {
                figura.moveTo(px, py);
            } else {
                figura.lineTo(px, py);
            }
        }
        figura.closePath();
        return figura;
    }

    @Override
    public int getIconWidth() {
        return total * tamano + (total - 1) * SEPARACION;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }
}
