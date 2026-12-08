package vista;

import controlador.TallerController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import modelo.Cliente;
import modelo.FabricaEquipos;

/*
 * PanelNuevaOrden.java — VISTA
 * Formulario para registrar un equipo que entra al taller.
 * Campos agrupados con TitledBorder, obligatorios marcados con *, etiquetas siempre visibles.
 */
public class PanelNuevaOrden extends JPanel {

    private static final String ELEGIR_TIPO = "Seleccioná un tipo...";

    private TallerController controlador;

    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>();
    private final JTextField tfMarca = new JTextField(20);
    private final JTextField tfModelo = new JTextField(20);
    private final JLabel lblExtra = new JLabel("Pulgadas *");
    private final JTextField tfPulgadas = new JTextField(6);
    private final JCheckBox chkExtra = new JCheckBox();
    private final JTextArea taFalla = new JTextArea(4, 30);
    private final JCheckBox chkUrgente = new JCheckBox("Urgente (+25 %)");
    private final JLabel lblAyudaTipo = new JLabel(" ");

    public PanelNuevaOrden(VentanaPrincipal ventana) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel pnlTitulo = new JPanel(new BorderLayout());
        pnlTitulo.setOpaque(false);
        pnlTitulo.add(Estilo.titulo("Nueva orden de reparación"), BorderLayout.NORTH);
        JLabel lblSub = new JLabel("Los campos con * son obligatorios.");
        lblSub.setForeground(Estilo.TEXTO_SUAVE);
        pnlTitulo.add(lblSub, BorderLayout.SOUTH);
        add(pnlTitulo, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel();
        pnlForm.setOpaque(false);
        pnlForm.setLayout(new BorderLayout(0, 12));

        // ── Grupo 1: cliente ──
        JPanel grpCliente = grupo("1. Cliente");
        JButton btnNuevoCliente = Estilo.botonSecundario("+ Cliente nuevo");
        btnNuevoCliente.addActionListener(evt -> ventana.mostrarPantalla(VentanaPrincipal.PANTALLA_CLIENTES));
        fila(grpCliente, 0, "Cliente *", cmbCliente);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 2; c.gridy = 0; c.insets = new Insets(4, 8, 4, 4);
        grpCliente.add(btnNuevoCliente, c);

        // ── Grupo 2: equipo ──
        JPanel grpEquipo = grupo("2. Equipo");
        cmbTipo.addItem(ELEGIR_TIPO);
        for (String tipo : FabricaEquipos.TIPOS) {
            cmbTipo.addItem(tipo);
        }
        cmbTipo.addActionListener(evt -> adaptarCampoExtra());
        fila(grpEquipo, 0, "Tipo de equipo *", cmbTipo);
        fila(grpEquipo, 1, "Marca *", tfMarca);
        fila(grpEquipo, 2, "Modelo *", tfModelo);
        JPanel pnlExtra = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlExtra.setOpaque(false);
        pnlExtra.add(tfPulgadas);
        pnlExtra.add(chkExtra);
        filaConEtiqueta(grpEquipo, 3, lblExtra, pnlExtra);
        lblAyudaTipo.setForeground(Estilo.TEXTO_SUAVE);
        lblAyudaTipo.setFont(Estilo.CHICA);
        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = 4; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(0, 4, 4, 4);
        grpEquipo.add(lblAyudaTipo, c);

        // ── Grupo 3: problema ──
        JPanel grpFalla = grupo("3. Problema");
        taFalla.setLineWrap(true);
        taFalla.setWrapStyleWord(true);
        taFalla.setFont(Estilo.NORMAL);
        fila(grpFalla, 0, "Falla que reporta el cliente *", new JScrollPane(taFalla));
        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = 1; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 4, 4, 4);
        chkUrgente.setOpaque(false);
        chkUrgente.setFont(Estilo.NORMAL);
        grpFalla.add(chkUrgente, c);

        JPanel pnlGrupos = new JPanel(new GridBagLayout());
        pnlGrupos.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.insets = new Insets(0, 0, 10, 0);
        g.gridy = 0; pnlGrupos.add(grpCliente, g);
        g.gridy = 1; pnlGrupos.add(grpEquipo, g);
        g.gridy = 2; pnlGrupos.add(grpFalla, g);
        g.gridy = 3; g.weighty = 1; pnlGrupos.add(new JLabel(), g);   // empuja todo hacia arriba
        pnlForm.add(pnlGrupos, BorderLayout.CENTER);
        JScrollPane scrollForm = new JScrollPane(pnlForm);   // scroll si la ventana es chica
        scrollForm.setBorder(null);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        add(scrollForm, BorderLayout.CENTER);

