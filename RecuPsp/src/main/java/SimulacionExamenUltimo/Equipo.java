package SimulacionExamenUltimo;

public class Equipo extends Thread {

    private final String equipoId;
    private final GestionaDespliegues gestor;
    private final EntornoProduccion entornoProduccion;
    private final EntornoPruebas entornoPruebas;
    private long tiempoPruebasMs;

    // Constructor para Apartado 1: compila y despliega en producción
    public Equipo(String equipoId, GestionaDespliegues gestor, EntornoProduccion entornoProduccion) {
        super(equipoId);
        this.equipoId = equipoId;
        this.gestor = gestor;
        this.entornoProduccion = entornoProduccion;
        this.entornoPruebas = null;
        this.tiempoPruebasMs = 0L;
    }

    // Constructor para Apartado 2: compila y pasa tests en entorno de pruebas
    public Equipo(String equipoId, GestionaDespliegues gestor, EntornoPruebas entornoPruebas) {
        super(equipoId);
        this.equipoId = equipoId;
        this.gestor = gestor;
        this.entornoProduccion = null;
        this.entornoPruebas = entornoPruebas;
        this.tiempoPruebasMs = 0L;
    }

    @Override
    public void run() {
        int duracionCompilacion = this.gestor.generaDuracion(200, 500);
        dormirMs(duracionCompilacion);

        if (this.entornoProduccion != null) {
            int duracionDespliegue = this.gestor.generaDuracion(500, 1000);
            Despliegue despliegue = new Despliegue(this.equipoId, duracionDespliegue);
            this.entornoProduccion.desplegar(despliegue);
        } else if (this.entornoPruebas != null) {
            int duracionTests = this.gestor.generaDuracion(2000, 4000);
            this.tiempoPruebasMs = this.entornoPruebas.ejecutarPruebas(this.equipoId, duracionTests);
        }
    }

    private void dormirMs(int ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public String getEquipoId() {
        return this.equipoId;
    }

    public long getTiempoPruebasMs() {
        return this.tiempoPruebasMs;
    }
}