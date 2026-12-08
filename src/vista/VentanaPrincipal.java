package vista;

import controlador.TallerController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import modelo.Cliente;
import modelo.Equipo;
import modelo.OrdenReparacion;
import modelo.Repuesto;

/*
 * VentanaPrincipal.java — VISTA
 * La ventana de la aplicación. Organización clásica de una app de escritorio:
 *   barra de menú (arriba) · navegación lateral (izquierda, patrón sidebar)
 *   área de contenido con CardLayout (centro) · barra de estado (abajo)
 *
 * El Controlador solo habla con esta clase; ella reparte el trabajo a cada panel.
 */
public class VentanaPrincipal extends JFrame {

    // Nombres de card: tienen que coincidir con los del add() del CardLayout.
    public static final String PANTALLA_ORDENES  = "ordenes";
    public static final String PANTALLA_NUEVA    = "nueva";
    public static final String PANTALLA_CLIENTES = "clientes";
    public static final String PANTALLA_REPORTES = "reportes";

    private TallerController controlador;

    private final PanelOrdenes panelOrdenes = new PanelOrdenes();
    private final PanelNuevaOrden panelNueva = new PanelNuevaOrden(this);
    private final PanelClientes panelClientes = new PanelClientes();
    private final PanelReportes panelReportes = new PanelReportes();

    private final JPanel panelCentral = new JPanel(new CardLayout());
    private final JLabel lblMensaje = new JLabel("Listo.");
    private final JLabel lblResumen = new JLabel(" ");
    private final ArrayList<JButton> botonesNav = new ArrayList<>();
    private final ArrayList<String> pantallasNav = new ArrayList<>();

