package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/*
 * OrdenReparacion.java — MODELO (la clase central del taller)
 *
 * Relaciones:
 *   - REFERENCIA a un Cliente (el dueño)
 *   - CONTIENE un Equipo (Notebook, PCEscritorio o Tablet: se guarda como Equipo → polimorfismo)
 *   - CONTIENE una lista de Repuestos
 *   - Tiene un EstadoOrden (enum)
 *
 * Reglas de negocio (viven acá porque se cumplen aunque no haya pantalla):
 *   1) Presupuesto = diagnóstico del equipo + horas x tarifa x complejidad del equipo + repuestos.
 *      Si es urgente, +25 %. Si se cancela, solo se cobra el diagnóstico.
 *   2) Los estados avanzan en orden. No se puede pasar a LISTO sin horas de trabajo cargadas.
 *   3) Repuestos y horas solo se cargan EN_DIAGNOSTICO o EN_REPARACION.
 *   4) No se puede cancelar una orden que ya está lista o entregada.
 *   5) Garantía: 90 días si se cambiaron repuestos, 30 si fue solo mano de obra (solo al entregar).
 *   6) Una orden está ATRASADA si lleva más de 7 días en el taller sin estar lista.
 */
public class OrdenReparacion implements Presupuestable, Garantizable {

    public static final double TARIFA_HORA      = 12000;
    public static final double RECARGO_URGENTE  = 0.25;
    public static final int    DIAS_PARA_ATRASO = 7;

    private int numero;
    private Cliente cliente;
    private Equipo equipo;
    private ArrayList<Repuesto> repuestos;
    private EstadoOrden estado;
    private LocalDate fechaIngreso;
    private LocalDate fechaEntrega;   // null hasta que se entrega
    private double horasTrabajo;
    private boolean urgente;

    public OrdenReparacion(int numero, Cliente cliente, Equipo equipo, LocalDate fechaIngreso, boolean urgente) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de orden debe ser positivo.");
        }
        if (cliente == null || equipo == null) {
            throw new IllegalArgumentException("La orden necesita un cliente y un equipo.");
        }
        if (fechaIngreso == null || fechaIngreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso no puede ser futura.");
        }
        this.numero = numero;
        this.cliente = cliente;
        this.equipo = equipo;
        this.fechaIngreso = fechaIngreso;
        this.urgente = urgente;
        this.repuestos = new ArrayList<>();
        this.estado = EstadoOrden.RECIBIDO;   // toda orden nueva arranca acá
        this.horasTrabajo = 0;
    }

    // ── REGLA 1: presupuesto ───────────────────────────────────
    @Override
    public double calcularPresupuesto() {
        if (estado == EstadoOrden.CANCELADO) {
            return equipo.getCostoDiagnostico();   // solo se cobra la revisión
        }
        // Polimorfismo: getCostoDiagnostico() y getFactorComplejidad() dependen del equipo real.
        double total = equipo.getCostoDiagnostico()
                     + horasTrabajo * TARIFA_HORA * equipo.getFactorComplejidad();
        // Polimorfismo con interfaz: cada Repuesto es Presupuestable.
        for (Presupuestable p : repuestos) {
            total += p.calcularPresupuesto();
        }
        if (urgente) {
            total += total * RECARGO_URGENTE;
        }
        return total;
    }

    // ── REGLA 2: avanzar de estado ─────────────────────────────
    public void avanzarEstado() {
        EstadoOrden siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new IllegalStateException("La orden está " + estado.getTexto().toLowerCase() + ": ya no avanza.");
        }
        if (siguiente == EstadoOrden.LISTO && horasTrabajo == 0) {
            throw new IllegalStateException("Cargá las horas de trabajo antes de marcarla como lista.");
        }
        estado = siguiente;
        if (estado == EstadoOrden.ENTREGADO) {
            fechaEntrega = LocalDate.now();
        }
    }

    // ── REGLA 3: repuestos y horas ─────────────────────────────
    public void agregarRepuesto(Repuesto r) {
        if (!estado.permiteTrabajo()) {
            throw new IllegalStateException("Solo se cargan repuestos en diagnóstico o en reparación.");
        }
        repuestos.add(r);
    }

    public void setHorasTrabajo(double horas) {
        if (!estado.permiteTrabajo()) {
            throw new IllegalStateException("Solo se cargan horas en diagnóstico o en reparación.");
        }
        if (horas < 0 || horas > 200) {
            throw new IllegalArgumentException("Las horas deben estar entre 0 y 200.");
        }
        this.horasTrabajo = horas;
    }

    // ── REGLA 4: cancelar ──────────────────────────────────────
    public void cancelar() {
        if (estado == EstadoOrden.LISTO || estado.esFinal()) {
            throw new IllegalStateException("No se puede cancelar una orden " + estado.getTexto().toLowerCase() + ".");
        }
        estado = EstadoOrden.CANCELADO;
    }

    // ── REGLA 5: garantía ──────────────────────────────────────
    @Override
    public int getDiasGarantia() {
        if (estado != EstadoOrden.ENTREGADO) {
            return 0;
        }
        return repuestos.isEmpty() ? 30 : 90;
    }

    // ── REGLA 6: atraso ────────────────────────────────────────
    public long getDiasEnTaller() {
        LocalDate hasta = (fechaEntrega != null) ? fechaEntrega : LocalDate.now();
        return ChronoUnit.DAYS.between(fechaIngreso, hasta);
    }

    public boolean estaAtrasada() {
        boolean sigueEnTrabajo = !estado.esFinal() && estado != EstadoOrden.LISTO;
        return sigueEnTrabajo && getDiasEnTaller() > DIAS_PARA_ATRASO;
    }

    // Solo para el DAO: deja la orden tal como estaba guardada, sin volver a recorrer los estados.
    public void restaurar(EstadoOrden estado, double horas, ArrayList<Repuesto> repuestos, LocalDate fechaEntrega) {
        if (estado == null || horas < 0 || repuestos == null) {
            throw new IllegalArgumentException("Datos guardados inválidos para la orden " + numero);
        }
        this.estado = estado;
        this.horasTrabajo = horas;
        this.repuestos = repuestos;
        this.fechaEntrega = fechaEntrega;
    }

    // ── Getters ────────────────────────────────────────────────
    public int getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }
    public Equipo getEquipo() { return equipo; }
    public EstadoOrden getEstado() { return estado; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public double getHorasTrabajo() { return horasTrabajo; }
    public boolean isUrgente() { return urgente; }

    // Se devuelve una copia: desde afuera no se puede modificar la lista sin pasar por agregarRepuesto().
    public ArrayList<Repuesto> getRepuestos() { return new ArrayList<>(repuestos); }
}
