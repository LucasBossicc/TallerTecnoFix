package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import modelo.EstadoOrden;

/*
 * Estilo.java — VISTA
 * Paleta y tipografías de toda la app en un solo lugar (consistencia, heurística 4).
 * Regla 60-30-10: fondo neutro, azul secundario, naranja solo para la acción principal.
 */
public class Estilo {

    public static final Color FONDO      = new Color(0xF4F6F8);   // 60 % neutro
    public static final Color PRIMARIO   = new Color(0x1F4E79);   // 30 % azul (sidebar, títulos)
    public static final Color ACENTO     = new Color(0xE8710A);   // 10 % acción principal
    public static final Color TEXTO_SUAVE = new Color(0x5F6B7A);
    public static final Color EXITO      = new Color(0x2E7D32);
    public static final Color ERROR      = new Color(0xC62828);
    public static final Color ADVERTENCIA = new Color(0xEF6C00);

    public static final Font TITULO   = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font NORMAL   = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font CHICA    = new Font("SansSerif", Font.PLAIN, 12);

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        l.setForeground(PRIMARIO);
        return l;
    }

    // Botón de la acción principal: lleno y con color de acento.
    public static JButton botonPrincipal(String texto) {
        JButton b = new JButton(texto);
        b.setFont(SUBTITULO);
        b.setBackground(ACENTO);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Botón secundario: neutro, menos peso visual.
    public static JButton botonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFont(NORMAL);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Botón de acción destructiva: rojo y separado del resto.
    public static JButton botonPeligro(String texto) {
        JButton b = botonSecundario(texto);
        b.setForeground(ERROR);
        return b;
    }

    // Color fijo para cada estado (siempre acompañado del texto: no depende solo del color).
    public static Color colorEstado(EstadoOrden e) {
        switch (e) {
            case RECIBIDO:       return TEXTO_SUAVE;
            case EN_DIAGNOSTICO: return PRIMARIO;
            case EN_REPARACION:  return ADVERTENCIA;
            case LISTO:          return EXITO;
            case ENTREGADO:      return new Color(0x37474F);
            default:             return ERROR;   // CANCELADO
        }
    }
}
