package dao;

import java.util.ArrayList;
import modelo.Cliente;
import modelo.OrdenReparacion;

/*
 * TallerDAO.java — DAO (interfaz = el contrato de persistencia)
 * El Controlador solo conoce esta interfaz. Si mañana los datos se guardan en una
 * base de datos, se crea otra clase que la implemente y se cambia UNA línea en el main.
 */
public interface TallerDAO {

    // Si no hay datos guardados devuelven una lista vacía (no es un error).
    ArrayList<Cliente> cargarClientes();

    // Las órdenes necesitan los clientes ya cargados para enlazarse con ellos por DNI.
    ArrayList<OrdenReparacion> cargarOrdenes(ArrayList<Cliente> clientes);

    // Devuelven true si se guardó bien y false si falló: el Controlador decide qué hacer.
    boolean guardarClientes(ArrayList<Cliente> clientes);

    boolean guardarOrdenes(ArrayList<OrdenReparacion> ordenes);
}
