package vista;

import controlador.TallerController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import modelo.OrdenReparacion;

/*
 * PanelReportes.java — VISTA
 * Indicadores calculados por el Modelo, lista de órdenes atrasadas y un gráfico de barras.
 */
public class PanelReportes extends JPanel {

    private TallerController controlador;

    private final JLabel lblTotal = valor();
    private final JLabel lblFacturado = valor();
    private final JLabel lblPendiente = valor();
    private final JLabel lblTicket = valor();
    private final DefaultListModel<String> modeloAtrasadas = new DefaultListModel<>();
    private final GraficoBarras grafico = new GraficoBarras();
    private final JComboBox<String> cmbAnalisis = new JComboBox<>(new String[]{
        TallerController.ANALISIS_ESTADOS,
        TallerController.ANALISIS_FACTURACION,
        TallerController.ANALISIS_COMPLEJIDAD});

    public PanelReportes() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // ── Arriba: título + 4 tarjetas de indicadores ──
        JPanel pnlArriba = new JPanel(new BorderLayout(0, 10));
        pnlArriba.setOpaque(false);
        pnlArriba.add(Estilo.titulo("Reportes del taller"), BorderLayout.NORTH);
        JPanel pnlTarjetas = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlTarjetas.setOpaque(false);
        pnlTarjetas.add(tarjeta("Órdenes registradas", lblTotal));
        pnlTarjetas.add(tarjeta("Total cobrado", lblFacturado));
        pnlTarjetas.add(tarjeta("Pendiente de cobro", lblPendiente));
        pnlTarjetas.add(tarjeta("Ticket promedio", lblTicket));
        pnlArriba.add(pnlTarjetas, BorderLayout.CENTER);
        add(pnlArriba, BorderLayout.NORTH);

        // ── Centro: gráfico con su selector de análisis ──
        JPanel pnlGrafico = new JPanel(new BorderLayout(0, 6));
        pnlGrafico.setOpaque(false);
        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlSelector.setOpaque(false);
        JLabel lblAnalisis = new JLabel("Análisis:");
        lblAnalisis.setFont(Estilo.NORMAL);
        pnlSelector.add(lblAnalisis);
        pnlSelector.add(cmbAnalisis);
        pnlGrafico.add(pnlSelector, BorderLayout.NORTH);
        JScrollPane scrollGrafico = new JScrollPane(grafico);
        scrollGrafico.setBorder(BorderFactory.createLineBorder(new Color(0xD0D7DE)));
        pnlGrafico.add(scrollGrafico, BorderLayout.CENTER);
        add(pnlGrafico, BorderLayout.CENTER);

        // ── Derecha: órdenes atrasadas ──
        JPanel pnlAtrasadas = new JPanel(new BorderLayout(0, 6));
        pnlAtrasadas.setOpaque(false);
        JLabel lblAtrasadas = new JLabel("⚠ Atrasadas (+" + OrdenReparacion.DIAS_PARA_ATRASO + " días)");
        lblAtrasadas.setFont(Estilo.SUBTITULO);
        lblAtrasadas.setForeground(Estilo.ADVERTENCIA);
        pnlAtrasadas.add(lblAtrasadas, BorderLayout.NORTH);
        JList<String> lstAtrasadas = new JList<>(modeloAtrasadas);
        lstAtrasadas.setFont(Estilo.NORMAL);
        JScrollPane scrollAtrasadas = new JScrollPane(lstAtrasadas);
        scrollAtrasadas.setPreferredSize(new java.awt.Dimension(280, 200));
        pnlAtrasadas.add(scrollAtrasadas, BorderLayout.CENTER);
        add(pnlAtrasadas, BorderLayout.EAST);

        cmbAnalisis.addActionListener(evt -> controlador.analizar((String) cmbAnalisis.getSelectedItem()));
    }

    public void setControlador(TallerController controlador) {
        this.controlador = controlador;
    }

    // ← el Controlador llama acá con los números que calculó el Modelo
    public void mostrarIndicadores(int total, double facturado, double pendiente, double ticket,
                                   ArrayList<OrdenReparacion> atrasadas) {
        lblTotal.setText(String.valueOf(total));
        lblFacturado.setText(String.format("$ %,.0f", facturado));
        lblPendiente.setText(String.format("$ %,.0f", pendiente));
        lblTicket.setText(String.format("$ %,.0f", ticket));
        modeloAtrasadas.clear();
        if (atrasadas.isEmpty()) {
            modeloAtrasadas.addElement("Ninguna: ¡todo al día!");
        }
        for (OrdenReparacion o : atrasadas) {
            modeloAtrasadas.addElement("N° " + o.getNumero() + " · " + o.getCliente().getNombre()
                    + " · " + o.getDiasEnTaller() + " días");
        }
    }

    public void mostrarGrafico(String titulo, ArrayList<String> etiquetas, ArrayList<Double> valores, boolean esMoneda) {
        grafico.setDatos(titulo, etiquetas, valores, esMoneda);
        grafico.revalidate();
    }

    private static JLabel valor() {
        JLabel l = new JLabel("-");
        l.setFont(Estilo.TITULO);
        l.setForeground(Estilo.PRIMARIO);
        return l;
    }

    private JPanel tarjeta(String titulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D7DE)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel l = new JLabel(titulo);
        l.setFont(Estilo.CHICA);
        l.setForeground(Estilo.TEXTO_SUAVE);
        p.add(l, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }
}
