package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JPanel;

/*
 * GraficoBarras.java — VISTA
 * Gráfico de barras horizontales dibujado a mano con Graphics2D.
 * Solo dibuja lo que le entregan (etiquetas y valores): no calcula ni busca datos.
 */
public class GraficoBarras extends JPanel {

    private String titulo = "";
    private ArrayList<String> etiquetas = new ArrayList<>();
    private ArrayList<Double> valores = new ArrayList<>();
    private boolean esMoneda = false;

    public GraficoBarras() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(520, 280));
    }

    public void setDatos(String titulo, ArrayList<String> etiquetas, ArrayList<Double> valores, boolean esMoneda) {
        this.titulo = titulo;
        this.etiquetas = etiquetas;
        this.valores = valores;
        this.esMoneda = esMoneda;
        repaint();   // nunca se llama a paintComponent a mano
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);                       // limpia el dibujo anterior
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Estilo.PRIMARIO);
        g2.setFont(Estilo.SUBTITULO);
        g2.drawString(titulo, 16, 26);

        if (valores.isEmpty()) {
            g2.setColor(Estilo.TEXTO_SUAVE);
            g2.setFont(Estilo.NORMAL);
            g2.drawString("Todavía no hay datos para graficar.", 16, 60);
            g2.dispose();
            return;
        }

        double maximo = 1;                             // arranca en 1: evita dividir por cero
        for (double v : valores) {
            maximo = Math.max(maximo, v);
        }

        int xBarras = 190;
        int anchoZona = getWidth() - xBarras - 120;
        int alto = 24;
        int separacion = 10;
        int y = 46;

        g2.setFont(Estilo.CHICA);
        for (int i = 0; i < valores.size(); i++) {
            double v = valores.get(i);
            int largo = (int) (anchoZona * v / maximo);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(etiquetas.get(i), 16, y + 16);

            g2.setColor(i % 2 == 0 ? Estilo.PRIMARIO : new Color(0x4A7FB0));
            g2.fillRect(xBarras, y, Math.max(largo, 2), alto);

            g2.setColor(Color.BLACK);
            String texto = esMoneda ? String.format("$ %,.0f", v)
                         : (v == Math.floor(v) ? String.valueOf((long) v) : String.format("%.2f", v));
            g2.drawString(texto, xBarras + Math.max(largo, 2) + 8, y + 16);

            y += alto + separacion;
        }
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        int filas = Math.max(valores.size(), 3);
        return new Dimension(520, 60 + filas * 34);
    }
}
