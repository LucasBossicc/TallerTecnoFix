package modelo;

/*
 * Cliente.java — MODELO
 * El dueño del equipo. Una orden de reparación referencia a un Cliente
 * (no copia sus datos): si el cliente tiene varias órdenes, todas apuntan al mismo objeto.
 */
public class Cliente {

    private String dni;
    private String nombre;
    private String telefono;

    public Cliente(String dni, String nombre, String telefono) {
        setDni(dni);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getDni() { return dni; }

    public void setDni(String dni) {
        if (dni == null || !dni.trim().matches("\\d{7,8}")) {
            throw new IllegalArgumentException("El DNI debe tener 7 u 8 números, sin puntos.");
        }
        this.dni = dni.trim();
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre debe tener al menos 3 letras.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9 +-]{6,20}")) {
            throw new IllegalArgumentException("El teléfono solo puede tener números, espacios, + o - (6 a 20 caracteres).");
        }
        this.telefono = telefono.trim();
    }

    // Lo usa el combo y la lista de la vista para mostrar al cliente.
    @Override
    public String toString() {
        return nombre + " (DNI " + dni + ")";
    }
}
