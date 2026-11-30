package com.cineplus.presentacion.formularios.admin;

import com.cineplus.dto.PeliculaAdminDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.ResumenAdminDTO;
import com.cineplus.presentacion.CoordinadorAplicacion;
import com.cineplus.presentacion.EstiloStoryboard;
import com.cineplus.presentacion.PanelNavegacionAdmin;
import com.cineplus.presentacion.Seccion;
import com.cineplus.presentacion.TarjetaPelicula;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Pantalla F18: panel de control del administrador (metricas semanales,
 * peliculas del catalogo e importacion desde TMDB).
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmPanelAdmin extends JFrame {

    private static final int POR_PAGINA = 3;
    private static final Locale ESPANOL = Locale.forLanguageTag("es-MX");

    private final CoordinadorAplicacion app;

    private final JLabel lblBoletosSemana = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblFuncionesSemana = new JLabel("0", SwingConstants.CENTER);

    private final JTextField txtBuscar = new JTextField();
    private final JPanel pnlLista = new EstiloStoryboard.PanelAjustable();
    private final JPanel pnlPaginas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
    private final JButton btnAgregar =
            EstiloStoryboard.boton("Añadir a cartelera", EstiloStoryboard.CAMPO_VINO);

    // Ventana "Añadir a cartelera"
    private JDialog dialogoAgregar;
    private final JTextField txtBuscarTmdb = new JTextField();
    private final JButton btnBuscarTmdb =
            EstiloStoryboard.boton("Buscar en TMDB", EstiloStoryboard.BOTON_ROJO);
    private final JPanel pnlResultadosTmdb = new EstiloStoryboard.PanelAjustable();

    private List<PeliculaAdminDTO> peliculasCatalogo = List.of();
    private int pagina;
    private boolean cargando;

    public FrmPanelAdmin(CoordinadorAplicacion app) {
        this.app = app;

        setTitle("CinePlus · Panel de Administración");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.FONDO);

        JPanel superior = new JPanel(new BorderLayout(0, 8));
        superior.setOpaque(false);
        superior.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel indicadores = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        indicadores.setOpaque(false);
        indicadores.add(crearIndicador("Funciones Publicadas en la Semana", lblFuncionesSemana));
        indicadores.add(crearIndicador("Venta de Boletos en la Semana", lblBoletosSemana));
        superior.add(indicadores, BorderLayout.CENTER);

        JPanel barraLista = new JPanel(new BorderLayout(10, 0));
        barraLista.setOpaque(false);
        JLabel lblTitulo = new JLabel("Películas en cartelera:");
        Tema.titulo(lblTitulo);
        barraLista.add(lblTitulo, BorderLayout.WEST);

        JPanel accionesLista = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        accionesLista.setOpaque(false);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar función o película...");
        txtBuscar.setCaretColor(Tema.TEXTO);
        txtBuscar.getAccessibleContext().setAccessibleName("Buscar película");
        JPanel cajaBuscar = EstiloStoryboard.capsula(txtBuscar, Tema.BUSCADOR);
        cajaBuscar.setPreferredSize(new Dimension(240, 38));
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });
        btnAgregar.addActionListener(e -> abrirDialogoAgregar());
        accionesLista.add(cajaBuscar);
        accionesLista.add(btnAgregar);
        barraLista.add(accionesLista, BorderLayout.EAST);
        superior.add(barraLista, BorderLayout.SOUTH);
        raiz.add(superior, BorderLayout.NORTH);

        pnlLista.setLayout(new BoxLayout(pnlLista, BoxLayout.Y_AXIS));
        raiz.add(EstiloStoryboard.scroll(pnlLista), BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(0, 4));
        inferior.setOpaque(false);
        pnlPaginas.setOpaque(false);
        inferior.add(pnlPaginas, BorderLayout.NORTH);
        inferior.add(new PanelNavegacionAdmin(app), BorderLayout.SOUTH);
        raiz.add(inferior, BorderLayout.SOUTH);

        EstiloStoryboard.mostrarEn(this, raiz);

        SwingUtilities.invokeLater(() -> app.admin().cargarResumen(this));
    }

    /** "Volver" a la izquierda, logo centrado y boton "..." a la derecha. */
    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JButton btnMas = EstiloStoryboard.boton("...", Tema.BOTON_ICONO);
        btnMas.setToolTipText("Más opciones");
        btnMas.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            agregarOpcion(menu, "Actualizar", () -> app.admin().cargarResumen(this));
            agregarOpcion(menu, "Cerrar sesión", app::cerrarSesion);
            menu.show(btnMas, 0, btnMas.getHeight());
        });

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        derecha.setOpaque(false);
        derecha.add(btnMas);

        JButton btnVolver = EstiloStoryboard.boton("Volver", EstiloStoryboard.BOTON_GRIS);
        btnVolver.setToolTipText("Regresar a mi perfil");
        btnVolver.addActionListener(e -> app.navegar(Seccion.PERFIL));
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        izquierda.setOpaque(false);
        izquierda.add(btnVolver);

        // Mismo ancho a ambos lados para que el logo quede centrado
        Dimension lado = new Dimension(
                Math.max(izquierda.getPreferredSize().width, derecha.getPreferredSize().width),
                derecha.getPreferredSize().height);
        izquierda.setPreferredSize(lado);
        derecha.setPreferredSize(lado);

        JLabel logo = Tema.logo(46);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        encabezado.add(izquierda, BorderLayout.WEST);
        encabezado.add(logo, BorderLayout.CENTER);
        encabezado.add(derecha, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearIndicador(String titulo, JLabel valor) {
        JPanel tarjeta = new EstiloStoryboard.Redondeado(EstiloStoryboard.PANEL_VINO,
                EstiloStoryboard.BORDE, 14);
        tarjeta.setLayout(new GridLayout(2, 1));
        tarjeta.setBorder(new EmptyBorder(6, 12, 6, 12));
        tarjeta.setPreferredSize(new Dimension(290, 56));
        JLabel etiqueta = EstiloStoryboard.etiqueta(titulo, Font.BOLD, 14, Tema.TEXTO);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        valor.setFont(Tema.fuente(Font.BOLD, 17));
        valor.setForeground(Tema.TEXTO);
        tarjeta.add(etiqueta);
        tarjeta.add(valor);
        return tarjeta;
    }

    private void filtrar() {
        pagina = 0;
        renderizarCatalogo();
    }

    /** Minusculas y sin acentos, para que "rapidos" encuentre "Rápidos". */
    private static String normalizar(String texto) {
        // NFD separa cada letra de su acento y despues se quitan las marcas
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(ESPANOL);
    }

    private void renderizarCatalogo() {
        String texto = normalizar(txtBuscar.getText().trim());
        List<PeliculaAdminDTO> visibles = peliculasCatalogo.stream()
                .filter(item -> texto.isEmpty()
                        || normalizar(descripcion(item.pelicula())).contains(texto))
                .toList();

        int paginas = Math.max(1, (visibles.size() + POR_PAGINA - 1) / POR_PAGINA);
        pagina = Math.max(0, Math.min(pagina, paginas - 1));

        pnlLista.removeAll();
        if (visibles.isEmpty()) {
            JLabel vacio = EstiloStoryboard.etiqueta(peliculasCatalogo.isEmpty()
                    ? "No hay películas para mostrar."
                    : "Ninguna película coincide con la búsqueda.", Font.PLAIN, 14, Tema.MUTED);
            vacio.setBorder(new EmptyBorder(20, 4, 20, 4));
            pnlLista.add(vacio);
        }
        visibles.stream()
                .skip((long) pagina * POR_PAGINA)
                .limit(POR_PAGINA)
                .forEach(item -> {
                    pnlLista.add(crearFila(item));
                    pnlLista.add(Box.createVerticalStrut(6));
                });
        dibujarPaginas(paginas);
        pnlLista.revalidate();
        pnlLista.repaint();
    }

    private void dibujarPaginas(int paginas) {
        pnlPaginas.removeAll();
        agregarBotonPagina("<", pagina - 1, pagina > 0, false);
        int primera = Math.max(0, Math.min(pagina - 1, paginas - 3));
        for (int i = primera; i < Math.min(paginas, primera + 3); i++) {
            agregarBotonPagina(String.valueOf(i + 1), i, true, i == pagina);
        }
        agregarBotonPagina(">", pagina + 1, pagina + 1 < paginas, false);
        pnlPaginas.revalidate();
        pnlPaginas.repaint();
    }

    private void agregarBotonPagina(String texto, int destino, boolean activo, boolean actual) {
        JButton boton = EstiloStoryboard.boton(texto,
                actual ? EstiloStoryboard.BOTON_ROJO : EstiloStoryboard.PANEL_VINO);
        boton.setBorder(new EmptyBorder(4, 11, 4, 11));
        boton.setEnabled(activo);
        boton.addActionListener(e -> {
            pagina = destino;
            renderizarCatalogo();
        });
        pnlPaginas.add(boton);
    }

    /** Fila del storyboard: poster, datos, estado y periodo, funciones y menu. */
    private JPanel crearFila(PeliculaAdminDTO item) {
        PeliculaDTO p = item.pelicula();
        boolean enCartelera = estaEnCartelera(p);

        JPanel fila = new EstiloStoryboard.Redondeado(EstiloStoryboard.PANEL_VINO,
                EstiloStoryboard.BORDE, 14) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, 80);
            }
        };
        fila.setLayout(new BorderLayout(12, 0));
        fila.setBorder(new EmptyBorder(6, 10, 6, 10));
        fila.setPreferredSize(new Dimension(700, 80));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.add(TarjetaPelicula.miniatura(p, app, 46, 68), BorderLayout.WEST);

        JPanel datos = new JPanel(new GridLayout(2, 1, 0, 2));
        datos.setOpaque(false);
        JLabel nombre = EstiloStoryboard.etiqueta(descripcion(p), Font.BOLD, 15, Tema.TEXTO);
        nombre.setToolTipText(p.titulo());
        nombre.setPreferredSize(new Dimension(10, 22));
        datos.add(nombre);

        JPanel estado = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        estado.setOpaque(false);
        JPanel pastilla = new EstiloStoryboard.Redondeado(enCartelera
                ? EstiloStoryboard.ESTADO_VERDE : EstiloStoryboard.ESTADO_ROJO, null, 16);
        pastilla.setBorder(new EmptyBorder(0, 8, 0, 8));
        pastilla.add(EstiloStoryboard.etiqueta(enCartelera ? "Disponible" : "No Disponible",
                Font.BOLD, 11, Color.WHITE));
        pastilla.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 1));
        estado.add(pastilla);
        JLabel periodo = EstiloStoryboard.etiqueta(
                "   Periodo: " + periodo(p), Font.PLAIN, 12, Tema.TEXTO_SUAVE);
        estado.add(periodo);
        datos.add(estado);
        fila.add(datos, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new BorderLayout(14, 0));
        derecha.setOpaque(false);
        JPanel funciones = new JPanel(new GridLayout(0, 1));
        funciones.setOpaque(false);
        funciones.setPreferredSize(new Dimension(230, 40));
        // Si no esta disponible pero conserva funciones futuras, se siguen mostrando
        String[] lineas = !enCartelera && item.funcionesDisponibles() == 0
                ? new String[]{"No aplica"}
                : new String[]{"Funciones totales disponibles:",
                    String.valueOf(item.funcionesDisponibles())};
        for (String linea : lineas) {
            JLabel etiqueta = EstiloStoryboard.etiqueta(linea, Font.BOLD, 13, Tema.TEXTO_SUAVE);
            etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
            funciones.add(etiqueta);
        }
        derecha.add(funciones, BorderLayout.CENTER);

        JButton opciones = EstiloStoryboard.boton("•••", EstiloStoryboard.PANEL_VINO);
        opciones.setFont(new Font("SansSerif", Font.BOLD, 20));
        opciones.setToolTipText("Opciones de " + p.titulo());
        opciones.setEnabled(!cargando);
        opciones.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            agregarOpcion(menu, "Editar película", () -> app.admin().abrirEditarPelicula(p));
            agregarOpcion(menu, "Agregar o editar funciones",
                    () -> app.admin().abrirFunciones(p, null));
            agregarOpcion(menu, enCartelera ? "Quitar de cartelera" : "Activar desde hoy",
                    () -> app.admin().cambiarDisponibilidad(this, p.idPelicula(), !enCartelera));
            menu.show(opciones, 0, opciones.getHeight());
        });
        derecha.add(opciones, BorderLayout.EAST);
        fila.add(derecha, BorderLayout.EAST);
        return fila;
    }

    private static void agregarOpcion(JPopupMenu menu, String texto, Runnable accion) {
        JMenuItem opcion = new JMenuItem(texto);
        opcion.addActionListener(e -> accion.run());
        menu.add(opcion);
    }

    /** Misma regla que la cartelera del cliente: disponible y dentro del periodo. */
    private static boolean estaEnCartelera(PeliculaDTO p) {
        LocalDate hoy = LocalDate.now();
        return p.disponible()
                && (p.inicioCartelera() == null || !hoy.isBefore(p.inicioCartelera()))
                && (p.finCartelera() == null || !hoy.isAfter(p.finCartelera()));
    }

    private static String descripcion(PeliculaDTO p) {
        String texto = p.titulo();
        if (p.fechaEstreno() != null) {
            texto += " - " + p.fechaEstreno().getYear();
        }
        if (p.director() != null && !p.director().isBlank()) {
            texto += " - " + p.director();
        }
        return texto;
    }

    /** Ejemplo: "21 nov - 19 dic". */
    private static String periodo(PeliculaDTO p) {
        LocalDate inicio = p.inicioCartelera();
        LocalDate fin = p.finCartelera();
        if (inicio == null && fin == null) {
            return p.disponible() ? "Sin fechas" : "No aplica";
        }
        if (fin == null) {
            return "Desde " + fechaCorta(inicio);
        }
        if (inicio == null) {
            return "Hasta " + fechaCorta(fin);
        }
        return fechaCorta(inicio) + " - " + fechaCorta(fin);
    }

    private static String fechaCorta(LocalDate fecha) {
        String mes = fecha.getMonth().getDisplayName(TextStyle.SHORT, ESPANOL).replace(".", "");
        String texto = fecha.getDayOfMonth() + " " + mes;
        return fecha.getYear() == LocalDate.now().getYear()
                ? texto : texto + " " + fecha.format(DateTimeFormatter.ofPattern("yyyy"));
    }

    // ---------- Ventana "Añadir a cartelera" ----------

    private void abrirDialogoAgregar() {
        dialogoAgregar = new JDialog(this, "Añadir a cartelera", Dialog.ModalityType.DOCUMENT_MODAL);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(new EmptyBorder(16, 18, 14, 18));

        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        txtBuscarTmdb.setCaretColor(Tema.TEXTO);
        txtBuscarTmdb.putClientProperty("JTextField.placeholderText", "Título de la película...");
        txtBuscarTmdb.getAccessibleContext().setAccessibleName("Título a buscar en TMDB");
        for (java.awt.event.ActionListener anterior : txtBuscarTmdb.getActionListeners()) {
            txtBuscarTmdb.removeActionListener(anterior);
        }
        for (java.awt.event.ActionListener anterior : btnBuscarTmdb.getActionListeners()) {
            btnBuscarTmdb.removeActionListener(anterior);
        }
        txtBuscarTmdb.addActionListener(e -> buscarEnTmdb());
        btnBuscarTmdb.addActionListener(e -> buscarEnTmdb());
        barra.add(EstiloStoryboard.capsula(txtBuscarTmdb, EstiloStoryboard.CAMPO_VINO),
                BorderLayout.CENTER);
        barra.add(btnBuscarTmdb, BorderLayout.EAST);
        contenido.add(barra, BorderLayout.NORTH);

        pnlResultadosTmdb.removeAll();
        pnlResultadosTmdb.setLayout(new GridLayout(0, 1, 0, 6));
        JPanel envoltura = new EstiloStoryboard.PanelAjustable();
        envoltura.setLayout(new BorderLayout());
        envoltura.add(pnlResultadosTmdb, BorderLayout.NORTH);
        contenido.add(EstiloStoryboard.scroll(envoltura), BorderLayout.CENTER);

        JButton manual = EstiloStoryboard.boton(
                "Agregar manualmente", EstiloStoryboard.BOTON_GRIS);
        manual.addActionListener(e -> app.admin().abrirAgregarPelicula());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.add(manual);
        contenido.add(pie, BorderLayout.SOUTH);

        dialogoAgregar.setContentPane(contenido);
        dialogoAgregar.setSize(560, 420);
        dialogoAgregar.setLocationRelativeTo(this);
        dialogoAgregar.setVisible(true);
    }

    private void buscarEnTmdb() {
        app.admin().buscarEnTmdb(this, txtBuscarTmdb.getText());
    }

    public void ocupado(boolean cargando) {
        this.cargando = cargando;
        btnBuscarTmdb.setEnabled(!cargando);
        btnAgregar.setEnabled(!cargando);
        Cursor cursor = cargando
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor();
        setCursor(cursor);
        if (dialogoAgregar != null) {
            dialogoAgregar.setCursor(cursor);
        }
        for (Component resultado : pnlResultadosTmdb.getComponents()) {
            resultado.setEnabled(!cargando);
        }
    }

    public void mostrarResumen(ResumenAdminDTO resumen) {
        lblBoletosSemana.setText(String.valueOf(resumen.boletosSemana()));
        lblFuncionesSemana.setText(String.valueOf(resumen.funcionesSemana()));
        this.peliculasCatalogo = resumen.peliculas();
        renderizarCatalogo();
    }

    public void mostrarResultadosTmdb(List<PeliculaDTO> resultados) {
        pnlResultadosTmdb.removeAll();
        if (resultados == null || resultados.isEmpty()) {
            pnlResultadosTmdb.add(EstiloStoryboard.etiqueta(
                    "No se encontraron coincidencias en TMDB.", Font.PLAIN, 13, Tema.MUTED));
        } else {
            resultados.stream().limit(8).forEach(externa -> {
                String anio = externa.fechaEstreno() != null
                        ? " (" + externa.fechaEstreno().getYear() + ")" : "";
                JButton importar = EstiloStoryboard.boton(
                        "Importar: " + externa.titulo() + anio, EstiloStoryboard.PANEL_VINO);
                importar.putClientProperty("html.disable", Boolean.TRUE);
                importar.setText("Importar: " + externa.titulo() + anio);
                importar.addActionListener(e -> app.admin().importar(this, externa));
                pnlResultadosTmdb.add(importar);
            });
        }
        pnlResultadosTmdb.revalidate();
        pnlResultadosTmdb.repaint();
    }

    public void mostrarError(String mensaje) {
        Component sobre = dialogoAgregar != null && dialogoAgregar.isVisible()
                ? dialogoAgregar : this;
        JOptionPane.showMessageDialog(sobre, mensaje,
                "CinePlus · Administración", JOptionPane.ERROR_MESSAGE);
    }
}