    public VentanaPrincipal() {
        setTitle("TecnoFix — Gestión del taller de reparación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 650));
        setSize(1280, 760);
        setLocationRelativeTo(null);   // centra la ventana
        setLayout(new BorderLayout());

        setJMenuBar(crearMenu());
        add(crearSidebar(), BorderLayout.WEST);

        panelCentral.add(panelOrdenes, PANTALLA_ORDENES);
        panelCentral.add(panelNueva, PANTALLA_NUEVA);
        panelCentral.add(panelClientes, PANTALLA_CLIENTES);
        panelCentral.add(panelReportes, PANTALLA_REPORTES);
        add(panelCentral, BorderLayout.CENTER);

        add(crearBarraEstado(), BorderLayout.SOUTH);
        marcarActivo(PANTALLA_ORDENES);
    }

    // El main llama a esto después de crear el Controlador.
    public void setControlador(TallerController controlador) {
        this.controlador = controlador;
        panelOrdenes.setControlador(controlador);
        panelNueva.setControlador(controlador);
        panelClientes.setControlador(controlador);
        panelReportes.setControlador(controlador);
    }

    // ══════════════ Navegación entre vistas ══════════════

    public void mostrarPantalla(String pantalla) {
        if (PANTALLA_REPORTES.equals(pantalla)) {
            controlador.verReportes();   // los reportes se recalculan cada vez que se entra
        }
        CardLayout cl = (CardLayout) panelCentral.getLayout();
        cl.show(panelCentral, pantalla);
        marcarActivo(pantalla);
    }

    private void marcarActivo(String pantalla) {
        for (int i = 0; i < botonesNav.size(); i++) {
            boolean activo = pantallasNav.get(i).equals(pantalla);
            JButton b = botonesNav.get(i);
            b.setBackground(activo ? Color.WHITE : Estilo.PRIMARIO);
            b.setForeground(activo ? Estilo.PRIMARIO : Color.WHITE);
            b.setFont(Estilo.NORMAL.deriveFont(activo ? Font.BOLD : Font.PLAIN));
        }
    }

    // ══════════════ Métodos que llama el Controlador ══════════════

    public void actualizarTablaOrdenes(ArrayList<OrdenReparacion> ordenes, boolean sinOrdenes) {
        panelOrdenes.actualizarTabla(ordenes, sinOrdenes);
    }

    public void actualizarClientes(ArrayList<Cliente> clientes) {
        panelClientes.actualizarLista(clientes);
        panelNueva.actualizarClientes(clientes);
    }

    public void actualizarResumen(int total, int enCurso, int atrasadas, double pendiente) {
        lblResumen.setText(total + " órdenes · " + enCurso + " en curso · " + atrasadas + " atrasadas · "
                + String.format("$ %,.0f", pendiente) + " a cobrar");
    }

    public void mostrarReportes(int total, double facturado, double pendiente, double ticket,
                                ArrayList<OrdenReparacion> atrasadas) {
        panelReportes.mostrarIndicadores(total, facturado, pendiente, ticket, atrasadas);
    }

    public void mostrarGrafico(String titulo, ArrayList<String> etiquetas, ArrayList<Double> valores, boolean esMoneda) {
        panelReportes.mostrarGrafico(titulo, etiquetas, valores, esMoneda);
    }

    // Avisos breves en la barra de estado (visibilidad del estado del sistema).
    public void mostrarMensaje(String texto) {
        lblMensaje.setForeground(Estilo.EXITO);
        lblMensaje.setText("✔ " + texto);
    }

    // Advertencia que no interrumpe (ej. órdenes atrasadas al abrir la app).
    public void mostrarAviso(String texto) {
        lblMensaje.setForeground(Estilo.ADVERTENCIA);
        lblMensaje.setText("⚠ " + texto);
    }

    public void mostrarError(String texto) {
        lblMensaje.setForeground(Estilo.ERROR);
        lblMensaje.setText("✖ " + texto);
        JOptionPane.showMessageDialog(this, texto, "Revisá los datos", JOptionPane.WARNING_MESSAGE);
    }

    public void limpiarFormularioOrden() {
        panelNueva.limpiar();
    }

    public void limpiarFormularioCliente() {
        panelClientes.limpiarFormulario();
    }

    public void mostrarDetalleOrden(OrdenReparacion o) {
        Equipo e = o.getEquipo();
        StringBuilder sb = new StringBuilder();
        sb.append("ORDEN N° ").append(o.getNumero()).append("   [").append(o.getEstado().getTexto()).append("]\n\n");
        sb.append("Cliente:   ").append(o.getCliente().getNombre())
          .append("  ·  DNI ").append(o.getCliente().getDni())
          .append("  ·  Tel. ").append(o.getCliente().getTelefono()).append("\n");
        sb.append("Equipo:    ").append(e.descripcion()).append("\n");
        sb.append("Falla:     ").append(e.getFalla()).append("\n");
        sb.append("Ingreso:   ").append(o.getFechaIngreso())
          .append("  (").append(o.getDiasEnTaller()).append(" días)")
          .append(o.estaAtrasada() ? "  ⚠ ATRASADA" : "").append("\n");
        if (o.getFechaEntrega() != null) {
            sb.append("Entrega:   ").append(o.getFechaEntrega()).append("\n");
        }
        sb.append("\nPRESUPUESTO\n");
        sb.append(String.format("  Diagnóstico %-18s $ %,12.2f%n", "(" + e.getTipo() + ")", e.getCostoDiagnostico()));
        sb.append(String.format("  Mano de obra: %.1f h x $ %,.0f x complejidad %.2f%n",
                o.getHorasTrabajo(), OrdenReparacion.TARIFA_HORA, e.getFactorComplejidad()));
        if (o.getRepuestos().isEmpty()) {
            sb.append("  Sin repuestos.\n");
        }
        for (Repuesto r : o.getRepuestos()) {
            sb.append("  • ").append(r).append("\n");
        }
        if (o.isUrgente()) {
            sb.append("  Recargo por urgencia: +25 %\n");
        }
        sb.append("\n  TOTAL: ").append(o.presupuestoFormateado()).append("\n");
        sb.append("  Garantía: ").append(o.textoGarantia()).append("\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(620, 380));
        JOptionPane.showMessageDialog(this, scroll, "Detalle de la orden N° " + o.getNumero(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════ Construcción de la ventana ══════════════

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu mArchivo = new JMenu("Archivo");
        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        miSalir.addActionListener(evt -> confirmarSalida());
        mArchivo.add(miSalir);

        JMenu mVer = new JMenu("Ver");
        mVer.add(itemNavegacion("Órdenes", PANTALLA_ORDENES, KeyEvent.VK_1));
        mVer.add(itemNavegacion("Nueva orden", PANTALLA_NUEVA, KeyEvent.VK_N));
        mVer.add(itemNavegacion("Clientes", PANTALLA_CLIENTES, KeyEvent.VK_2));
        mVer.add(itemNavegacion("Reportes", PANTALLA_REPORTES, KeyEvent.VK_3));

        JMenu mAyuda = new JMenu("Ayuda");
        JMenuItem miComo = new JMenuItem("¿Cómo se usa?");
        miComo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        miComo.addActionListener(evt -> JOptionPane.showMessageDialog(this,
                "1. Cargá el cliente en \"Clientes\".\n"
              + "2. Registrá el equipo en \"Nueva orden\".\n"
              + "3. En \"Órdenes\", seleccioná la orden y usá \"Avanzar estado\":\n"
              + "   Recibido → En diagnóstico → En reparación → Listo → Entregado.\n"
              + "4. Mientras está en diagnóstico o reparación podés cargar horas y repuestos.\n"
              + "   Para marcarla como lista tiene que tener horas cargadas.\n"
              + "5. En \"Reportes\" ves lo cobrado, lo pendiente y las órdenes atrasadas.\n\n"
              + "Atajos: Ctrl+N nueva orden · Ctrl+1 órdenes · Ctrl+2 clientes · Ctrl+3 reportes.\n"
              + "Los datos se guardan solos después de cada cambio.",
                "Ayuda", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem miAcerca = new JMenuItem("Acerca de");
        miAcerca.addActionListener(evt -> JOptionPane.showMessageDialog(this,
                "TecnoFix v1.0\nGestión de un taller de reparación de PC, notebooks y tablets.\n"
              + "Proyecto final — Interfaz Gráfica · IES Siglo 21 · 2026\nAutor: Lucas Bossi",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        mAyuda.add(miComo);
        mAyuda.add(miAcerca);

        barra.add(mArchivo);
        barra.add(mVer);
        barra.add(mAyuda);
        return barra;
    }

    private JMenuItem itemNavegacion(String texto, String pantalla, int tecla) {
        JMenuItem item = new JMenuItem(texto);
        item.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(evt -> mostrarPantalla(pantalla));
        return item;
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Estilo.PRIMARIO);
        sidebar.setPreferredSize(new Dimension(200, 0));

        JLabel logo = new JLabel("<html><b>TecnoFix</b><br><span style='font-size:9px'>Taller de reparación</span></html>");
        logo.setFont(new Font("SansSerif", Font.PLAIN, 20));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 10));
        sidebar.add(logo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(4, 1, 0, 4));
        botones.setOpaque(false);
        botones.add(botonNav("Órdenes", PANTALLA_ORDENES));
        botones.add(botonNav("+ Nueva orden", PANTALLA_NUEVA));
        botones.add(botonNav("Clientes", PANTALLA_CLIENTES));
        botones.add(botonNav("Reportes", PANTALLA_REPORTES));
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        contenedor.add(botones, BorderLayout.NORTH);
        sidebar.add(contenedor, BorderLayout.CENTER);
        return sidebar;
    }

    private JButton botonNav(String texto, String pantalla) {
        JButton b = new JButton(texto);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(evt -> mostrarPantalla(pantalla));
        botonesNav.add(b);
        pantallasNav.add(pantalla);
        return b;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xD0D7DE)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        lblMensaje.setFont(Estilo.CHICA);
        lblResumen.setFont(Estilo.CHICA);
        lblResumen.setForeground(Estilo.TEXTO_SUAVE);
        barra.add(lblMensaje, BorderLayout.WEST);
        barra.add(lblResumen, BorderLayout.EAST);
        return barra;
    }

    private void confirmarSalida() {
        int ok = JOptionPane.showConfirmDialog(this, "¿Cerrar TecnoFix? Los datos ya están guardados.",
                "Salir", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
