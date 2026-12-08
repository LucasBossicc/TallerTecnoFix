package controlador;

import dao.TallerDAO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import modelo.Cliente;
import modelo.Equipo;
import modelo.EstadoOrden;
import modelo.FabricaEquipos;
import modelo.OrdenReparacion;
import modelo.Repuesto;
import modelo.Taller;
import vista.VentanaPrincipal;

/*
 * TallerController.java — CONTROLADOR
 * Recibe lo que hizo el usuario (desde la Vista, como texto o índices), lo valida,
 * lo convierte, le pide al Modelo que haga el trabajo, guarda con el DAO y le avisa a la Vista.
 * No usa ningún componente Swing: solo llama a métodos de la Vista.
 */
public class TallerController {

    public static final String ANALISIS_ESTADOS     = "Órdenes por estado";
    public static final String ANALISIS_FACTURACION = "Presupuestado por tipo de equipo";
    public static final String ANALISIS_COMPLEJIDAD = "Complejidad promedio por tipo";

    // ── Referencias a las otras capas ──
    private final Taller modelo;
    private final VentanaPrincipal vista;
    private final TallerDAO dao;

    // Lo que la tabla está mostrando ahora (puede estar filtrado por estado).
    private EstadoOrden filtroActual = null;   // null = todas
    private ArrayList<OrdenReparacion> ordenesVisibles = new ArrayList<>();

    public TallerController(Taller modelo, VentanaPrincipal vista, TallerDAO dao) {
        this.modelo = modelo;
        this.vista = vista;
        this.dao = dao;
    }

    // ══════════════ FLUJO 1 · Arranque ══════════════
    public void iniciar() {
        ArrayList<Cliente> clientes = dao.cargarClientes();          // → DAO
        modelo.setClientes(clientes);                                // → Modelo
        modelo.setOrdenes(dao.cargarOrdenes(clientes));              // → DAO → Modelo
        vista.actualizarClientes(modelo.getClientes());              // → Vista
        refrescarOrdenes();
        int atrasadas = modelo.ordenesAtrasadas().size();
        if (atrasadas == 1) {
            vista.mostrarAviso("Hay 1 orden con más de " + OrdenReparacion.DIAS_PARA_ATRASO + " días en el taller.");
        } else if (atrasadas > 1) {
            vista.mostrarAviso("Hay " + atrasadas + " órdenes con más de "
                    + OrdenReparacion.DIAS_PARA_ATRASO + " días en el taller.");
        } else {
            vista.mostrarMensaje("Datos cargados: " + modelo.cantidadOrdenes() + " órdenes.");
        }
    }

