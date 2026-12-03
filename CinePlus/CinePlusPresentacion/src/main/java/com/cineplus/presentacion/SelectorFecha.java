package com.cineplus.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Selector emergente de calendario reutilizable para todos los campos de fecha
 * del proyecto (registro, filtros de historial, peliculas y funciones).
 */
public final class SelectorFecha {

    private static final DateTimeFormatter SALIDA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private static final DateTimeFormatter[] ENTRADA = {
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)
    };

    private static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final String[] DIAS_SEMANA = {
        "LU", "MA", "MI", "JU", "VI", "SÁ", "DO"
    };

    private SelectorFecha() {
    }

    /**
     * Instala el calendario en el campo de fecha de nacimiento (rango hasta hoy y
     * vista sugerida hace 18 anos cuando el campo esta vacio).
     */
    public static void instalarNacimiento(JTextField campo) {
        int hoyAnio = LocalDate.now().getYear();
        instalarEnCampoFigma(campo, false, 1920, hoyAnio, LocalDate.now().minusYears(18));
    }

    /**
     * Instala el calendario en un campo con estilo FlatLaf/Figma (por ejemplo los
     * filtros Desde y Hasta del historial).
     */
    public static void instalar(JTextField campo, boolean permitirLimpiar) {
        int hoyAnio = LocalDate.now().getYear();
        instalarEnCampoFigma(campo, permitirLimpiar, 1990, hoyAnio + 5, LocalDate.now());
    }

    /**
     * Crea el boton de calendario para una capsula de EstiloStoryboard (admin de
     * peliculas y funciones) y conecta tambien el clic sobre el propio campo.
     */
    public static JButton botonCapsula(JTextField campo, boolean permitirLimpiar) {
        int hoyAnio = LocalDate.now().getYear();
        Runnable abrir = () -> abrirDialogo(
                campo, permitirLimpiar, 1920, hoyAnio + 10, LocalDate.now());

        conectarClicCampo(campo, abrir);

        JButton boton = EstiloStoryboard.boton("", EstiloStoryboard.CAMPO_VINO);
        boton.setIcon(Tema.iconoCalendario(15, Tema.TEXTO));
        boton.setToolTipText("Abrir calendario");
        boton.getAccessibleContext().setAccessibleName("Abrir calendario");
        boton.setBorder(new EmptyBorder(2, 6, 2, 6));
        boton.addActionListener(e -> {
            if (campo.isEnabled()) {
                abrir.run();
            }
        });
        return boton;
    }

    private static void instalarEnCampoFigma(
            JTextField campo,
            boolean permitirLimpiar,
            int anioMin,
            int anioMax,
            LocalDate fechaBaseVacio) {

        Runnable abrir = () -> abrirDialogo(
                campo, permitirLimpiar, anioMin, anioMax, fechaBaseVacio);

        JButton boton = new JButton(Tema.iconoCalendario(18, Tema.TEXTO_SUAVE));
        boton.setToolTipText("Seleccionar fecha en el calendario");
        boton.getAccessibleContext().setAccessibleName("Abrir calendario");
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setFocusable(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(34, 34));
        boton.addActionListener(e -> {
            if (campo.isEnabled()) {
                abrir.run();
            }
        });

        campo.putClientProperty("JTextField.trailingComponent", boton);
        conectarClicCampo(campo, abrir);
    }

    private static void conectarClicCampo(JTextField campo, Runnable abrir) {
        campo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        campo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && campo.isEnabled() && campo.isEditable()) {
                    abrir.run();
                }
            }
        });
        campo.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, KeyEvent.ALT_DOWN_MASK), "abrirCalendario");
        campo.getActionMap().put("abrirCalendario", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (campo.isEnabled() && campo.isEditable()) {
                    abrir.run();
                }
            }
        });
    }

    private static void abrirDialogo(
            JTextField campo,
            boolean permitirLimpiar,
            int anioMin,
            int anioMax,
            LocalDate fechaBaseVacio) {

        Window padre = SwingUtilities.getWindowAncestor(campo);
        LocalDate actual = parsear(campo.getText());
        DlgCalendario dialogo = new DlgCalendario(
                padre, actual, fechaBaseVacio, permitirLimpiar, anioMin, anioMax);
        ubicarJuntoACampo(dialogo, campo, padre);
        dialogo.setVisible(true);

        if (dialogo.huboCambio()) {
            LocalDate elegida = dialogo.fechaElegida();
            campo.setText(elegida == null ? "" : elegida.format(SALIDA));
            Tema.marcarError(campo, false);
        }
    }

    private static void ubicarJuntoACampo(JDialog dialogo, JComponent campo, Window padre) {
        if (!campo.isShowing()) {
            dialogo.setLocationRelativeTo(padre);
            return;
        }
        Point p = campo.getLocationOnScreen();
        int x = p.x;
        int y = p.y + campo.getHeight() + 6;

        Rectangle pantalla = limitesPantalla(campo);
        if (x + dialogo.getWidth() > pantalla.x + pantalla.width - 8) {
            x = pantalla.x + pantalla.width - dialogo.getWidth() - 8;
        }
        if (x < pantalla.x + 8) {
            x = pantalla.x + 8;
        }
        if (y + dialogo.getHeight() > pantalla.y + pantalla.height - 8) {
            int arriba = p.y - dialogo.getHeight() - 6;
            y = arriba >= pantalla.y + 8
                    ? arriba
                    : pantalla.y + pantalla.height - dialogo.getHeight() - 8;
        }
        dialogo.setLocation(x, y);
    }

    private static Rectangle limitesPantalla(JComponent referencia) {
        GraphicsConfiguration gc = referencia.getGraphicsConfiguration();
        if (gc == null) {
            Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
            return new Rectangle(0, 0, d.width, d.height);
        }
        Rectangle bounds = gc.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        return new Rectangle(
                bounds.x + insets.left,
                bounds.y + insets.top,
                bounds.width - insets.left - insets.right,
                bounds.height - insets.top - insets.bottom);
    }

    private static LocalDate parsear(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.strip();
        for (DateTimeFormatter formato : ENTRADA) {
            try {
                return LocalDate.parse(limpio, formato);
            } catch (DateTimeParseException ignorada) {
                // Intenta el siguiente formato
            }
        }
        return null;
    }

    /** Ventana emergente modal con selector de mes, ano y cuadricula de dias. */
    private static final class DlgCalendario extends JDialog {

        private final LocalDate seleccionadaInicial;
        private YearMonth mesVisible;
        private boolean cambio;
        private LocalDate elegida;
        private boolean actualizandoCombos;

        private final JComboBox<String> cmbMes = new JComboBox<>(MESES);
        private final JComboBox<Integer> cmbAnio = new JComboBox<>();
        private final JPanel pnlDias = new JPanel(new GridLayout(6, 7, 4, 4));

        DlgCalendario(
                Window padre,
                LocalDate fechaActual,
                LocalDate fechaBaseVacio,
                boolean permitirLimpiar,
                int anioMin,
                int anioMax) {

            super(padre, "Seleccionar fecha", Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setResizable(false);

            this.seleccionadaInicial = fechaActual;
            LocalDate base = fechaActual != null
                    ? fechaActual
                    : (fechaBaseVacio != null ? fechaBaseVacio : LocalDate.now());

            int min = Math.min(anioMin, base.getYear());
            int max = Math.max(anioMax, base.getYear());
            for (int a = max; a >= min; a--) {
                cmbAnio.addItem(a);
            }
            this.mesVisible = YearMonth.from(base);

            JPanel raiz = new JPanel(new BorderLayout(0, 10));
            Tema.tarjetaConBorde(
                    raiz,
                    Tema.TARJETA_MORADA,
                    Tema.NAV_ACTIVO_BORDE,
                    16,
                    new Insets(14, 16, 14, 16));

            raiz.add(crearBarraSuperior(), BorderLayout.NORTH);
            raiz.add(crearCuerpoCalendario(), BorderLayout.CENTER);
            raiz.add(crearPie(permitirLimpiar, min, max), BorderLayout.SOUTH);

            setContentPane(raiz);
            getRootPane().registerKeyboardAction(
                    e -> dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);

            sincronizarCombos();
            pintarDias();
            pack();
        }

        boolean huboCambio() {
            return cambio;
        }

        LocalDate fechaElegida() {
            return elegida;
        }

        private JPanel crearBarraSuperior() {
            JPanel barra = new JPanel(new BorderLayout(6, 0));
            barra.setOpaque(false);

            JButton btnAnterior = botonNavegacion("◀", "Mes anterior");
            JButton btnSiguiente = botonNavegacion("▶", "Mes siguiente");

            btnAnterior.addActionListener(e -> cambiarMes(-1));
            btnSiguiente.addActionListener(e -> cambiarMes(1));

            cmbMes.setFont(Tema.fuente(Font.BOLD, 13));
            cmbMes.setPreferredSize(new Dimension(126, 32));
            cmbAnio.setFont(Tema.fuente(Font.BOLD, 13));
            cmbAnio.setPreferredSize(new Dimension(84, 32));

            cmbMes.addActionListener(e -> leerCombos());
            cmbAnio.addActionListener(e -> leerCombos());

            JPanel selectores = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            selectores.setOpaque(false);
            selectores.add(cmbMes);
            selectores.add(cmbAnio);

            barra.add(btnAnterior, BorderLayout.WEST);
            barra.add(selectores, BorderLayout.CENTER);
            barra.add(btnSiguiente, BorderLayout.EAST);
            return barra;
        }

        private JPanel crearCuerpoCalendario() {
            JPanel cuerpo = new JPanel(new BorderLayout(0, 6));
            cuerpo.setOpaque(false);

            JPanel cabeceraSemana = new JPanel(new GridLayout(1, 7, 4, 0));
            cabeceraSemana.setOpaque(false);
            for (String dia : DIAS_SEMANA) {
                JLabel lbl = new JLabel(dia, SwingConstants.CENTER);
                lbl.setFont(Tema.fuente(Font.BOLD, 12));
                lbl.setForeground(Tema.MUTED);
                lbl.setPreferredSize(new Dimension(38, 22));
                cabeceraSemana.add(lbl);
            }

            pnlDias.setOpaque(false);
            cuerpo.add(cabeceraSemana, BorderLayout.NORTH);
            cuerpo.add(pnlDias, BorderLayout.CENTER);
            return cuerpo;
        }

        private JPanel crearPie(boolean permitirLimpiar, int anioMin, int anioMax) {
            JPanel pie = new JPanel(new BorderLayout());
            pie.setOpaque(false);
            pie.setBorder(new EmptyBorder(4, 0, 0, 0));

            JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            izquierda.setOpaque(false);

            LocalDate hoy = LocalDate.now();
            if (hoy.getYear() >= anioMin && hoy.getYear() <= anioMax) {
                JButton btnHoy = new JButton("Hoy");
                Tema.botonFigma(btnHoy, Tema.VINO_OSCURO, 10);
                btnHoy.setFont(Tema.fuente(Font.BOLD, 12));
                btnHoy.setPreferredSize(new Dimension(64, 30));
                btnHoy.addActionListener(e -> elegir(hoy));
                izquierda.add(btnHoy);
            }

            if (permitirLimpiar) {
                JButton btnLimpiar = new JButton("Limpiar");
                Tema.botonSecundario(btnLimpiar);
                btnLimpiar.setFont(Tema.fuente(Font.BOLD, 12));
                btnLimpiar.setPreferredSize(new Dimension(78, 30));
                btnLimpiar.addActionListener(e -> elegir(null));
                izquierda.add(btnLimpiar);
            }

            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            derecha.setOpaque(false);
            JButton btnCancelar = new JButton("Cancelar");
            Tema.botonSecundario(btnCancelar);
            btnCancelar.setFont(Tema.fuente(Font.BOLD, 12));
            btnCancelar.setPreferredSize(new Dimension(86, 30));
            btnCancelar.addActionListener(e -> dispose());
            derecha.add(btnCancelar);

            pie.add(izquierda, BorderLayout.WEST);
            pie.add(derecha, BorderLayout.EAST);
            return pie;
        }

        private JButton botonNavegacion(String texto, String ayuda) {
            JButton b = new JButton(texto);
            Tema.botonFigma(b, Tema.CAMPO_FIGMA, 10);
            b.setFont(new Font("SansSerif", Font.BOLD, 12));
            b.setToolTipText(ayuda);
            b.setPreferredSize(new Dimension(34, 32));
            return b;
        }

        private void cambiarMes(int delta) {
            YearMonth nuevo = mesVisible.plusMonths(delta);
            Integer min = cmbAnio.getItemAt(cmbAnio.getItemCount() - 1);
            Integer max = cmbAnio.getItemAt(0);
            if (min != null && max != null
                    && (nuevo.getYear() < min || nuevo.getYear() > max)) {
                return;
            }
            mesVisible = nuevo;
            sincronizarCombos();
            pintarDias();
        }

        private void leerCombos() {
            if (actualizandoCombos) {
                return;
            }
            int mes = cmbMes.getSelectedIndex() + 1;
            Integer anio = (Integer) cmbAnio.getSelectedItem();
            if (mes >= 1 && mes <= 12 && anio != null) {
                mesVisible = YearMonth.of(anio, mes);
                pintarDias();
            }
        }

        private void sincronizarCombos() {
            actualizandoCombos = true;
            try {
                cmbMes.setSelectedIndex(mesVisible.getMonthValue() - 1);
                cmbAnio.setSelectedItem(mesVisible.getYear());
            } finally {
                actualizandoCombos = false;
            }
        }

        private void pintarDias() {
            pnlDias.removeAll();
            LocalDate primero = mesVisible.atDay(1);
            int desplazamiento = primero.getDayOfWeek().getValue() - 1; // Lunes = 0
            int diasEnMes = mesVisible.lengthOfMonth();
            LocalDate hoy = LocalDate.now();

            for (int celda = 0; celda < 42; celda++) {
                int numeroDia = celda - desplazamiento + 1;
                if (numeroDia < 1 || numeroDia > diasEnMes) {
                    JLabel vacio = new JLabel("");
                    vacio.setPreferredSize(new Dimension(38, 34));
                    pnlDias.add(vacio);
                    continue;
                }

                LocalDate fecha = mesVisible.atDay(numeroDia);
                JButton btnDia = new JButton(String.valueOf(numeroDia));
                btnDia.setPreferredSize(new Dimension(38, 34));
                btnDia.setMargin(new Insets(0, 0, 0, 0));

                boolean esSeleccionada = fecha.equals(seleccionadaInicial);
                boolean esHoy = fecha.equals(hoy);

                if (esSeleccionada) {
                    Tema.botonFigma(btnDia, Tema.VINO_BRILLANTE, 10);
                    btnDia.setFont(Tema.fuente(Font.BOLD, 13));
                    btnDia.setForeground(Color.WHITE);
                } else {
                    Tema.botonFigma(btnDia, new Color(0x2b2033), 10);
                    btnDia.setFont(Tema.fuente(esHoy ? Font.BOLD : Font.PLAIN, 13));
                    btnDia.setForeground(esHoy ? Tema.ROJO_CONFIRMACION : Tema.TEXTO);
                    if (esHoy) {
                        btnDia.setBorderPainted(true);
                        btnDia.setBorder(BorderFactory.createLineBorder(Tema.ROJO_PRO, 1, true));
                    }
                }

                btnDia.addActionListener(e -> elegir(fecha));
                pnlDias.add(btnDia);
            }

            pnlDias.revalidate();
            pnlDias.repaint();
        }

        private void elegir(LocalDate fecha) {
            this.elegida = fecha;
            this.cambio = true;
            dispose();
        }
    }
}
