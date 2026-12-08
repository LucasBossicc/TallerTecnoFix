package modelo;

/*
 * Repuesto.java — MODELO
 * Una pieza que se usa en la reparación (disco SSD, pasta térmica, batería...).
 * Implementa Presupuestable: su presupuesto es precio unitario x cantidad.
 */
public class Repuesto implements Presupuestable {

    private String nombre;
    private double precioUnitario;
    private int cantidad;

    public Repuesto(String nombre, double precioUnitario, int cantidad) {
        setNombre(nombre);
        setPrecioUnitario(precioUnitario);
        setCantidad(cantidad);
    }

    @Override
    public double calcularPresupuesto() {
        return precioUnitario * cantidad;
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El repuesto necesita un nombre.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioUnitario() { return precioUnitario; }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio del repuesto debe ser mayor a 0.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getCantidad() { return cantidad; }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 50) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 50.");
        }
        this.cantidad = cantidad;
    }

    @Override
    public String toString() {
        return cantidad + " x " + nombre + " — " + presupuestoFormateado();
    }
}
