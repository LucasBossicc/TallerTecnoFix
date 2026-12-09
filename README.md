# TecnoFix — Gestión de un taller de reparación de PC

**Examen final regular · Interfaz Gráfica · IES Siglo 21 · 2026**
**Alumno:** Lucas Bossi · **Carrera:** Analista en Sistemas · **DNI:** 46.845.892

Aplicación de escritorio en **Java + Swing** con arquitectura **MVC + DAO** y persistencia en archivos de texto (`.txt`).


---

## 1. Paso a paso para ejecutarlo

### Requisitos
- **JDK 17 o superior** (probado con JDK 21).
- **Apache NetBeans** (recomendado, es el que usamos en la cursada) **o** cualquier consola con `javac`.
- No necesita librerías externas ni base de datos.

### Opción A — NetBeans 
1. Descomprimir el `.zip` (o descargar la carpeta del Drive).
2. En NetBeans: **File → Open Project…** y elegir la carpeta **`TallerTecnoFix`** (tiene el ícono de proyecto).
   - Si NetBeans avisa que regenera `build-impl.xml`, aceptar: es un archivo que NetBeans arma solo.
3. Clic derecho sobre el proyecto → **Run** (o F6). La clase principal es `principal.TecnoFixMVC`.
   - **Importante:** siempre ejecutar el **main** (`TecnoFixMVC`), no una vista suelta: si no, la vista no tiene controlador.

> Si el proyecto no abre por diferencias de versión de NetBeans: **File → New Project → Java with Ant → Java Project with Existing Sources**, nombre `TallerTecnoFix`, carpeta del proyecto = esta carpeta, y en *Source Package Folders* agregar la carpeta `src`. Main class: `principal.TecnoFixMVC`.

### Opción B — Desde la terminal de Visual Studio Code
1. En VS Code: File → Open Folder y elegir la carpeta TallerTecnoFix.
2. Abrir la terminal: Terminal → New Terminal (o Ctrl + ñ).
3. Escribir este comando y apretar Enter:
    .\ejecutar_windows.bat

Compila el proyecto y abre la aplicación. Para volver a abrirla, se repite el mismo comando.

