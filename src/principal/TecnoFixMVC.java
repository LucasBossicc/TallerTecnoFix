package principal;

import controlador.TallerController;
import dao.TallerDAO;
import dao.TallerDAOArchivo;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.Taller;
import vista.VentanaPrincipal;

/*
 * TecnoFixMVC.java — PRINCIPAL (no es ninguna capa: solo arma y conecta)
 *
 * Orden de armado:
 *   1) Modelo      → no necesita a nadie
 *   2) DAO         → acá, y SOLO acá, se elige DÓNDE se guardan los datos
 *   3) Vista       → todavía no conoce al Controlador
 *   4) Controlador → recibe Modelo, Vista y DAO
 *   5) La Vista recibe al Controlador, se cargan los datos y recién ahí se muestra.
 */
public class TecnoFixMVC {

    public static void main(String[] args) {
        try {
            // Aspecto nativo del sistema operativo (Windows, macOS o Linux).
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo aplicar el aspecto del sistema: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            Taller modelo = new Taller();                        // ① Modelo
            TallerDAO dao = new TallerDAOArchivo();              // ② DAO: el tipo es la interfaz
            VentanaPrincipal vista = new VentanaPrincipal();     // ③ Vista
            TallerController controlador =
                    new TallerController(modelo, vista, dao);    // ④ Controlador
            vista.setControlador(controlador);                   // ⑤ la Vista conoce al Controlador
            controlador.iniciar();                               // ⑥ carga los datos guardados
            vista.setVisible(true);                              // ⑦ recién ahora se muestra
        });
    }
}