        // ── Botones: Guardar (principal) y Cancelar (secundario, vuelve sin cambios) ──
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlBotones.setOpaque(false);
        JButton btnCancelar = Estilo.botonSecundario("Cancelar");
        JButton btnGuardar = Estilo.botonPrincipal("Registrar orden");
        pnlBotones.add(btnCancelar);
        pnlBotones.add(btnGuardar);
        add(pnlBotones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(evt -> {
            limpiar();
            ventana.mostrarPantalla(VentanaPrincipal.PANTALLA_ORDENES);
        });
        btnGuardar.addActionListener(evt -> controlador.crearOrden(
                cmbCliente.getSelectedIndex(),
                (String) cmbTipo.getSelectedItem(),
                tfMarca.getText(),
                tfModelo.getText(),
                taFalla.getText(),
                datoExtra(),
                chkUrgente.isSelected()));

        adaptarCampoExtra();
    }

    public void setControlador(TallerController controlador) {
        this.controlador = controlador;
    }

    // ← el Controlador llama acá cuando cambia la lista de clientes
    public void actualizarClientes(ArrayList<Cliente> clientes) {
        cmbCliente.removeAllItems();
        for (Cliente cl : clientes) {
            cmbCliente.addItem(cl);
        }
        cmbCliente.setSelectedIndex(clientes.isEmpty() ? -1 : clientes.size() - 1);   // el último cargado
    }

    public void limpiar() {
        cmbTipo.setSelectedIndex(0);
        tfMarca.setText("");
        tfModelo.setText("");
        tfPulgadas.setText("");
        chkExtra.setSelected(false);
        taFalla.setText("");
        chkUrgente.setSelected(false);
    }

    // El campo extra cambia según el tipo elegido (reconocer antes que recordar).
    private void adaptarCampoExtra() {
        String tipo = (String) cmbTipo.getSelectedItem();
        tfPulgadas.setVisible("Notebook".equals(tipo));
        chkExtra.setVisible("PC de escritorio".equals(tipo) || "Tablet".equals(tipo));
        chkExtra.setOpaque(false);
        if ("Notebook".equals(tipo)) {
            lblExtra.setText("Pulgadas *");
            lblAyudaTipo.setText("Ingresá las pulgadas de la pantalla (ej. 15.6).");
        } else if ("PC de escritorio".equals(tipo)) {
            lblExtra.setText("Características");
            chkExtra.setText("Es gamer");
            lblAyudaTipo.setText("Marcá la casilla si es una PC gamer.");
        } else if ("Tablet".equals(tipo)) {
            lblExtra.setText("Características");
            chkExtra.setText("Pantalla rota");
            lblAyudaTipo.setText("Marcá la casilla si la pantalla está rota.");
        } else {
            lblExtra.setText(" ");
            lblAyudaTipo.setText("Elegí el tipo de equipo.");
        }
        revalidate();
        repaint();
    }

    private String datoExtra() {
        if (tfPulgadas.isVisible()) {
            return tfPulgadas.getText();
        }
        return chkExtra.isSelected() ? "SI" : "NO";
    }

    // ── Ayudas para armar el formulario ──

    private JPanel grupo(String titulo) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(java.awt.Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new java.awt.Color(0xD0D7DE)),
                        titulo, 0, 0, Estilo.SUBTITULO, Estilo.PRIMARIO),
                BorderFactory.createEmptyBorder(6, 10, 8, 10)));
        return p;
    }

    private void fila(JPanel panel, int y, String etiqueta, JComponent campo) {
        JLabel l = new JLabel(etiqueta);
        filaConEtiqueta(panel, y, l, campo);
    }

    private void filaConEtiqueta(JPanel panel, int y, JLabel etiqueta, JComponent campo) {
        etiqueta.setFont(Estilo.NORMAL);
        campo.setFont(Estilo.NORMAL);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y; c.anchor = GridBagConstraints.NORTHWEST; c.insets = new Insets(6, 4, 4, 12);
        panel.add(etiqueta, c);
        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = y; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 4, 4, 4);
        panel.add(campo, c);
    }
}
