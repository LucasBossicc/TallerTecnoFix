package modelo;

/*
 * FabricaEquipos.java — MODELO
 * Crea la subclase correcta de Equipo a partir del tipo (texto).
 * La usan el Controlador (al cargar una orden nueva) y el DAO (al leer el archivo).
 * Devuelve null si el tipo no existe.
 *
 * "extra" es el dato propio de cada tipo:
 *   Notebook         → pulgadas (ej. "15.6")
 *   PC de escritorio → "SI" si es gamer
 *   Tablet           → "SI" si tiene la pantalla rota
 */
public class FabricaEquipos {

    public static final String[] TIPOS = {"Notebook", "PC de escritorio", "Tablet"};

    public static Equipo crear(String tipo, String marca, String modelo, String falla, String extra) {
        if (tipo == null) {
            return null;
        }
        switch (tipo) {
            case "Notebook":
                // Puede lanzar NumberFormatException: quien llama decide qué hacer.
                return new Notebook(marca, modelo, falla, Double.parseDouble(extra.trim().replace(',', '.')));
            case "PC de escritorio":
                return new PCEscritorio(marca, modelo, falla, "SI".equalsIgnoreCase(extra));
            case "Tablet":
                return new Tablet(marca, modelo, falla, "SI".equalsIgnoreCase(extra));
            default:
                return null;
        }
    }
}
