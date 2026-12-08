package vista;

import controlador.TallerController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import modelo.Cliente;

/*
 * PanelClientes.java — VISTA
 * Lista de clientes (JList + DefaultListModel) y formulario para dar de alta uno nuevo.
 */
public class PanelClientes extends JPanel {

    private TallerController controlador;

    private final DefaultListModel<Cliente> modeloLista = new DefaultListModel<>();
    private final JList<Cliente> lstClientes = new JList<>(modeloLista);
    private final JLabel lblDetalle = new JLabel(" ");
    private final JTextField tfDni = new JTextField();
    private final JTextField tfNombre = new JTextField();
    private final JTextField tfTelefono = new JTextField();

    public PanelClientes() {
        setLayout(new BorderLayout(16, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(Estilo.titulo("Clientes"), BorderLayout.NORTH);

        // ── Izquierda: la lista ──
        JPanel pnlLista = new JPanel(new BorderLayout(0, 8));
        pnlLista.setOpaque(false);
        lstClientes.setFont(Estilo.NORMAL);
        lstClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstClientes.addListSelectionListener(evt -> {
            if (evt.getValueIsAdjusting()) {
                return;   // un clic dispara el evento dos veces: se ignora el primero
            }
            Cliente c = lstClientes.getSelectedValue();
            lblDetalle.setText(c == null ? " " : "Tel.: " + c.getTelefono());
        });
        pnlLista.add(new JScrollPane(lstClientes), BorderLayout.CENTER);
        lblDetalle.setFont(Estilo.NORMAL);
        lblDetalle.setForeground(Estilo.TEXTO_SUAVE);
        JButton btnEliminar = Estilo.botonPeligro("Eliminar cliente");
        JPanel pnlAbajo = new JPanel(new BorderLayout());
        pnlAbajo.setOpaque(false);
        pnlAbajo.add(lblDetalle, BorderLayout.WEST);
        pnlAbajo.add(btnEliminar, BorderLayout.EAST);
        pnlLista.add(pnlAbajo, BorderLayout.SOUTH);
        add(pnlLista, BorderLayout.CENTER);

        // ── Derecha: formulario de alta ──
        JPanel pnlForm = new JPanel(new GridLayout(0, 1, 4, 4));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0xD0D7DE)),
                        "Nuevo cliente", 0, 0, Estilo.SUBTITULO, Estilo.PRIMARIO),
                BorderFactory.createEmptyBorder(6, 10, 10, 10)));
        pnlForm.add(etiqueta("DNI * (sin puntos)"));
        pnlForm.add(tfDni);
        pnlForm.add(etiqueta("Nombre y apellido *"));
        pnlForm.add(tfNombre);
        pnlForm.add(etiqueta("Teléfono *"));
        pnlForm.add(tfTelefono);
        JButton btnAgregar = Estilo.botonPrincipal("Agregar cliente");
        JPanel pnlBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        pnlBoton.setOpaque(false);
        pnlBoton.add(btnAgregar);
        pnlForm.add(pnlBoton);

        JPanel pnlDerecha = new JPanel(new BorderLayout());
        pnlDerecha.setOpaque(false);
        pnlDerecha.setPreferredSize(new java.awt.Dimension(340, 0));
        pnlDerecha.add(pnlForm, BorderLayout.NORTH);
        add(pnlDerecha, BorderLayout.EAST);

        // ── Eventos ──
        btnAgregar.addActionListener(evt ->
                controlador.agregarCliente(tfDni.getText(), tfNombre.getText(), tfTelefono.getText()));
        btnEliminar.addActionListener(evt -> confirmarEliminacion());
    }

    public void setControlador(TallerController controlador) {
        this.controlador = controlador;
    }

    // ← el Controlador llama acá con la lista del Modelo
    public void actualizarLista(ArrayList<Cliente> clientes) {
        modeloLista.clear();
        for (Cliente c : clientes) {
            modeloLista.addElement(c);
        }
    }

    public void limpiarFormulario() {
        tfDni.setText("");
        tfNombre.setText("");
        tfTelefono.setText("");
        tfDni.requestFocus();
    }

    private void confirmarEliminacion() {
        Cliente c = lstClientes.getSelectedValue();
        if (c != null) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "¿Eliminar a " + c.getNombre() + "?\nEsta acción no se puede deshacer.",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) { return; }
        }
        controlador.eliminarCliente(lstClientes.getSelectedIndex());
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Estilo.NORMAL);
        return l;
    }
}
