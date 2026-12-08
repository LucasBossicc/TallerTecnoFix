package vista;

import controlador.TallerController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.EstadoOrden;
import modelo.OrdenReparacion;

/*
 * PanelOrdenes.java — VISTA
 * Pantalla principal: tabla de órdenes con filtro por estado y botones de acción.
 * Los eventos solo juntan lo que el usuario eligió y llaman al Controlador.
 */
public class PanelOrdenes extends JPanel {

    private TallerController controlador;

    private final DefaultTableModel modeloTabla;
    private final JTable tblOrdenes;
    private final JComboBox<String> cmbFiltro;
    private final JLabel lblVacio;

    public PanelOrdenes() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // ── Arriba: título y filtro (los filtros siempre van arriba de los datos) ──
        JPanel pnlArriba = new JPanel(new BorderLayout());
        pnlArriba.setOpaque(false);
        pnlArriba.add(Estilo.titulo("Órdenes de reparación"), BorderLayout.WEST);

        JPanel pnlFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pnlFiltro.setOpaque(false);
        JLabel lblFiltro = new JLabel("Mostrar:");
        lblFiltro.setFont(Estilo.NORMAL);
        cmbFiltro = new JComboBox<>();
        cmbFiltro.addItem("Todas");
        for (EstadoOrden e : EstadoOrden.values()) {   // el combo se llena desde el enum
            cmbFiltro.addItem(e.getTexto());
        }
        cmbFiltro.addActionListener(evt -> controlador.filtrar(cmbFiltro.getSelectedIndex()));
        pnlFiltro.add(lblFiltro);
        pnlFiltro.add(cmbFiltro);
        pnlArriba.add(pnlFiltro, BorderLayout.EAST);

        lblVacio = new JLabel("Todavía no hay órdenes. Hacé clic en \"Nueva orden\" para registrar el primer equipo.");
        lblVacio.setFont(Estilo.NORMAL);
        lblVacio.setForeground(Estilo.TEXTO_SUAVE);
        lblVacio.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        lblVacio.setVisible(false);
        pnlArriba.add(lblVacio, BorderLayout.SOUTH);
        add(pnlArriba, BorderLayout.NORTH);

        // ── Centro: la tabla (con scroll) ──
        String[] columnas = {"N°", "Cliente", "Equipo", "Falla", "Estado", "Ingreso", "Días", "Presupuesto", "Urgente"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;   // la tabla es solo de lectura: se modifica con los botones
            }

