package modelo;

/*
 * PCEscritorio.java — MODELO (subclase de Equipo)
 * La PC de escritorio es la más simple de reparar, salvo las gamer
 * (refrigeración líquida, placas de video grandes, cableado prolijo).
 */
public class PCEscritorio extends Equipo {

    private boolean gamer;

    public PCEscritorio(String marca, String modelo, String falla, boolean gamer) {
        super(marca, modelo, falla);
        this.gamer = gamer;
    }

    @Override
    public String getTipo() {
        return "PC de escritorio";
    }

    @Override
    public double getCostoDiagnostico() {
        return 6000;
    }

    @Override
    public double getFactorComplejidad() {
        return gamer ? 1.4 : 1.0;
    }

    @Override
    public String getDetalleExtra() {
        return gamer ? "Gamer" : "Estándar";
    }

    @Override
    public String getDatoExtraParaGuardar() {
        return gamer ? "SI" : "NO";
    }

    public boolean isGamer() { return gamer; }
}
