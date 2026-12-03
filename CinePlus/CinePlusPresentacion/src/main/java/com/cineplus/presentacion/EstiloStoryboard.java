package com.cineplus.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

/**
 * Piezas visuales del storyboard que comparten las pantallas de Comunidad y
 * Administracion.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class EstiloStoryboard {

    public static final Color PANEL_AZUL = new Color(0x1b1430);
    public static final Color BURBUJA = new Color(0x262045);
    public static final Color PANEL_VINO = new Color(0x1f1018);
    public static final Color CAMPO_VINO = new Color(0x3d1118);
    public static final Color BORDE = new Color(0x33263d);
    public static final Color BOTON_ROJO = new Color(0x5c141c);
    public static final Color BOTON_GRIS = new Color(0x433d41);
    public static final Color BOTON_VERDE = new Color(0x3f5c32);
    public static final Color ESTADO_VERDE = new Color(0x4f7a3c);
    public static final Color ESTADO_ROJO = new Color(0x9c1c22);

    private EstiloStoryboard() {
    }

    /** Pone el contenido en la ventana con los margenes y el tamano comunes. */
    public static void mostrarEn(JFrame ventana, JPanel contenido) {
        JPanel marco = new JPanel(new BorderLayout());
        marco.setBackground(Tema.FONDO);
        marco.add(contenido, BorderLayout.CENTER);
        ventana.setContentPane(marco);
        Tema.preparar(ventana);
        contenido.setBorder(new EmptyBorder(16, 26, 10, 26));
        ventana.setSize(1100, 720);
        ventana.setLocationRelativeTo(null);
        ventana.setExtendedState(ventana.getExtendedState() | JFrame.MAXIMIZED_BOTH);
    }

    /** Encabezado comun del cliente con el logo "CinePLUS+" del storyboard. */
    public static PanelEncabezado encabezadoCliente(PanelEncabezado encabezado) {
        for (java.awt.Component hijo : encabezado.getComponents()) {
            if (hijo instanceof JLabel logo && "CinePLUS".equals(logo.getText())) {
                logo.setText("CinePLUS+");
            }
        }
        return encabezado;
    }

    public static JLabel etiqueta(String texto, int estilo, int tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        // Evita que un texto que empiece con <html> (por ejemplo un nombre) se interprete
        etiqueta.putClientProperty("html.disable", Boolean.TRUE);
        etiqueta.setText(texto);
        etiqueta.setFont(Tema.fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    /** Parrafo centrado de varias lineas (comentarios y sinopsis). */
    public static JTextPane parrafo(String texto, boolean centrado, Color color, int tamano) {
        JTextPane area = new JTextPane();
        area.setText(texto == null ? "" : texto);
        if (centrado) {
            SimpleAttributeSet centro = new SimpleAttributeSet();
            StyleConstants.setAlignment(centro, StyleConstants.ALIGN_CENTER);
            area.getStyledDocument().setParagraphAttributes(
                    0, area.getStyledDocument().getLength(), centro, false);
        }
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setForeground(color);
        area.setFont(new Font("Segoe UI", Font.PLAIN, tamano));
        return area;
    }

    /** Boton redondeado de color solido. */
    public static JButton boton(String texto, Color fondo) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Color base = !isEnabled() ? fondo.darker()
                        : getModel().isRollover() || isFocusOwner()
                        ? Tema.aclarar(fondo, 0.12f) : fondo;
                pintarRedondo(this, g, base, null, 14);
                super.paintComponent(g);
            }
        };
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setRolloverEnabled(true);
        boton.setBorder(new EmptyBorder(8, 18, 8, 18));
        boton.setFont(Tema.fuente(Font.BOLD, 14));
        boton.setForeground(new Color(0xf3ecef));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /** Envuelve un control en una capsula redondeada (campos de los formularios). */
    public static Redondeado capsula(JComponent control, Color fondo) {
        Redondeado capsula = new Redondeado(fondo, null, 14);
        capsula.setLayout(new BorderLayout(6, 0));
        capsula.setBorder(new EmptyBorder(2, 6, 2, 6));
        control.setOpaque(false);
        control.setBackground(fondo);
        control.setForeground(Tema.TEXTO);
        control.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        capsula.add(control, BorderLayout.CENTER);
        return capsula;
    }

    /** Scroll transparente y sin borde, solo vertical. */
    public static JScrollPane scroll(JComponent contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    /** Circulo gris con una silueta, como el avatar del storyboard. */
    public static JComponent avatar(int diametro) {
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D lienzo = (Graphics2D) g.create();
                try {
                    lienzo.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    lienzo.setColor(new Color(0x2e2833));
                    lienzo.fillOval(0, 0, diametro, diametro);
                    lienzo.clip(new java.awt.geom.Ellipse2D.Double(0, 0, diametro, diametro));
                    lienzo.setColor(new Color(0x6d6672));
                    int cabeza = diametro * 36 / 100;
                    lienzo.fillOval((diametro - cabeza) / 2, diametro * 20 / 100, cabeza, cabeza);
                    lienzo.fillOval(diametro * 18 / 100, diametro * 62 / 100,
                            diametro * 64 / 100, diametro * 55 / 100);
                } finally {
                    lienzo.dispose();
                }
            }
        };
        avatar.setPreferredSize(new Dimension(diametro, diametro));
        return avatar;
    }

    private static void pintarRedondo(JComponent c, Graphics g, Color fondo, Color borde, int arco) {
        Graphics2D lienzo = (Graphics2D) g.create();
        try {
            lienzo.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            lienzo.setColor(fondo);
            lienzo.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arco, arco);
            if (borde != null) {
                lienzo.setColor(borde);
                lienzo.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arco, arco);
            }
        } finally {
            lienzo.dispose();
        }
    }

    /** Panel con esquinas redondeadas. */
    public static class Redondeado extends JPanel {

        private final Color fondo;
        private final Color borde;
        private final int arco;

        public Redondeado(Color fondo, Color borde, int arco) {
            this.fondo = fondo;
            this.borde = borde;
            this.arco = arco;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            pintarRedondo(this, g, fondo, borde, arco);
            super.paintComponent(g);
        }
    }

    /** Lista para un scroll vertical: siempre usa el ancho disponible. */
    public static class PanelAjustable extends JPanel implements Scrollable {

        public PanelAjustable() {
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle area, int orientacion, int direccion) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle area, int orientacion, int direccion) {
            return SwingConstants.VERTICAL == orientacion ? area.height : area.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
