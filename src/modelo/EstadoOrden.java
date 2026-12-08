package modelo;

/*
 * EstadoOrden.java — MODELO (enum)
 * Los estados por los que pasa una orden de reparación.
 * Cada valor guarda un texto para mostrar y sabe cuál es el estado que le sigue.
 *
 *   RECIBIDO → EN_DIAGNOSTICO → EN_REPARACION → LISTO → ENTREGADO
 *   (CANCELADO se puede alcanzar desde cualquier estado anterior a LISTO)
 */
public enum EstadoOrden {

    RECIBIDO("Recibido"),
    EN_DIAGNOSTICO("En diagnóstico"),
    EN_REPARACION("En reparación"),
    LISTO("Listo para retirar"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String texto;   // lo que ve el usuario

    // El constructor de un enum es siempre private.
    private EstadoOrden(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    // Devuelve el estado siguiente en el circuito normal, o null si no hay siguiente.
    public EstadoOrden siguiente() {
        switch (this) {
            case RECIBIDO:       return EN_DIAGNOSTICO;
            case EN_DIAGNOSTICO: return EN_REPARACION;
            case EN_REPARACION:  return LISTO;
            case LISTO:          return ENTREGADO;
            default:             return null;   // ENTREGADO y CANCELADO no avanzan
        }
    }

    // Una orden en un estado final ya no se puede modificar.
    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }

    // Solo mientras se diagnostica o se repara se pueden cargar repuestos y horas.
    public boolean permiteTrabajo() {
        return this == EN_DIAGNOSTICO || this == EN_REPARACION;
    }

    @Override
    public String toString() {
        return texto;
    }
}
