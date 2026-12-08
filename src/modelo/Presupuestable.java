package modelo;

/*
 * Presupuestable.java — MODELO (interfaz)
 * Contrato: "todo lo que tiene un precio sabe calcularlo".
 * La implementan Repuesto (precio x cantidad) y OrdenReparacion (el total de la orden).
 * Cada clase dice CÓMO lo calcula; la interfaz solo dice QUÉ tiene que saber hacer.
 */
public interface Presupuestable {

    double calcularPresupuesto();

    // Método default: tiene cuerpo y lo heredan todas las clases que implementan la interfaz.
    default String presupuestoFormateado() {
        return String.format("$ %,.2f", calcularPresupuesto());
    }
}
