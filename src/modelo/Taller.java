package modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/*
 * Taller.java — MODELO (la colección)
 * Guarda los clientes y las órdenes, y sabe hacer los cálculos y reportes del negocio.
 * No sabe nada de pantallas ni de archivos.
 */
public class Taller {

    private ArrayList<Cliente> clientes = new ArrayList<>();
    private ArrayList<OrdenReparacion> ordenes = new ArrayList<>();

    // ══════════════ CLIENTES ══════════════

    public void setClientes(ArrayList<Cliente> clientes) {
        this.clientes = clientes;
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public Cliente buscarCliente(String dni) {
        for (Cliente c : clientes) {
            if (c.getDni().equals(dni)) {
                return c;
            }
        }
        return null;
    }

    public void agregarCliente(Cliente c) {
        if (buscarCliente(c.getDni()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con DNI " + c.getDni() + ".");
        }
        clientes.add(c);
    }

    // Regla: no se borra un cliente que tiene órdenes (se perdería el historial).
    public Cliente eliminarCliente(int indice) {
        Cliente c = clientes.get(indice);
        for (OrdenReparacion o : ordenes) {
            if (o.getCliente() == c) {
                throw new IllegalStateException(c.getNombre() + " tiene órdenes cargadas: no se puede eliminar.");
            }
        }
        return clientes.remove(indice);
    }

    // ══════════════ ÓRDENES ══════════════

    public void setOrdenes(ArrayList<OrdenReparacion> ordenes) {
        this.ordenes = ordenes;
    }

    public ArrayList<OrdenReparacion> getOrdenes() {
        return ordenes;
    }

    public int proximoNumero() {
        int mayor = 0;
        for (OrdenReparacion o : ordenes) {
            mayor = Math.max(mayor, o.getNumero());
        }
        return mayor + 1;
    }

    public void agregarOrden(OrdenReparacion o) {
        ordenes.add(o);
    }

    public void eliminarOrden(OrdenReparacion o) {
        ordenes.remove(o);
    }

    // null = todas
    public ArrayList<OrdenReparacion> filtrarPorEstado(EstadoOrden estado) {
        ArrayList<OrdenReparacion> resultado = new ArrayList<>();
        for (OrdenReparacion o : ordenes) {
            if (estado == null || o.getEstado() == estado) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    // ══════════════ REPORTES ══════════════

    public int cantidadOrdenes() {
        return ordenes.size();
    }

    public int cantidadEnCurso() {
        int n = 0;
        for (OrdenReparacion o : ordenes) {
            if (!o.getEstado().esFinal()) {
                n++;
            }
        }
        return n;
    }

    // Lo cobrado: solo las órdenes entregadas y las canceladas (que pagan el diagnóstico).
    public double totalFacturado() {
        double total = 0;
        for (OrdenReparacion o : ordenes) {
            if (o.getEstado().esFinal()) {
                total += o.calcularPresupuesto();
            }
        }
        return total;
    }

    // Lo que falta cobrar. Polimorfismo con interfaz: la lista es de Presupuestable.
    public double totalPendienteDeCobro() {
        ArrayList<Presupuestable> pendientes = new ArrayList<>();
        for (OrdenReparacion o : ordenes) {
            if (!o.getEstado().esFinal()) {
                pendientes.add(o);
            }
        }
        double total = 0;
        for (Presupuestable p : pendientes) {
            total += p.calcularPresupuesto();
        }
        return total;
    }

    public double ticketPromedioEntregadas() {
        double suma = 0;
        int cantidad = 0;
        for (OrdenReparacion o : ordenes) {
            if (o.getEstado() == EstadoOrden.ENTREGADO) {
                suma += o.calcularPresupuesto();
                cantidad++;
            }
        }
        return cantidad == 0 ? 0 : suma / cantidad;
    }

    public ArrayList<OrdenReparacion> ordenesAtrasadas() {
        ArrayList<OrdenReparacion> atrasadas = new ArrayList<>();
        for (OrdenReparacion o : ordenes) {
            if (o.estaAtrasada()) {
                atrasadas.add(o);
            }
        }
        return atrasadas;
    }

    // Cuántas órdenes hay en cada estado (respeta el orden del enum).
    public LinkedHashMap<String, Double> contarPorEstado() {
        LinkedHashMap<String, Double> resultado = new LinkedHashMap<>();
        for (EstadoOrden e : EstadoOrden.values()) {
            resultado.put(e.getTexto(), 0.0);
        }
        for (OrdenReparacion o : ordenes) {
            String clave = o.getEstado().getTexto();
            resultado.put(clave, resultado.get(clave) + 1);
        }
        return resultado;
    }

    // Cuánto se presupuestó por tipo de equipo (sin las canceladas).
    public LinkedHashMap<String, Double> presupuestadoPorTipoEquipo() {
        LinkedHashMap<String, Double> resultado = new LinkedHashMap<>();
        for (OrdenReparacion o : ordenes) {
            if (o.getEstado() == EstadoOrden.CANCELADO) {
                continue;
            }
            String tipo = o.getEquipo().getTipo();
            if (!resultado.containsKey(tipo)) {
                resultado.put(tipo, 0.0);
            }
            resultado.put(tipo, resultado.get(tipo) + o.calcularPresupuesto());
        }
        return resultado;
    }

    // Polimorfismo con la clase abstracta: la lista es de Equipo y cada uno
    // responde getCostoDiagnostico() y getFactorComplejidad() a su manera.
    public LinkedHashMap<String, Double> complejidadPromedioPorTipo() {
        ArrayList<Equipo> equipos = new ArrayList<>();
        for (OrdenReparacion o : ordenes) {
            equipos.add(o.getEquipo());
        }
        LinkedHashMap<String, Double> suma = new LinkedHashMap<>();
        LinkedHashMap<String, Double> cantidad = new LinkedHashMap<>();
        for (Equipo e : equipos) {
            String tipo = e.getTipo();
            suma.put(tipo, suma.getOrDefault(tipo, 0.0) + e.getFactorComplejidad());
            cantidad.put(tipo, cantidad.getOrDefault(tipo, 0.0) + 1);
        }
        LinkedHashMap<String, Double> promedio = new LinkedHashMap<>();
        for (String tipo : suma.keySet()) {
            promedio.put(tipo, suma.get(tipo) / cantidad.get(tipo));
        }
        return promedio;
    }
}