Mac / Linux: ./ejecutar_mac_linux.sh
O a mano, desde la carpeta TallerTecnoFix:
javac -encoding UTF-8 -d build/classes src/*/*.java
java -cp build/classes principal.TecnoFixMVC

### Datos
- Los datos viven en `clientes.txt`, `ordenes.txt` y `repuestos.txt`, **en la carpeta del proyecto** (ruta relativa: hay que ejecutar desde ahí, que es lo que hace NetBeans).
- El proyecto trae **datos de ejemplo** (4 clientes y 6 órdenes, una en cada estado) para poder probarlo enseguida.
- Para arrancar de cero: borrar los tres `.txt`. La app arranca vacía y los crea sola al guardar.
- Todo se guarda automáticamente después de cada cambio: si se cierra y se vuelve a abrir, los datos siguen.

---

## 2. El tema: un taller de reparación

Elegí este tema porque me interesa la reparación de PC y notebooks: armé la herramienta que usaría un técnico para manejar su taller.

**Persona:** *Nicolás, 24 años, técnico que repara equipos en su casa.* Recibe varios equipos por semana, los tiene apilados en el escritorio y se olvida en qué estado está cada uno, cuánto le tiene que cobrar a cada cliente y cuáles hace demasiado que esperan.

**Escenario:** *Un sábado entra Martín con su PC gamer que se reinicia al jugar y la necesita urgente. Nicolás registra la orden, la diagnostica, carga 3 horas de trabajo, una pasta térmica y un cooler, y la marca como lista. El sistema le calcula el total con el recargo de urgencia y, al entregarla, le dice cuántos días de garantía tiene.*

### Qué hace la app
| Pantalla | Qué permite |
|---|---|
| **Órdenes** | Tabla con todas las órdenes, filtro por estado, avanzar estado, cargar horas, agregar repuestos, ver detalle (doble clic), cancelar y eliminar (con confirmación). |
| **Nueva orden** | Formulario agrupado (cliente / equipo / problema) con campos obligatorios marcados. El campo extra cambia según el tipo de equipo. |
| **Clientes** | Lista de clientes (JList) y alta de clientes nuevos. |
| **Reportes** | Indicadores (total cobrado, pendiente de cobro, ticket promedio), órdenes atrasadas y un gráfico de barras dibujado con Graphics2D. |

---

## 3. Arquitectura MVC + DAO

```
src/
├── modelo/       ← qué ES el taller y sus reglas (no importa nada de Swing)
├── vista/        ← lo que se ve (JFrame, paneles, gráfico)
├── controlador/  ← valida, convierte, coordina vista ↔ modelo ↔ dao
├── dao/          ← la única capa que sabe que existen los archivos .txt
└── principal/    ← el main: crea y conecta las piezas
```

- La **vista** y el **modelo** nunca se hablan: todo pasa por el **controlador**.
- Los eventos de la vista solo juntan lo que eligió el usuario y llaman al controlador.
- El **controlador** solo conoce la **interfaz** `TallerDAO`. Para guardar en otro lado (por ejemplo MySQL) se crea otra clase que implemente `TallerDAO` y se cambia **una línea** en el main:
  ```java
  TallerDAO dao = new TallerDAOArchivo();   // ← solo esta línea decide dónde se guarda
  ```

### Clases del modelo y sus relaciones

```
                 «interface»                «interface»
                Presupuestable              Garantizable
               /              \                  |
         Repuesto        OrdenReparacion ────────┘
           (0..*)  ◄────── contiene ──┤
                                      ├── referencia ──► Cliente
                                      ├── contiene ────► Equipo  «abstract»
                                      │                    ├── Notebook
                                      │                    ├── PCEscritorio
                                      │                    └── Tablet
                                      └── tiene ────────► EstadoOrden «enum»

   Taller  ──  contiene ──► ArrayList<Cliente> y ArrayList<OrdenReparacion>
   FabricaEquipos ── crea la subclase de Equipo correcta según el tipo
```

| Clase | Responsabilidad |
|---|---|
| `Equipo` (abstracta) | Marca, modelo y falla. Obliga a cada subclase a definir `getCostoDiagnostico()`, `getFactorComplejidad()` y `getTipo()`. |
| `Notebook`, `PCEscritorio`, `Tablet` | Sobrescriben esos métodos con sus propios valores (la notebook chica, la PC gamer y la tablet con pantalla rota son más complejas). |
| `Cliente` | DNI, nombre y teléfono, con validación en los setters. |
| `Repuesto` | Pieza usada; implementa `Presupuestable` (precio × cantidad). |
| `OrdenReparacion` | Une cliente + equipo + repuestos + estado. Implementa `Presupuestable` y `Garantizable`. Contiene las reglas de negocio. |
| `EstadoOrden` (enum) | Recibido → En diagnóstico → En reparación → Listo → Entregado (o Cancelado). Cada valor sabe cuál es el siguiente. |
| `Taller` | La colección: clientes y órdenes, filtros y todos los reportes. |
| `FabricaEquipos` | Crea la subclase correcta a partir del texto (la usan el controlador y el DAO). |

### Dónde está cada requisito de la consigna

| Requisito | Dónde se ve |
|---|---|
| Paquetes separados | `modelo`, `vista`, `controlador`, `dao`, `principal`. |
| Entidades relacionadas | `OrdenReparacion` referencia a `Cliente` y contiene un `Equipo` y una lista de `Repuesto`. |
| Clase abstracta + subclases que sobrescriben | `Equipo` → `Notebook`, `PCEscritorio`, `Tablet` (`@Override` de 5 métodos). |
| Interfaz implementada | `Presupuestable` (por `Repuesto` y `OrdenReparacion`, con método `default`) y `Garantizable` (por `OrdenReparacion`). |
| Polimorfismo visible | `OrdenReparacion.calcularPresupuesto()` recorre `for (Presupuestable p : repuestos)`; `Taller.totalPendienteDeCobro()` recorre un `ArrayList<Presupuestable>`; `Taller.complejidadPromedioPorTipo()` recorre un `ArrayList<Equipo>` y cada equipo responde distinto. |
| Encapsulamiento y validaciones | Atributos `private`, setters que validan y lanzan `IllegalArgumentException`; el controlador captura `NumberFormatException`, `IllegalArgumentException` e `IllegalStateException`. |
| Regla de negocio propia | Cálculo del presupuesto, circuito de estados, no marcar "Listo" sin horas, repuestos solo en diagnóstico/reparación, cancelación cobra solo diagnóstico, garantía de 30/90 días, orden atrasada a los 7 días, no borrar clientes con órdenes. |
| Reporte calculado | Pantalla Reportes: total cobrado, pendiente, ticket promedio, órdenes por estado, presupuestado por tipo de equipo, complejidad promedio, órdenes atrasadas. |
| Swing integrado | `JTable` (órdenes), `JList` (clientes y atrasadas), botones, `JMenuBar` con atajos, `JOptionPane` de confirmación/mensaje/ingreso, `CardLayout` para navegar, `JScrollPane`, `JComboBox`, `JCheckBox`, `JTextArea`, gráfico con `Graphics2D`. |
| Persistencia `.txt` con DAO exclusivo | Interfaz `TallerDAO` + implementación `TallerDAOArchivo`. |
| Vista y controlador no dependen de cómo se guarda | El controlador solo usa la interfaz; ningún archivo fuera de `dao` toca `java.io`. |

### Reglas de negocio (en `OrdenReparacion`)
- **Presupuesto** = costo de diagnóstico del equipo + horas × $12.000 × complejidad del equipo + repuestos. **Urgente: +25 %**. Si se **cancela**, solo se cobra el diagnóstico.
- Diagnóstico: Notebook $8.000 · PC $6.000 · Tablet $7.000. Complejidad: Notebook 1,3 (1,5 si tiene menos de 14") · PC 1,0 (1,4 si es gamer) · Tablet 1,5 (1,8 con pantalla rota).
- Los estados avanzan en orden; para pasar a **Listo** tiene que tener horas cargadas.
- **Garantía** al entregar: 90 días si se cambiaron repuestos, 30 si fue solo mano de obra.
- Una orden está **atrasada** si lleva más de 7 días sin estar lista.

### Formato de los archivos
```
clientes.txt   DNI;Nombre;Teléfono
ordenes.txt    Nro;DNI;Tipo;Marca;Modelo;Falla;Extra;Estado;Ingreso;Entrega;Horas;Urgente
repuestos.txt  NroOrden;Nombre;PrecioUnitario;Cantidad
```
Por eso el controlador no deja ingresar el símbolo `;` en ningún dato. Si una línea está mal escrita se ignora (y se avisa por consola) sin romper la aplicación.

### Decisiones de diseño (UX/UI)
- Organización clásica de escritorio: menú arriba, **sidebar** a la izquierda con el ítem activo resaltado, contenido al centro y **barra de estado** abajo.
- Paleta **60-30-10**: fondo gris neutro, azul para navegación y títulos, naranja solo para la acción principal de cada pantalla.
- Colores de estado fijos y siempre acompañados del texto (no depende solo del color).
- Filtro **arriba** de la tabla; acciones destructivas (Cancelar, Eliminar) **separadas** y en rojo, con confirmación que nombra la orden.
- **Estado vacío** con mensaje que explica qué hacer; campos obligatorios con `*`; etiquetas siempre visibles; ayuda contextual según el tipo de equipo.
- Heurística 7 (atajos): Ctrl+N nueva orden, Ctrl+1/2/3 para navegar, F1 ayuda, doble clic para ver el detalle.



## 4. Fuentes consultadas
- Material de la cursada (Prof. Giuliana Dealbera Etchechoury): apuntes y cheatsheets de POO, Swing (componentes, CardLayout, JTable, JList), MVC, DAO con archivo de texto y Gráficos 2D; proyecto de ejemplo "Reserva" (MVC + DAO).


## 5. prompts y utilizacion de ia:
- las capturas de los prompts de uso de la ia estan en docs/prompts


## 6. Video explicativo
**Link:**   https://drive.google.com/file/d/1waFgRRgGonmqqeJ682KGgo0aqHk2MIwG/view?usp=sharing
