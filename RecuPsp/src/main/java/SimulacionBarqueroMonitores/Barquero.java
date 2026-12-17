package SimulacionBarqueroMonitores;

public class Barquero extends Thread {

    private BarcaMonitor barca;
    // Si o si solo puede dar 3 viajes
    private final int viajes = 3;
    // Si o si cada viaje dura 1000 ms
    private final int duracionViajeMs = 1000;

    public Barquero(BarcaMonitor barca) {
        this.barca = barca;
    }

    // Al ser un hilo, run
    @Override
    public void run() {
        try {
        	// Como el hilo es el objeto de la barca, hace un for de la cantidad de viajes que puede dar
            for (int i = 0; i < viajes; i++) {
            	// True si está lleno y zarpa, false si no
                boolean zarpo = barca.esperarLlenoYZarpar();
                // si es true, duerme 1000 ms (el tiempo que tarda en dar la vuelta)
                if (zarpo) {
                    Thread.sleep(duracionViajeMs);
                    // Inicia el desembarque
                    barca.iniciarDesembarque();
                    barca.esperarDesembarqueYPrepararSiguiente();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
