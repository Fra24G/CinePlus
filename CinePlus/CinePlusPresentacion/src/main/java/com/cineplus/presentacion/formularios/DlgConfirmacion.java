package com.cineplus.presentacion.formularios;

import com.cineplus.presentacion.Tema;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Ventana emergente modal de confirmacion ("¡Se realizo la operacion con exito!",
 * "¡Ya eres Pro! Bienvenido", "¡Cartelera actualizada!") con boton Aceptar y
 * cierre automatico por cuenta regresiva.
 */
public class DlgConfirmacion extends JDialog {

    private static final int SEGUNDOS = 4;

    private final Timer timer;
    private final JLabel lblCuenta;
    private int restantes = SEGUNDOS;

    public DlgConfirmacion(Window padre, String mensaje) {
        super(padre, "CinePlus · Confirmación", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        String textoMostrar = (mensaje == null || mensaje.isBlank())
                ? "¡Se realizó la operación con éxito!"
                : mensaje;
        boolean esPro = textoMostrar.contains("Pro");

        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(Tema.FONDO);
        fondo.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel tarjeta = new JPanel(new BorderLayout(0, 16));
        Tema.tarjetaConBorde(
                tarjeta,
                Tema.TARJETA_MORADA,
                esPro ? Tema.ROJO_PRO : Tema.NAV_ACTIVO_BORDE,
                18,
                new Insets(22, 32, 20, 32));

        JLabel lblLogo = Tema.logo(30);
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        tarjeta.add(lblLogo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JLabel lblMensaje = new JLabel(formatearMensaje(textoMostrar), SwingConstants.CENTER);
        lblMensaje.setFont(Tema.fuente(Font.BOLD, 26));
        lblMensaje.setForeground(Tema.TEXTO);

        lblCuenta = new JLabel("Cerrando en " + restantes + "...", SwingConstants.CENTER);
        lblCuenta.setFont(Tema.fuente(Font.PLAIN, 14));
        lblCuenta.setForeground(Tema.MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 8, 10, 8);
        centro.add(lblMensaje, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 8, 4, 8);
        centro.add(lblCuenta, gbc);

        tarjeta.add(centro, BorderLayout.CENTER);

        JButton btnAceptar = new JButton("Aceptar");
        Tema.botonFigma(btnAceptar, Tema.VINO_BRILLANTE, 14);
        btnAceptar.setFont(Tema.fuente(Font.BOLD, 15));
        btnAceptar.setForeground(Color.WHITE);
        btnAceptar.setPreferredSize(new Dimension(140, 38));
        btnAceptar.addActionListener(e -> dispose());

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pie.setOpaque(false);
        pie.add(btnAceptar);
        tarjeta.add(pie, BorderLayout.SOUTH);

        fondo.add(tarjeta, BorderLayout.CENTER);
        setContentPane(fondo);
        getRootPane().setDefaultButton(btnAceptar);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        setMinimumSize(new Dimension(460, 250));
        pack();
        setLocationRelativeTo(padre);

        timer = new Timer(1000, e -> contar());
        timer.start();
    }

    /** Muestra el dialogo emergente sobre la ventana actual y al cerrarse ejecuta alTerminar. */
    public static void mostrar(Window padre, String mensaje, Runnable alTerminar) {
        DlgConfirmacion dialogo = new DlgConfirmacion(padre, mensaje);
        dialogo.setVisible(true);
        if (alTerminar != null) {
            alTerminar.run();
        }
    }

    private void contar() {
        restantes--;
        if (restantes > 0) {
            lblCuenta.setText("Cerrando en " + restantes + "...");
            return;
        }
        dispose();
    }

    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
        super.dispose();
    }

    private static String formatearMensaje(String mensaje) {
        String seguro = Tema.escapar(mensaje);
        if (mensaje.contains("Pro")) {
            String conPro = seguro.replaceAll("\\bPro\\b",
                    "<font color='" + Tema.hex(Tema.ROJO_CONFIRMACION) + "'>Pro</font>");
            return "<html><div style='text-align:center;color:#ffffff;width:360px'>"
                    + conPro + "</div></html>";
        }
        return "<html><div style='text-align:center;width:360px'>" + seguro + "</div></html>";
    }
}
