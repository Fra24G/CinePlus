/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cineplus.presentacion.formularios.admin;

import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.entidades.enums.Clasificacion;
import com.cineplus.presentacion.CoordinadorAplicacion;
import com.cineplus.presentacion.EstiloStoryboard;
import com.cineplus.presentacion.PanelNavegacionAdmin;
import com.cineplus.presentacion.SelectorFecha;
import com.cineplus.presentacion.TarjetaPelicula;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Pantalla F19: formulario de creacion y edicion de peliculas del catalogo.
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmPelicula extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter LECTURA_FECHA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final CoordinadorAplicacion app;
    private final PeliculaDTO original;

    private final JPanel pnlPreview = new JPanel();
    private final JLabel lblPreviaTitulo = new JLabel();
    private final JLabel lblPreviaDirector = new JLabel();
    private String imagenMostrada;
    private final JButton btnSubirPoster =
            EstiloStoryboard.boton("", EstiloStoryboard.CAMPO_VINO);

    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtDirector = new JTextField();
    private final JTextField txtGenero = new JTextField();
    private final JTextField txtDuracion = new JTextField();
    private final JComboBox<Clasificacion> cmbClasificacion = new JComboBox<>(Clasificacion.values());
    private final JTextField txtFechaEstreno = new JTextField();
    private final JTextField txtInicioCartelera = new JTextField();
    private final JTextField txtFinCartelera = new JTextField();
    private final JTextField txtImagen = new JTextField();
    private final JCheckBox chkDisponible = new JCheckBox("Disponible en cartelera hoy", true);
    private final JTextArea txtSinopsis = new JTextArea(4, 30);

    private final JLabel lblError = new JLabel(" ");
    private final JButton btnCancelar = 
            EstiloStoryboard.boton("VOLVER", EstiloStoryboard.BOTON_GRIS);
    private final JButton btnGuardar = 
            EstiloStoryboard.boton("CREAR", EstiloStoryboard.BOTON_ROJO);

    public FrmPelicula(CoordinadorAplicacion app, PeliculaDTO pelicula) {
        this.app = app;
        this.original = pelicula;

        boolean esEdicion = pelicula != null && pelicula.idPelicula() != null;
        setTitle("CinePlus · " + (esEdicion ? "Editar Película" : "Nueva Película"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBackground(Tema.FONDO);

        JPanel centro = new JPanel(new BorderLayout(24, 0));
        centro.setOpaque(false);

        JPanel izquierda = new JPanel(new BorderLayout(0, 6));
        izquierda.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(0, 1));
        titulos.setOpaque(false);
        titulos.add(Tema.logo(40));
        JLabel lblTitulo = new JLabel(esEdicion ? "Editar película:" : "Agregar película:");
        Tema.titulo(lblTitulo);
        lblTitulo.setFont(Tema.fuente(Font.BOLD, 21));
        titulos.add(lblTitulo);
        izquierda.add(titulos, BorderLayout.NORTH);
        izquierda.add(crearPanelFormulario(), BorderLayout.CENTER);
        centro.add(izquierda, BorderLayout.CENTER);
        centro.add(crearPanelVistaPrevia(), BorderLayout.EAST);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(new PanelNavegacionAdmin(app), BorderLayout.SOUTH);

        btnGuardar.setText(esEdicion ? "EDITAR" : "CREAR");
        configurarComboClasificacion();
        if (pelicula != null) {
            cargarDatos(pelicula);
        } else {
            txtInicioCartelera.setText(LocalDate.now().format(FORMATO_FECHA));
            txtFinCartelera.setText(LocalDate.now().plusWeeks(4).format(FORMATO_FECHA));
        }
        conectarVistaPrevia();
        actualizarVistaPrevia();

        EstiloStoryboard.mostrarEn(this, raiz);
    }

    private JPanel crearPanelVistaPrevia() {
        JPanel columna = new JPanel(new BorderLayout(0, 8));
        columna.setOpaque(false);
        columna.setPreferredSize(new Dimension(340, 0));

        JLabel titulo = EstiloStoryboard.etiqueta("Vista previa:", Font.BOLD, 20, Tema.TEXTO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        columna.add(titulo, BorderLayout.NORTH);

        JPanel marco = new EstiloStoryboard.Redondeado(
                EstiloStoryboard.PANEL_AZUL, EstiloStoryboard.BORDE, 16);
        marco.setLayout(new BorderLayout(0, 8));
        marco.setBorder(new EmptyBorder(10, 10, 10, 10));

        pnlPreview.setOpaque(false);
        pnlPreview.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        marco.add(pnlPreview, BorderLayout.CENTER);

        JPanel pieFicha = new JPanel(new GridLayout(2, 1));
        pieFicha.setOpaque(false);
        for (JLabel etiqueta : new JLabel[]{lblPreviaTitulo, lblPreviaDirector}) {
            etiqueta.putClientProperty("html.disable", Boolean.TRUE);
            etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
            etiqueta.setForeground(Tema.TEXTO);
            etiqueta.setFont(Tema.fuente(Font.BOLD, 14));
            etiqueta.setPreferredSize(new Dimension(10, 20));
            pieFicha.add(etiqueta);
        }
        marco.add(pieFicha, BorderLayout.SOUTH);
        columna.add(marco, BorderLayout.CENTER);
        return columna;
    }

    private JPanel crearPanelFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);

        txtSinopsis.setLineWrap(true);
        txtSinopsis.setWrapStyleWord(true);
        txtSinopsis.setCaretColor(Tema.TEXTO);
        txtSinopsis.setForeground(Tema.TEXTO);
        txtSinopsis.setOpaque(false);

        chkDisponible.setOpaque(false);
        chkDisponible.setForeground(Tema.TEXTO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(1, 0, 3, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        poner(formulario, gbc, 0, 0, 1, "TÍTULO", capsula(txtTitulo, null));
        poner(formulario, gbc, 1, 0, 1, "DURACIÓN (en minutos)", capsula(txtDuracion, null));
        poner(formulario, gbc, 0, 2, 1, "DIRECTOR(es)", capsula(txtDirector, null));
        poner(formulario, gbc, 1, 2, 1, "ESTRENO (dd/mm/aaaa)",
                capsula(txtFechaEstreno, SelectorFecha.botonCapsula(txtFechaEstreno, true)));
        poner(formulario, gbc, 0, 4, 1, "GÉNERO", capsula(txtGenero, null));
        poner(formulario, gbc, 1, 4, 1, "CLASIFICACIÓN",
                EstiloStoryboard.capsula(cmbClasificacion, EstiloStoryboard.CAMPO_VINO));

        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JPanel cajaSinopsis = EstiloStoryboard.capsula(
                EstiloStoryboard.scroll(txtSinopsis), EstiloStoryboard.CAMPO_VINO);
        cajaSinopsis.setPreferredSize(new Dimension(300, 80));
        cajaSinopsis.setMinimumSize(new Dimension(200, 56));
        poner(formulario, gbc, 0, 6, 2, "SINOPSIS", cajaSinopsis);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        poner(formulario, gbc, 0, 8, 1, "INICIO EN CARTELERA",
                capsula(txtInicioCartelera, SelectorFecha.botonCapsula(txtInicioCartelera, true)));
        poner(formulario, gbc, 1, 8, 1, "FIN EN CARTELERA",
                capsula(txtFinCartelera, SelectorFecha.botonCapsula(txtFinCartelera, true)));

        btnSubirPoster.setIcon(Tema.iconoLapiz(15, Tema.TEXTO));
        btnSubirPoster.setToolTipText("Elegir imagen del póster");
        btnSubirPoster.getAccessibleContext().setAccessibleName("Elegir imagen del póster");
        btnSubirPoster.setBorder(new EmptyBorder(2, 6, 2, 6));
        btnSubirPoster.addActionListener(e -> seleccionarArchivoPoster());
        poner(formulario, gbc, 0, 10, 1, "IMAGEN", capsula(txtImagen, btnSubirPoster));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        botones.setOpaque(false);
        btnCancelar.addActionListener(e -> app.admin().abrirPanel());
        btnGuardar.addActionListener(e -> guardar());
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        poner(formulario, gbc, 1, 10, 1, " ", botones);

        gbc.gridx = 0;
        gbc.gridy = 12;
        gbc.gridwidth = 2;
        formulario.add(chkDisponible, gbc);
        gbc.gridy = 13;
        lblError.setForeground(Tema.ERROR);
        formulario.add(lblError, gbc);
        return formulario;
    }

    private static JPanel capsula(JTextField campo, JButton accion) {
        campo.setCaretColor(Tema.TEXTO);
        campo.setColumns(12);
        JPanel capsula = EstiloStoryboard.capsula(campo, EstiloStoryboard.CAMPO_VINO);
        if (accion != null) {
            capsula.add(accion, BorderLayout.EAST);
        }
        capsula.setPreferredSize(new Dimension(220, 32));
        capsula.setMinimumSize(new Dimension(140, 32));
        return capsula;
    }

    /** Etiqueta y debajo su control, en la columna y fila indicadas. */
    private void poner(JPanel panel, GridBagConstraints gbc, int columna, int fila, int ancho,
            String texto, Component control) {
        double pesoY = gbc.weighty;
        int relleno = gbc.fill;
        gbc.gridx = columna;
        gbc.gridwidth = ancho;
        gbc.weightx = 1;
        gbc.gridy = fila;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(EstiloStoryboard.etiqueta(texto, Font.BOLD, 12, Tema.TEXTO_SUAVE), gbc);
        gbc.gridy = fila + 1;
        gbc.weighty = pesoY;
        gbc.fill = relleno;
        panel.add(control, gbc);
    }

    /** La vista previa cambia mientras se escribe. */
    private void conectarVistaPrevia() {
        DocumentListener alEscribir = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }
        };
        for (JTextField campo : new JTextField[]{txtTitulo, txtDirector, txtFechaEstreno}) {
            campo.getDocument().addDocumentListener(alEscribir);
        }
        txtImagen.addActionListener(e -> actualizarVistaPrevia());
        txtImagen.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                actualizarVistaPrevia();
            }
        });
    }

    private void configurarComboClasificacion() {
        cmbClasificacion.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Clasificacion c) {
                    setText(c.getEtiqueta());
                }
                return this;
            }
        });
    }

    private void cargarDatos(PeliculaDTO p) {
        txtTitulo.setText(p.titulo() != null ? p.titulo() : "");
        txtDirector.setText(p.director() != null ? p.director() : "");
        txtGenero.setText(p.genero() != null ? p.genero() : "");
        txtDuracion.setText(p.duracionMinutos() > 0 ? String.valueOf(p.duracionMinutos()) : "");
        Clasificacion clasif = Clasificacion.porEtiqueta(p.clasificacion());
        if (clasif != null) {
            cmbClasificacion.setSelectedItem(clasif);
        }
        txtFechaEstreno.setText(p.fechaEstreno() != null ? p.fechaEstreno().format(FORMATO_FECHA) : "");
        txtInicioCartelera.setText(p.inicioCartelera() != null ? p.inicioCartelera().format(FORMATO_FECHA) : "");
        txtFinCartelera.setText(p.finCartelera() != null ? p.finCartelera().format(FORMATO_FECHA) : "");
        txtImagen.setText(p.imagen() != null ? p.imagen() : "");
        chkDisponible.setSelected(p.disponible());
        txtSinopsis.setText(p.sinopsis() != null ? p.sinopsis() : "");
    }

    private void seleccionarArchivoPoster() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            app.admin().subirPoster(this, archivo);
        }
    }

    private void actualizarVistaPrevia() {
        String titulo = txtTitulo.getText().isBlank() ? "Título" : txtTitulo.getText().trim();
        LocalDate estreno = parsearFechaOpcional(txtFechaEstreno.getText());
        lblPreviaTitulo.setText(estreno == null ? titulo : titulo + " - " + estreno.getYear());
        lblPreviaDirector.setText(
                txtDirector.getText().isBlank() ? " " : txtDirector.getText().trim());

        // El poster solo se vuelve a cargar si cambio la imagen
        String imagen = txtImagen.getText().trim();
        if (imagen.equals(imagenMostrada)) {
            return;
        }
        imagenMostrada = imagen;
        PeliculaDTO muestra = new PeliculaDTO(null, null, titulo, "", "", 0, null, "", "",
                imagen, true, null, null);
        pnlPreview.removeAll();
        pnlPreview.add(TarjetaPelicula.miniatura(muestra, app, 270, 400));
        pnlPreview.revalidate();
        pnlPreview.repaint();
    }

    private void guardar() {
        limpiarErrores();
        List<String> errores = new ArrayList<>();

        String titulo = txtTitulo.getText().trim();
        if (titulo.isEmpty()) {
            Tema.marcarError(txtTitulo, true);
            errores.add("El título de la película es obligatorio.");
        }

        Integer duracion = parsearEnteroPositivo(txtDuracion.getText().trim());
        if (duracion == null) {
            Tema.marcarError(txtDuracion, true);
            errores.add("Ingresa una duración válida en minutos (mayor a 0).");
        }

        ResultadoDTO<LocalDate> estreno = parsearFecha(txtFechaEstreno, "fecha de estreno");
        if (!estreno.exitoso()) {
            errores.add(estreno.mensaje());
        }
        ResultadoDTO<LocalDate> inicio = parsearFecha(txtInicioCartelera, "inicio en cartelera");
        if (!inicio.exitoso()) {
            errores.add(inicio.mensaje());
        }
        ResultadoDTO<LocalDate> fin = parsearFecha(txtFinCartelera, "fin en cartelera");
        if (!fin.exitoso()) {
            errores.add(fin.mensaje());
        }

        if (!errores.isEmpty()) {
            mostrarError(String.join(" • ", errores));
            return;
        }

        Clasificacion clasif = (Clasificacion) cmbClasificacion.getSelectedItem();
        PeliculaDTO dto = new PeliculaDTO(
                original != null ? original.idPelicula() : null,
                original != null ? original.idExterno() : null,
                titulo,
                txtDirector.getText().trim(),
                txtGenero.getText().trim(),
                duracion,
                estreno.dato(),
                clasif != null ? clasif.getEtiqueta() : "B",
                txtSinopsis.getText().trim(),
                txtImagen.getText().trim(),
                chkDisponible.isSelected(),
                inicio.dato(),
                fin.dato());

        app.admin().guardarPelicula(this, dto);
    }

    private static Integer parsearEnteroPositivo(String texto) {
        try {
            int valor = Integer.parseInt(texto);
            return valor > 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ResultadoDTO<LocalDate> parsearFecha(JTextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return ResultadoDTO.ok(null);
        }
        LocalDate fecha = parsearFechaOpcional(texto);
        if (fecha == null) {
            Tema.marcarError(campo, true);
            return ResultadoDTO.error(
                    "Formato inválido en " + nombreCampo + " (usa dd/mm/aaaa).");
        }
        return ResultadoDTO.ok(fecha);
    }

    /** Acepta dd/mm/aaaa o aaaa-mm-dd; devuelve null si no es una fecha. */
    private static LocalDate parsearFechaOpcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String valor = texto.trim();
        try {
            return valor.contains("/")
                    ? LocalDate.parse(valor, LECTURA_FECHA) : LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void limpiarErrores() {
        lblError.setText(" ");
        Tema.marcarError(txtTitulo, false);
        Tema.marcarError(txtDuracion, false);
        Tema.marcarError(txtFechaEstreno, false);
        Tema.marcarError(txtInicioCartelera, false);
        Tema.marcarError(txtFinCartelera, false);
    }

    public void ponerImagen(String ruta) {
        txtImagen.setText(ruta != null ? ruta : "");
        actualizarVistaPrevia();
    }

    public void ocupado(boolean cargando) {
        btnGuardar.setEnabled(!cargando);
        btnCancelar.setEnabled(!cargando);
        btnSubirPoster.setEnabled(!cargando);
        setCursor(cargando ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }
}
