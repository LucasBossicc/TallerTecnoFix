package modelo;

/*
 * Equipo.java — MODELO (clase abstracta)
 * Representa el equipo que el cliente deja en el taller.
 * No existe "un equipo genérico": existe una Notebook, una PC de escritorio o una Tablet.
 * Por eso la clase es abstracta y obliga a cada subclase a definir cuánto cuesta
 * diagnosticarla y qué tan compleja es repararla.
 */
public abstract class Equipo {

    private String marca;
    private String modelo;
    private String falla;   // lo que el cliente dice que le pasa

    public Equipo(String marca, String modelo, String falla) {
        setMarca(marca);     // se usan los setters para que la validación
        setModelo(modelo);   // también se aplique al crear el objeto
        setFalla(falla);
    }

    // ── Métodos abstractos: cada tipo de equipo los resuelve a su manera ──
    public abstract String getTipo();                  // "Notebook", "PC de escritorio"...
    public abstract double getCostoDiagnostico();      // precio fijo por revisar el equipo
    public abstract double getFactorComplejidad();     // multiplica la mano de obra
    public abstract String getDetalleExtra();          // dato propio de cada subclase, para mostrar
    public abstract String getDatoExtraParaGuardar();  // el mismo dato, como texto simple

    // Método concreto: lo heredan todas las subclases tal cual.
    public String descripcion() {
        return getTipo() + " " + marca + " " + modelo + " (" + getDetalleExtra() + ")";
    }

    // ── Getters y setters con validación ──
    public String getMarca() { return marca; }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public String getFalla() { return falla; }

    public void setFalla(String falla) {
        if (falla == null || falla.trim().length() < 5) {
            throw new IllegalArgumentException("Describí la falla con al menos 5 caracteres.");
        }
        this.falla = falla.trim();
    }
}
