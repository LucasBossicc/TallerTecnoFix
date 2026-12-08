package modelo;

/*
 * Notebook.java — MODELO (subclase de Equipo)
 * Una notebook es más difícil de abrir que una PC; las chicas (menos de 14") aún más.
 */
public class Notebook extends Equipo {

    private double pulgadas;

    public Notebook(String marca, String modelo, String falla, double pulgadas) {
        super(marca, modelo, falla);   // primera línea: inicializa la parte de Equipo
        setPulgadas(pulgadas);
    }

    @Override
    public String getTipo() {
        return "Notebook";
    }

    @Override
    public double getCostoDiagnostico() {
        return 8000;
    }

    @Override
    public double getFactorComplejidad() {
        // Regla del taller: las notebooks chicas tienen todo más apretado.
        return pulgadas < 14 ? 1.5 : 1.3;
    }

    @Override
    public String getDetalleExtra() {
        return pulgadas + "\"";
    }

    @Override
    public String getDatoExtraParaGuardar() {
        return String.valueOf(pulgadas);
    }

    public double getPulgadas() { return pulgadas; }

    public void setPulgadas(double pulgadas) {
        if (pulgadas < 10 || pulgadas > 19) {
            throw new IllegalArgumentException("Las pulgadas de una notebook van de 10 a 19.");
        }
        this.pulgadas = pulgadas;
    }
}
