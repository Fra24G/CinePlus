package com.cineplus.presentacion;

import com.cineplus.dto.SesionDTO;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

/**
 * Barra inferior de las pantallas de administracion: Panel, Transacciones,
 * "ADMIN CinePLUS" y el avatar (con la opcion de cerrar sesion).
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public final class PanelNavegacionAdmin extends JPanel {

    public PanelNavegacionAdmin(CoordinadorAplicacion app) {
        super(new FlowLayout(FlowLayout.CENTER, 0, 0));
        setOpaque(false);

        EstiloStoryboard.Redondeado barra =
                new EstiloStoryboard.Redondeado(Tema.NAV_FONDO, Tema.NAV_BORDE, 28);
        barra.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 6));

        JButton panel = EstiloStoryboard.boton("Panel", Tema.NAV_ACTIVO);
        panel.addActionListener(e -> app.admin().abrirPanel());
        JButton transacciones = EstiloStoryboard.boton("Transacciones", Tema.NAV_FONDO);
        transacciones.addActionListener(e -> app.admin().abrirTransacciones());
        barra.add(panel);
        barra.add(transacciones);
        barra.add(EstiloStoryboard.etiqueta("|", Font.PLAIN, 24, Tema.SEPARADOR));
        barra.add(EstiloStoryboard.etiqueta("ADMIN CinePLUS", Font.BOLD, 14, Tema.TEXTO_SUAVE));

        SesionDTO sesion = app.sesion();
        JButton avatar = EstiloStoryboard.boton(
                sesion == null ? "?" : PanelNavegacion.iniciales(sesion.usuario().nombre()),
                Tema.AVATAR);
        avatar.setToolTipText("Cuenta de administrador");
        avatar.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        avatar.setPreferredSize(new Dimension(50, 38));
        avatar.setForeground(Color.WHITE);
        avatar.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem salir = new JMenuItem("Cerrar sesión");
            salir.addActionListener(evento -> app.cerrarSesion());
            menu.add(salir);
            menu.show(avatar, 0, -menu.getPreferredSize().height);
        });
        barra.add(avatar);
        add(barra);
    }
}
