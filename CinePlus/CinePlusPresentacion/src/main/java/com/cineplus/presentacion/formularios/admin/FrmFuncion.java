/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cineplus.presentacion.formularios.admin;

import com.cineplus.dto.CineDTO;
import com.cineplus.dto.FuncionDTO;
import com.cineplus.dto.GuardarFuncionDTO;
import com.cineplus.dto.PeliculaDTO;
import com.cineplus.dto.SalaDTO;
import com.cineplus.entidades.enums.FormatoFuncion;
import com.cineplus.entidades.enums.TipoFuncion;
import com.cineplus.presentacion.CoordinadorAplicacion;
import com.cineplus.presentacion.EstiloStoryboard;
import com.cineplus.presentacion.PanelNavegacionAdmin;
import com.cineplus.presentacion.SelectorFecha;
import com.cineplus.presentacion.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.awt.GridLayout;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Pantalla F20: programacion y gestion de funciones de una pelicula (sin campo de exclusividad: no existe en el modelo).
 *
 * @author Alec Enrique Navarro Gonzalez
 */
public class FrmFuncion extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter LECTURA_FECHA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_CAPSULA =
            DateTimeFormatter.ofPattern("dd/MM  HH:mm");

    private final CoordinadorAplicacion app;
    private final PeliculaDTO pelicula;

    private final JLabel lblModoFormulario = new JLabel("Agregar función:");
    private final JTextField txtPelicula = new JTextField();
    private final JTextField txtAforo = new JTextField();
    private final JComboBox<CineDTO> cmbCine = new JComboBox<>();
    private final JComboBox<SalaDTO> cmbSala = new JComboBox<>();
    private final JTextField txtFecha = new JTextField();
    private final JTextField txtHora = new JTextField();
    private final JComboBox<TipoFuncion> cmbTipo = new JComboBox<>(TipoFuncion.values());
    private final JComboBox<FormatoFuncion> cmbFormato = new JComboBox<>(FormatoFuncion.values());
    private final JLabel lblError = new JLabel(" ");

    private final JButton btnLimpiar =
            EstiloStoryboard.boton("Nueva función", EstiloStoryboard.BOTON_GRIS);
    private final JButton btnGuardar =
            EstiloStoryboard.boton("AGREGAR", EstiloStoryboard.BOTON_VERDE);
    private final JButton btnEliminar =
            EstiloStoryboard.boton("ELIMINAR", EstiloStoryboard.BOTON_ROJO);
    private final JButton btnVolver =
            EstiloStoryboard.boton("VOLVER Y CANCELAR", EstiloStoryboard.BOTON_GRIS);
    private final JButton btnActualizar =
            EstiloStoryboard.boton("ACTUALIZAR CARTELERA", EstiloStoryboard.BOTON_ROJO);

    private final JPanel pnlHorarios = new EstiloStoryboard.PanelAjustable();
    private final List<JButton> botonesHorario = new ArrayList<>();
    private boolean cargando;

    private Integer idFuncionEdicion;
    private Integer idSalaPendiente;
    private boolean ignorarCambioCine;

    public FrmFuncion(CoordinadorAplicacion app, PeliculaDTO pelicula, FuncionDTO funcionInicial) {
        this.app = app;
        this.pelicula = pelicula;

        setTitle("CinePlus · Funciones de " + (pelicula != null ? pelicula.titulo() : "Película"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.FONDO);

        JPanel superior = new JPanel(new BorderLayout(0, 12));
        superior.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(0, 1));
        titulos.setOpaque(false);
        titulos.add(Tema.logo(40));
        Tema.titulo(lblModoFormulario);
        lblModoFormulario.setFont(Tema.fuente(Font.BOLD, 21));
        titulos.add(lblModoFormulario);
        superior.add(titulos, BorderLayout.NORTH);
        superior.add(crearPanelFormulario(), BorderLayout.CENTER);
        raiz.add(superior, BorderLayout.NORTH);

        // Horarios programados, agrupados por idioma
        JPanel marco = new EstiloStoryboard.Redondeado(
                EstiloStoryboard.PANEL_AZUL, EstiloStoryboard.BORDE, 18);
        marco.setLayout(new BorderLayout());
        marco.setBorder(new EmptyBorder(10, 16, 10, 10));
        pnlHorarios.setLayout(new BoxLayout(pnlHorarios, BoxLayout.Y_AXIS));
        marco.add(EstiloStoryboard.scroll(pnlHorarios), BorderLayout.CENTER);
        JPanel margenes = new JPanel(new BorderLayout());
        margenes.setOpaque(false);
        margenes.setBorder(new EmptyBorder(0, 60, 0, 60));
        margenes.add(marco);
        raiz.add(margenes, BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(0, 10));
        inferior.setOpaque(false);
        JPanel salida = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        salida.setOpaque(false);
        btnVolver.addActionListener(e -> app.admin().abrirPanel());
        // Cada cambio ya quedo guardado: el panel se vuelve a cargar con los datos nuevos
        btnActualizar.addActionListener(e -> app.confirmar(
                "¡Cartelera actualizada!", app.admin()::abrirPanel));
        salida.add(btnVolver);
        salida.add(btnActualizar);
        inferior.add(salida, BorderLayout.NORTH);
        inferior.add(new PanelNavegacionAdmin(app), BorderLayout.SOUTH);
        raiz.add(inferior, BorderLayout.SOUTH);

        configurarRenderers();
        limpiarFormulario();

        if (funcionInicial != null) {
            cargarFuncionEnFormulario(funcionInicial);
        }

        EstiloStoryboard.mostrarEn(this, raiz);

        SwingUtilities.invokeLater(() -> {
            if (pelicula != null) {
                app.admin().cargarDatosFuncion(this, pelicula.idPelicula());
            }
        });
    }

    /** Tres columnas como en el storyboard. */
    private JPanel crearPanelFormulario() {
        txtPelicula.setText(pelicula != null ? pelicula.titulo() : "");
        txtPelicula.setEditable(false);
        txtAforo.setEditable(false);

        cmbCine.addActionListener(e -> {
            if (!ignorarCambioCine && cmbCine.getSelectedItem() instanceof CineDTO cine) {
                // Se vacian las salas para no guardar una del cine anterior
                cmbSala.removeAllItems();
                app.admin().cargarSalas(this, cine.idCine());
            }
        });
        cmbSala.addActionListener(e -> txtAforo.setText(
                cmbSala.getSelectedItem() instanceof SalaDTO sala
                        ? sala.capacidadTotal() + " lugares" : ""));

        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> app.admin().eliminarFuncion(this, idFuncionEdicion));

        JPanel acciones = new JPanel(new GridLayout(1, 2, 10, 0));
        acciones.setOpaque(false);
        acciones.add(btnGuardar);
        acciones.add(btnEliminar);

        txtFecha.setCaretColor(Tema.TEXTO);
        txtFecha.setColumns(10);
        JPanel capsulaFecha = EstiloStoryboard.capsula(txtFecha, EstiloStoryboard.CAMPO_VINO);
        capsulaFecha.add(SelectorFecha.botonCapsula(txtFecha, false), BorderLayout.EAST);
        capsulaFecha.setPreferredSize(new Dimension(200, 32));

        JPanel rejilla = new JPanel(new GridLayout(3, 3, 36, 6));
        rejilla.setOpaque(false);
        rejilla.add(campo("PELÍCULA", txtPelicula));
        rejilla.add(campo("DÍA (dd/mm/aaaa)", capsulaFecha));
        rejilla.add(campo("TIPO", cmbTipo));
        rejilla.add(campo("SALA", cmbSala));
        rejilla.add(campo("HORA (HH:mm)", txtHora));
        rejilla.add(campo("FORMATO", cmbFormato));
        rejilla.add(campo("CINE", cmbCine));
        rejilla.add(campo("AFORO", txtAforo));
        rejilla.add(campo(" ", acciones));

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 26, 0, 26));
        panel.add(rejilla, BorderLayout.CENTER);
        JPanel avisos = new JPanel(new BorderLayout());
        avisos.setOpaque(false);
        lblError.setForeground(Tema.ERROR);
        avisos.add(lblError, BorderLayout.CENTER);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnLimpiar.setBorder(new EmptyBorder(3, 12, 3, 12));
        avisos.add(btnLimpiar, BorderLayout.EAST);
        panel.add(avisos, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel campo(String texto, JComponent control) {
        JPanel campo = new JPanel(new BorderLayout(0, 2));
        campo.setOpaque(false);
        campo.add(EstiloStoryboard.etiqueta(texto, Font.BOLD, 12, Tema.TEXTO_SUAVE),
                BorderLayout.NORTH);
        if (control instanceof JPanel) {
            campo.add(control, BorderLayout.CENTER);
        } else {
            if (control instanceof JTextField entrada) {
                entrada.setCaretColor(Tema.TEXTO);
                entrada.setColumns(10);
            }
            JPanel capsula = EstiloStoryboard.capsula(control, EstiloStoryboard.CAMPO_VINO);
            capsula.setPreferredSize(new Dimension(200, 32));
            campo.add(capsula, BorderLayout.CENTER);
        }
        return campo;
    }

    private void configurarRenderers() {
        cmbCine.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CineDTO c) {
                    setText(c.nombre() + " · " + c.ciudad());
                }
                return this;
            }
        });
        cmbSala.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SalaDTO s) {
                    setText("Sala " + s.numeroSala() + " · " + s.tipoSala());
                }
                return this;
            }
        });
        cmbTipo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TipoFuncion t) {
                    setText(t.getEtiqueta());
                }
                return this;
            }
        });
        cmbFormato.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof FormatoFuncion f) {
                    setText(f.getEtiqueta());
                }
                return this;
            }
        });
    }

    private void cargarFuncionEnFormulario(FuncionDTO f) {
        this.idFuncionEdicion = f.idFuncion();
        this.idSalaPendiente = f.idSala();
        lblModoFormulario.setText("Editar función:");
        btnGuardar.setText("GUARDAR");
        btnEliminar.setEnabled(true);

        if (f.fechaHora() != null) {
            txtFecha.setText(f.fechaHora().toLocalDate().format(FORMATO_FECHA));
            txtHora.setText(f.fechaHora().toLocalTime().format(FORMATO_HORA));
        }
        for (TipoFuncion t : TipoFuncion.values()) {
            if (t.name().equalsIgnoreCase(f.tipo()) || t.getEtiqueta().equalsIgnoreCase(f.tipo())) {
                cmbTipo.setSelectedItem(t);
                break;
            }
        }
        for (FormatoFuncion fmt : FormatoFuncion.values()) {
            if (fmt.name().equalsIgnoreCase(f.formato()) || fmt.getEtiqueta().equalsIgnoreCase(f.formato())) {
                cmbFormato.setSelectedItem(fmt);
                break;
            }
        }
        for (int i = 0; i < cmbCine.getItemCount(); i++) {
            CineDTO c = cmbCine.getItemAt(i);
            // FuncionDTO.cine viene como "Ciudad - Nombre"
            if ((c.ciudad() + " - " + c.nombre()).equalsIgnoreCase(f.cine())) {
                cmbCine.setSelectedIndex(i);
                break;
            }
        }
        lblError.setText(" ");
    }

    private void guardar() {
        lblError.setText(" ");
        Tema.marcarError(txtFecha, false);
        Tema.marcarError(txtHora, false);

        List<String> errores = new ArrayList<>();
        if (pelicula == null || pelicula.idPelicula() == null) {
            errores.add("Película inválida.");
        }
        SalaDTO sala = (cmbSala.getSelectedItem() instanceof SalaDTO seleccionada) ? seleccionada : null;
        if (sala == null) {
            errores.add("Selecciona un cine y una sala disponibles.");
        }

        LocalDate fecha = null;
        try {
            String texto = txtFecha.getText().trim();
            fecha = texto.contains("/")
                    ? LocalDate.parse(texto, LECTURA_FECHA) : LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            Tema.marcarError(txtFecha, true);
            errores.add("Fecha inválida. Usa el formato dd/mm/aaaa.");
        }

        LocalTime hora = null;
        try {
            // Acepta 18:30 o 18:30:00
            hora = LocalTime.parse(txtHora.getText().trim());
        } catch (DateTimeParseException e) {
            Tema.marcarError(txtHora, true);
            errores.add("Hora inválida. Usa el formato HH:mm (ej. 18:30).");
        }

        if (!errores.isEmpty()) {
            mostrarError(String.join(" • ", errores));
            return;
        }

        TipoFuncion tipo = (TipoFuncion) cmbTipo.getSelectedItem();
        FormatoFuncion formato = (FormatoFuncion) cmbFormato.getSelectedItem();

        GuardarFuncionDTO dto = new GuardarFuncionDTO(
                idFuncionEdicion,
                pelicula.idPelicula(),
                sala.idSala(),
                LocalDateTime.of(fecha, hora),
                tipo != null ? tipo.name() : TipoFuncion.ESPANOL.name(),
                formato != null ? formato.name() : FormatoFuncion.DOS_D.name());

        app.admin().guardarFuncion(this, dto);
    }

    public Integer idPelicula() {
        return pelicula != null ? pelicula.idPelicula() : null;
    }

    public void ocupado(boolean cargando) {
        this.cargando = cargando;
        btnGuardar.setEnabled(!cargando);
        btnEliminar.setEnabled(!cargando && idFuncionEdicion != null);
        btnLimpiar.setEnabled(!cargando);
        btnVolver.setEnabled(!cargando);
        btnActualizar.setEnabled(!cargando);
        for (JButton horario : botonesHorario) {
            horario.setEnabled(!cargando);
        }
        setCursor(cargando ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    public void mostrarCines(List<CineDTO> cines) {
        ignorarCambioCine = true;
        try {
            cmbCine.removeAllItems();
            if (cines != null) {
                for (CineDTO c : cines) {
                    cmbCine.addItem(c);
                }
            }
        } finally {
            ignorarCambioCine = false;
        }
        if (cmbCine.getItemCount() > 0) {
            cmbCine.setSelectedIndex(0);
        }
    }

    public void mostrarSalas(List<SalaDTO> salas) {
        // Ignora una respuesta atrasada de otro cine
        if (salas != null && !salas.isEmpty()
                && cmbCine.getSelectedItem() instanceof CineDTO cine
                && !cine.idCine().equals(salas.get(0).idCine())) {
            return;
        }
        cmbSala.removeAllItems();
        if (salas != null) {
            for (SalaDTO s : salas) {
                cmbSala.addItem(s);
            }
            for (SalaDTO s : salas) {
                if (idSalaPendiente != null && idSalaPendiente.equals(s.idSala())) {
                    cmbSala.setSelectedItem(s);
                    idSalaPendiente = null;
                }
            }
        }
    }

    public void mostrarFunciones(List<FuncionDTO> funciones) {
        List<FuncionDTO> ordenadas = (funciones != null ? funciones : List.<FuncionDTO>of())
                .stream()
                .sorted(Comparator.comparing(FuncionDTO::fechaHora,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        pnlHorarios.removeAll();
        botonesHorario.clear();
        if (ordenadas.isEmpty()) {
            JLabel vacio = EstiloStoryboard.etiqueta(
                    "Esta película todavía no tiene funciones.", Font.PLAIN, 14, Tema.MUTED);
            vacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            pnlHorarios.add(vacio);
        }
        ordenadas.stream().map(FuncionDTO::tipo).distinct().sorted().forEach(tipo -> {
            JLabel titulo = EstiloStoryboard.etiqueta(
                    tipo.toUpperCase(), Font.BOLD, 17, Tema.TEXTO);
            titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
            pnlHorarios.add(titulo);
            pnlHorarios.add(Box.createVerticalStrut(8));

            JPanel rejilla = new JPanel(new GridLayout(0, 5, 12, 8));
            rejilla.setOpaque(false);
            ordenadas.stream()
                    .filter(f -> f.tipo().equals(tipo))
                    .forEach(f -> rejilla.add(crearHorario(f)));
            rejilla.setAlignmentX(Component.CENTER_ALIGNMENT);
            pnlHorarios.add(rejilla);
            pnlHorarios.add(Box.createVerticalStrut(14));
        });
        pnlHorarios.revalidate();
        pnlHorarios.repaint();
    }

    /** Capsula "28/11 10:30" con lapiz; al hacer clic se edita esa funcion. */
    private JButton crearHorario(FuncionDTO f) {
        JButton boton = EstiloStoryboard.boton(
                f.fechaHora() == null ? "Sin hora" : f.fechaHora().format(FORMATO_CAPSULA),
                EstiloStoryboard.CAMPO_VINO);
        boton.setBorder(new EmptyBorder(6, 4, 6, 4));
        boton.setFont(Tema.fuente(Font.BOLD, 13));
        boton.setIcon(Tema.iconoLapiz(13, Tema.TEXTO));
        boton.setHorizontalTextPosition(SwingConstants.LEFT);
        boton.setIconTextGap(8);
        boton.setToolTipText(f.cine() + " · Sala " + f.numeroSala() + " · " + f.formato()
                + " · " + f.aforo() + " lugares");
        boton.setEnabled(!cargando);
        boton.addActionListener(e -> cargarFuncionEnFormulario(f));
        botonesHorario.add(boton);
        return boton;
    }

    public void limpiarFormulario() {
        this.idFuncionEdicion = null;
        this.idSalaPendiente = null;
        lblModoFormulario.setText("Agregar función:");
        btnGuardar.setText("AGREGAR");
        btnEliminar.setEnabled(false);
        txtFecha.setText(LocalDate.now().plusDays(1).format(FORMATO_FECHA));
        txtHora.setText("18:30");
        if (cmbTipo.getItemCount() > 0) cmbTipo.setSelectedIndex(0);
        if (cmbFormato.getItemCount() > 0) cmbFormato.setSelectedIndex(0);
        lblError.setText(" ");
        Tema.marcarError(txtFecha, false);
        Tema.marcarError(txtHora, false);
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }
}
