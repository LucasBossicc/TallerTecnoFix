package modelo;

/*
 * Tablet.java — MODELO (subclase de Equipo)
 * Las tablets van pegadas y requieren calor para abrirse: son las más complejas.
 * Si la pantalla está rota, el trabajo es todavía más delicado.
 */
public class Tablet extends Equipo {

    private boolean pantallaRota;

    public Tablet(String marca, String modelo, String falla, boolean pantallaRota) {
        super(marca, modelo, falla);
        this.pantallaRota = pantallaRota;
    }

    @Override
    public String getTipo() {
        return "Tablet";
    }

    @Override
    public double getCostoDiagnostico() {
        return 7000;
    }

    @Override
    public double getFactorComplejidad() {
        return pantallaRota ? 1.8 : 1.5;
    }

    @Override
    public String getDetalleExtra() {
        return pantallaRota ? "Pantalla rota" : "Pantalla sana";
    }

    @Override
    public String getDatoExtraParaGuardar() {
        return pantallaRota ? "SI" : "NO";
    }

    public boolean isPantallaRota() { return pantallaRota; }
}
