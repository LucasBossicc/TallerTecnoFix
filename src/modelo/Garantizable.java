package modelo;

/*
 * Garantizable.java — MODELO (interfaz)
 * Contrato: "puede ofrecer garantía". La implementa OrdenReparacion.
 */
public interface Garantizable {

    int getDiasGarantia();

    default String textoGarantia() {
        int dias = getDiasGarantia();
        if (dias == 0) {
            return "Sin garantía";
        }
        return dias + " días de garantía";
    }
}
