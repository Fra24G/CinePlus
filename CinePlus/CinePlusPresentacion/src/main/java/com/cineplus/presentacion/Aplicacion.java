package com.cineplus.presentacion;

import com.cineplus.negocio.FachadaNegocio;

import javax.swing.SwingUtilities;

public final class Aplicacion {

    static {
        if (System.getProperty("java.net.preferIPv6Addresses") == null) {
            System.setProperty("java.net.preferIPv6Addresses", "system");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> {
                    Tema.instalar();
                    new CoordinadorAplicacion(new FachadaNegocio()).inicio();
                });
    }
}