            @Override
            public Class<?> getColumnClass(int col) {
                return col == 8 ? Boolean.class : Object.class;   // Boolean se dibuja como casillero
            }
        };
        tblOrdenes = new JTable(modeloTabla);
        tblOrdenes.setFont(Estilo.NORMAL);
        tblOrdenes.setRowHeight(26);
        tblOrdenes.getTableHeader().setFont(Estilo.SUBTITULO);
        tblOrdenes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblOrdenes.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblOrdenes.getColumnModel().getColumn(2).setPreferredWidth(220);
        tblOrdenes.getColumnModel().getColumn(3).setPreferredWidth(200);
        tblOrdenes.getColumnModel().getColumn(4).setPreferredWidth(140);
        tblOrdenes.getColumnModel().getColumn(6).setPreferredWidth(50);
        tblOrdenes.getColumnModel().getColumn(7).setPreferredWidth(120);
        tblOrdenes.getColumnModel().getColumn(8).setPreferredWidth(60);
        tblOrdenes.getColumnModel().getColumn(4).setCellRenderer(new RenderEstado());
        tblOrdenes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {   // doble clic = ver detalle (atajo, heurística 7)
                    controlador.verDetalle(tblOrdenes.getSelectedRow());
                }
            }
        });
        add(new JScrollPane(tblOrdenes), BorderLayout.CENTER);

        // ── Abajo: acciones. La principal destacada; las destructivas separadas a la derecha ──
        JPanel pnlBotones = new JPanel(new BorderLayout());
        pnlBotones.setOpaque(false);

        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlAcciones.setOpaque(false);
        JButton btnAvanzar = Estilo.botonPrincipal("Avanzar estado ▶");
        JButton btnHoras = Estilo.botonSecundario("Cargar horas");
        JButton btnRepuesto = Estilo.botonSecundario("Agregar repuesto");
        JButton btnDetalle = Estilo.botonSecundario("Ver detalle");
        btnAvanzar.setToolTipText("Pasa la orden al siguiente estado del circuito");
        btnDetalle.setToolTipText("También podés hacer doble clic en la fila");
        pnlAcciones.add(btnAvanzar);
        pnlAcciones.add(btnHoras);
        pnlAcciones.add(btnRepuesto);
        pnlAcciones.add(btnDetalle);

        JPanel pnlPeligro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlPeligro.setOpaque(false);
        JButton btnCancelar = Estilo.botonPeligro("Cancelar orden");
        JButton btnEliminar = Estilo.botonPeligro("Eliminar");
        pnlPeligro.add(btnCancelar);
        pnlPeligro.add(btnEliminar);

        pnlBotones.add(pnlAcciones, BorderLayout.WEST);
        pnlBotones.add(pnlPeligro, BorderLayout.EAST);
        add(pnlBotones, BorderLayout.SOUTH);

        // ── Eventos: una línea que llama al Controlador (salvo los que preguntan algo antes) ──
        btnAvanzar.addActionListener(evt -> controlador.avanzarEstado(tblOrdenes.getSelectedRow()));
        btnDetalle.addActionListener(evt -> controlador.verDetalle(tblOrdenes.getSelectedRow()));
        btnHoras.addActionListener(evt -> pedirHoras());
        btnRepuesto.addActionListener(evt -> pedirRepuesto());
        btnCancelar.addActionListener(evt -> confirmarCancelacion());
        btnEliminar.addActionListener(evt -> confirmarEliminacion());
    }

    public void setControlador(TallerController controlador) {
        this.controlador = controlador;
    }

    // ← el Controlador llama acá con la lista (ya filtrada) que le dio el Modelo
    public void actualizarTabla(ArrayList<OrdenReparacion> ordenes, boolean sinOrdenes) {
        modeloTabla.setRowCount(0);
        for (OrdenReparacion o : ordenes) {
            modeloTabla.addRow(new Object[]{
                o.getNumero(),
                o.getCliente().getNombre(),
                o.getEquipo().descripcion(),
                o.getEquipo().getFalla(),
                o.getEstado(),
                o.getFechaIngreso(),
                o.getDiasEnTaller() + (o.estaAtrasada() ? " ⚠" : ""),
                o.presupuestoFormateado(),
                o.isUrgente()
            });
        }
        lblVacio.setVisible(sinOrdenes);   // estado vacío: explica qué hacer
    }

    // ── Diálogos que juntan datos antes de llamar al Controlador ──

    private void pedirHoras() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila < 0) {
            controlador.registrarHoras(fila, null);   // el Controlador avisa que falta elegir
            return;
        }
        String horas = JOptionPane.showInputDialog(this,
                "Horas de trabajo totales de la orden N° " + modeloTabla.getValueAt(fila, 0) + ":",
                "Cargar horas", JOptionPane.QUESTION_MESSAGE);
        controlador.registrarHoras(fila, horas);   // null si canceló: el Controlador no hace nada
    }

    private void pedirRepuesto() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila < 0) {
            controlador.agregarRepuesto(fila, null, null, null);
            return;
        }
        JTextField tfNombre = new JTextField();
        JTextField tfPrecio = new JTextField();
        JTextField tfCantidad = new JTextField("1");
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Repuesto *"));
        form.add(tfNombre);
        form.add(new JLabel("Precio unitario ($) *"));
        form.add(tfPrecio);
        form.add(new JLabel("Cantidad *"));
        form.add(tfCantidad);
        int ok = JOptionPane.showConfirmDialog(this, form,
                "Agregar repuesto a la orden N° " + modeloTabla.getValueAt(fila, 0),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            controlador.agregarRepuesto(fila, tfNombre.getText(), tfPrecio.getText(), tfCantidad.getText());
        }
    }

    private void confirmarCancelacion() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila >= 0) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "¿Cancelar la orden N° " + modeloTabla.getValueAt(fila, 0) + " de "
                    + modeloTabla.getValueAt(fila, 1) + "?\nSolo se le cobrará el diagnóstico.",
                    "Confirmar cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) { return; }
        }
        controlador.cancelarOrden(fila);
    }

    private void confirmarEliminacion() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila >= 0) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "¿Eliminar la orden N° " + modeloTabla.getValueAt(fila, 0) + " de "
                    + modeloTabla.getValueAt(fila, 1) + "?\nEsta acción no se puede deshacer.",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) { return; }
        }
        controlador.eliminarOrden(fila);
    }

    // Pinta la columna Estado con su color (el texto sigue estando: no depende solo del color).
    private static class RenderEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                                                       boolean foco, int fila, int col) {
            JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, valor, sel, foco, fila, col);
            if (valor instanceof EstadoOrden && !sel) {
                celda.setForeground(Estilo.colorEstado((EstadoOrden) valor));
            }
            celda.setFont(celda.getFont().deriveFont(Font.BOLD));
            return celda;
        }
    }
}
