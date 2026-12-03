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
        FachadaNegocio fachada = new FachadaNegocio();

        // Al terminar la aplicacion (cerrar cualquier ventana con EXIT_ON_CLOSE,
        // System.exit, etc.) se cierra el pool de conexiones con la base de datos.
        Runtime.getRuntime().addShutdownHook(new Thread(fachada::cerrar, "cerrar-conexion-bd"));

        SwingUtilities.invokeLater(
                () -> {
                    Tema.instalar();
                    new CoordinadorAplicacion(fachada).inicio();
                });
    }
}
