package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import modelo.Cliente;
import modelo.Equipo;
import modelo.EstadoOrden;
import modelo.FabricaEquipos;
import modelo.OrdenReparacion;
import modelo.Repuesto;

/*
 * TallerDAOArchivo.java — DAO (implementación con archivos de texto)
 * Es la ÚNICA clase que sabe dónde y cómo se guardan los datos.
 * No muestra mensajes: si algo falla avisa por consola y con el return.
 *
 * Tres archivos en la carpeta del proyecto, una línea por registro, campos separados por ";":
 *
 *   clientes.txt   DNI;Nombre;Teléfono
 *                  30111222;Ana Pérez;351-5550001
 *
 *   ordenes.txt    Nro;DNI;Tipo;Marca;Modelo;Falla;Extra;Estado;Ingreso;Entrega;Horas;Urgente
 *                  1;30111222;Notebook;Lenovo;IdeaPad 3;No enciende;15.6;EN_REPARACION;2026-11-20;-;2.5;false
 *
 *   repuestos.txt  NroOrden;Nombre;PrecioUnitario;Cantidad
 *                  1;SSD 480 GB;45000.0;1
 */
public class TallerDAOArchivo implements TallerDAO {

    private static final String ARCHIVO_CLIENTES  = "clientes.txt";
    private static final String ARCHIVO_ORDENES   = "ordenes.txt";
    private static final String ARCHIVO_REPUESTOS = "repuestos.txt";
    private static final String SEP = ";";
    private static final String SIN_FECHA = "-";

    // ══════════════ LEER ══════════════

    @Override
    public ArrayList<Cliente> cargarClientes() {
        ArrayList<Cliente> lista = new ArrayList<>();
        for (String linea : leerLineas(ARCHIVO_CLIENTES)) {
            try {
                String[] p = linea.split(SEP, -1);
                lista.add(new Cliente(p[0], p[1], p[2]));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Línea de cliente ignorada (formato inválido): " + linea);
            }
        }
        return lista;
    }

    @Override
    public ArrayList<OrdenReparacion> cargarOrdenes(ArrayList<Cliente> clientes) {
        // 1) Primero los repuestos, agrupados por número de orden.
        HashMap<Integer, ArrayList<Repuesto>> repuestosPorOrden = new HashMap<>();
        for (String linea : leerLineas(ARCHIVO_REPUESTOS)) {
            try {
                String[] p = linea.split(SEP, -1);
                int nro = Integer.parseInt(p[0]);
                Repuesto r = new Repuesto(p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3]));
                repuestosPorOrden.computeIfAbsent(nro, k -> new ArrayList<>()).add(r);
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Línea de repuesto ignorada (formato inválido): " + linea);
            }
        }

        // 2) Después las órdenes, enlazando cliente y repuestos.
        ArrayList<OrdenReparacion> lista = new ArrayList<>();
        for (String linea : leerLineas(ARCHIVO_ORDENES)) {
            try {
                lista.add(deTexto(linea, clientes, repuestosPorOrden));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | DateTimeParseException e) {
                System.out.println("Línea de orden ignorada (" + e.getMessage() + "): " + linea);
            }
        }
        return lista;
    }

    // Lee todas las líneas no vacías de un archivo. Si no existe devuelve una lista vacía.
    private ArrayList<String> leerLineas(String nombreArchivo) {
        ArrayList<String> lineas = new ArrayList<>();
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            return lineas;   // primera vez: no hay datos guardados
        }
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException e) {
            System.out.println("Error al leer " + nombreArchivo + ": " + e.getMessage());
        }
        return lineas;
    }

    // ══════════════ ESCRIBIR ══════════════

    @Override
    public boolean guardarClientes(ArrayList<Cliente> clientes) {
        ArrayList<String> lineas = new ArrayList<>();
        for (Cliente c : clientes) {
            lineas.add(c.getDni() + SEP + c.getNombre() + SEP + c.getTelefono());
        }
        return escribirLineas(ARCHIVO_CLIENTES, lineas);
    }

    @Override
    public boolean guardarOrdenes(ArrayList<OrdenReparacion> ordenes) {
        ArrayList<String> lineasOrdenes = new ArrayList<>();
        ArrayList<String> lineasRepuestos = new ArrayList<>();
        for (OrdenReparacion o : ordenes) {
            lineasOrdenes.add(aTexto(o));
            for (Repuesto r : o.getRepuestos()) {
                lineasRepuestos.add(o.getNumero() + SEP + r.getNombre() + SEP
                        + r.getPrecioUnitario() + SEP + r.getCantidad());
            }
        }
        // Las dos escrituras tienen que salir bien.
        boolean ordenesOk = escribirLineas(ARCHIVO_ORDENES, lineasOrdenes);
        boolean repuestosOk = escribirLineas(ARCHIVO_REPUESTOS, lineasRepuestos);
        return ordenesOk && repuestosOk;
    }

    // Sobrescribe el archivo completo con las líneas recibidas.
    private boolean escribirLineas(String nombreArchivo, ArrayList<String> lineas) {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreArchivo, StandardCharsets.UTF_8))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar " + nombreArchivo + ": " + e.getMessage());
            return false;
        }
    }

    // ══════════════ CONVERSIÓN OBJETO ⇄ TEXTO ══════════════

    private String aTexto(OrdenReparacion o) {
        Equipo e = o.getEquipo();
        return o.getNumero() + SEP
             + o.getCliente().getDni() + SEP
             + e.getTipo() + SEP
             + e.getMarca() + SEP
             + e.getModelo() + SEP
             + e.getFalla() + SEP
             + e.getDatoExtraParaGuardar() + SEP
             + o.getEstado().name() + SEP
             + o.getFechaIngreso() + SEP
             + (o.getFechaEntrega() == null ? SIN_FECHA : o.getFechaEntrega().toString()) + SEP
             + o.getHorasTrabajo() + SEP
             + o.isUrgente();
    }

    private OrdenReparacion deTexto(String linea, ArrayList<Cliente> clientes,
                                    HashMap<Integer, ArrayList<Repuesto>> repuestosPorOrden) {
        String[] p = linea.split(SEP, -1);

        int numero = Integer.parseInt(p[0]);
        Cliente cliente = buscarPorDni(clientes, p[1]);
        if (cliente == null) {
            throw new IllegalArgumentException("cliente " + p[1] + " inexistente");
        }
        Equipo equipo = FabricaEquipos.crear(p[2], p[3], p[4], p[5], p[6]);
        if (equipo == null) {
            throw new IllegalArgumentException("tipo de equipo desconocido: " + p[2]);
        }
        EstadoOrden estado = EstadoOrden.valueOf(p[7]);                 // texto → enum
        LocalDate ingreso = LocalDate.parse(p[8]);                       // texto → fecha
        LocalDate entrega = SIN_FECHA.equals(p[9]) ? null : LocalDate.parse(p[9]);
        double horas = Double.parseDouble(p[10]);
        boolean urgente = Boolean.parseBoolean(p[11]);

        OrdenReparacion o = new OrdenReparacion(numero, cliente, equipo, ingreso, urgente);
        ArrayList<Repuesto> repuestos = repuestosPorOrden.getOrDefault(numero, new ArrayList<>());
        o.restaurar(estado, horas, repuestos, entrega);
        return o;
    }

    private Cliente buscarPorDni(ArrayList<Cliente> clientes, String dni) {
        for (Cliente c : clientes) {
            if (c.getDni().equals(dni)) {
                return c;
            }
        }
        return null;
    }
}