    // ══════════════ FLUJO 2 · Clientes ══════════════
    public void agregarCliente(String dni, String nombre, String telefono) {
        if (contieneSeparador(dni, nombre, telefono)) {
            vista.mostrarError("Los datos no pueden contener el símbolo ;");
            return;
        }
        try {
            Cliente nuevo = new Cliente(dni, nombre, telefono);   // el Modelo valida formato
            modelo.agregarCliente(nuevo);                          // el Modelo valida DNI repetido
            guardarClientes();
            vista.actualizarClientes(modelo.getClientes());
            vista.limpiarFormularioCliente();
            vista.mostrarMensaje("Cliente " + nuevo.getNombre() + " agregado.");
        } catch (IllegalArgumentException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void eliminarCliente(int indice) {
        if (indice < 0 || indice >= modelo.getClientes().size()) {
            vista.mostrarError("Seleccioná un cliente de la lista.");
            return;
        }
        try {
            Cliente sacado = modelo.eliminarCliente(indice);
            guardarClientes();
            vista.actualizarClientes(modelo.getClientes());
            vista.mostrarMensaje("Cliente " + sacado.getNombre() + " eliminado.");
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());   // regla del Modelo: tiene órdenes
        }
    }

    // ══════════════ FLUJO 3 · Nueva orden ══════════════
    public void crearOrden(int indiceCliente, String tipo, String marca, String modeloEquipo,
                           String falla, String extra, boolean urgente) {
        if (indiceCliente < 0 || indiceCliente >= modelo.getClientes().size()) {
            vista.mostrarError("Elegí el cliente (si es nuevo, cargalo primero en Clientes).");
            return;
        }
        if (contieneSeparador(marca, modeloEquipo, falla, extra)) {
            vista.mostrarError("Los datos no pueden contener el símbolo ;");
            return;
        }
        try {
            // El Controlador traduce la elección de pantalla en el objeto correcto.
            Equipo equipo = FabricaEquipos.crear(tipo, marca, modeloEquipo, falla, extra);
            if (equipo == null) {
                vista.mostrarError("Elegí el tipo de equipo.");
                return;
            }
            Cliente cliente = modelo.getClientes().get(indiceCliente);
            OrdenReparacion orden = new OrdenReparacion(modelo.proximoNumero(), cliente, equipo,
                    LocalDate.now(), urgente);
            modelo.agregarOrden(orden);                               // → Modelo
            guardarOrdenes();                                         // → DAO
            filtroActual = null;                                      // mostrar todas para ver la nueva
            refrescarOrdenes();                                       // → Vista
            vista.limpiarFormularioOrden();
            vista.mostrarPantalla(VentanaPrincipal.PANTALLA_ORDENES);
            vista.mostrarMensaje("Orden N° " + orden.getNumero() + " creada para " + cliente.getNombre()
                    + ". Diagnóstico: $ " + String.format("%,.0f", equipo.getCostoDiagnostico()) + ".");
        } catch (NumberFormatException e) {
            vista.mostrarError("Las pulgadas tienen que ser un número (ej. 15.6).");
        } catch (IllegalArgumentException e) {
            vista.mostrarError(e.getMessage());                       // validaciones del Modelo
        }
    }

    // ══════════════ FLUJO 4 · Trabajar sobre una orden ══════════════
    public void avanzarEstado(int fila) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o == null) { return; }
        try {
            o.avanzarEstado();   // el Modelo aplica la regla de los estados
            guardarOrdenes();
            refrescarOrdenes();
            String extra = o.getEstado() == EstadoOrden.ENTREGADO
                    ? " Total cobrado: " + o.presupuestoFormateado() + " · " + o.textoGarantia() + "."
                    : "";
            vista.mostrarMensaje("Orden N° " + o.getNumero() + " → " + o.getEstado().getTexto() + "." + extra);
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void registrarHoras(int fila, String horasTexto) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o == null || horasTexto == null) { return; }   // null = el usuario canceló el diálogo
        try {
            double horas = Double.parseDouble(horasTexto.trim().replace(',', '.'));
            o.setHorasTrabajo(horas);
            guardarOrdenes();
            refrescarOrdenes();
            vista.mostrarMensaje("Orden N° " + o.getNumero() + ": " + horas + " h cargadas. Presupuesto: "
                    + o.presupuestoFormateado());
        } catch (NumberFormatException e) {
            vista.mostrarError("Las horas tienen que ser un número (ej. 1.5).");
        } catch (IllegalArgumentException | IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void agregarRepuesto(int fila, String nombre, String precioTexto, String cantidadTexto) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o == null || nombre == null) { return; }
        if (contieneSeparador(nombre)) {
            vista.mostrarError("El nombre del repuesto no puede contener el símbolo ;");
            return;
        }
        try {
            double precio = Double.parseDouble(precioTexto.trim().replace(',', '.'));
            int cantidad = Integer.parseInt(cantidadTexto.trim());
            Repuesto r = new Repuesto(nombre, precio, cantidad);   // el Modelo valida valores
            o.agregarRepuesto(r);                                  // el Modelo valida el estado
            guardarOrdenes();
            refrescarOrdenes();
            vista.mostrarMensaje("Se agregó " + r + " a la orden N° " + o.getNumero() + ".");
        } catch (NumberFormatException e) {
            vista.mostrarError("El precio y la cantidad tienen que ser números.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void cancelarOrden(int fila) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o == null) { return; }
        try {
            o.cancelar();
            guardarOrdenes();
            refrescarOrdenes();
            vista.mostrarMensaje("Orden N° " + o.getNumero() + " cancelada. Se cobra solo el diagnóstico: "
                    + o.presupuestoFormateado() + ".");
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void eliminarOrden(int fila) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o == null) { return; }
        modelo.eliminarOrden(o);
        guardarOrdenes();
        refrescarOrdenes();
        vista.mostrarMensaje("Orden N° " + o.getNumero() + " eliminada.");
    }

    public void verDetalle(int fila) {
        OrdenReparacion o = ordenDeFila(fila);
        if (o != null) {
            vista.mostrarDetalleOrden(o);
        }
    }

    // ══════════════ FLUJO 5 · Filtro ══════════════
    // La vista manda el índice del combo: 0 = "Todas", 1..n = los valores del enum en orden.
    public void filtrar(int indice) {
        EstadoOrden[] estados = EstadoOrden.values();
        filtroActual = (indice <= 0 || indice > estados.length) ? null : estados[indice - 1];
        refrescarOrdenes();
    }

    // ══════════════ FLUJO 6 · Reportes ══════════════
    public void verReportes() {
        vista.mostrarReportes(
                modelo.cantidadOrdenes(),
                modelo.totalFacturado(),
                modelo.totalPendienteDeCobro(),
                modelo.ticketPromedioEntregadas(),
                modelo.ordenesAtrasadas());
        analizar(ANALISIS_ESTADOS);
    }

    public void analizar(String tipoAnalisis) {
        LinkedHashMap<String, Double> datos;
        boolean esMoneda = false;
        if (ANALISIS_FACTURACION.equals(tipoAnalisis)) {
            datos = modelo.presupuestadoPorTipoEquipo();
            esMoneda = true;
        } else if (ANALISIS_COMPLEJIDAD.equals(tipoAnalisis)) {
            datos = modelo.complejidadPromedioPorTipo();
        } else {
            datos = modelo.contarPorEstado();
            tipoAnalisis = ANALISIS_ESTADOS;
        }
        // El Controlador separa el Map en dos listas: la Vista solo dibuja.
        vista.mostrarGrafico(tipoAnalisis, new ArrayList<>(datos.keySet()),
                new ArrayList<>(datos.values()), esMoneda);
    }

    // ══════════════ Auxiliares ══════════════

    private void refrescarOrdenes() {
        ordenesVisibles = modelo.filtrarPorEstado(filtroActual);
        vista.actualizarTablaOrdenes(ordenesVisibles, modelo.cantidadOrdenes() == 0);
        vista.actualizarResumen(modelo.cantidadOrdenes(), modelo.cantidadEnCurso(),
                modelo.ordenesAtrasadas().size(), modelo.totalPendienteDeCobro());
    }

    private void guardarOrdenes() {
        if (!dao.guardarOrdenes(modelo.getOrdenes())) {
            vista.mostrarError("No se pudieron guardar las órdenes. Revisá la consola.");
        }
    }

    private void guardarClientes() {
        if (!dao.guardarClientes(modelo.getClientes())) {
            vista.mostrarError("No se pudieron guardar los clientes. Revisá la consola.");
        }
    }

    // Convierte la fila de la tabla (que puede estar filtrada) en la orden real.
    private OrdenReparacion ordenDeFila(int fila) {
        if (fila < 0 || fila >= ordenesVisibles.size()) {
            vista.mostrarError("Seleccioná una orden de la tabla.");
            return null;
        }
        return ordenesVisibles.get(fila);
    }

    // El ";" es el separador de los archivos: si estuviera en un dato, rompería la línea.
    private boolean contieneSeparador(String... textos) {
        for (String t : textos) {
            if (t != null && t.contains(";")) {
                return true;
            }
        }
        return false;
    }
}
