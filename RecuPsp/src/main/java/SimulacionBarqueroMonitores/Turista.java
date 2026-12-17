package SimulacionBarqueroMonitores;

import java.util.Random;

public class Turista extends Thread {

    private String nombre;
    private BarcaMonitor barca;
    private Random random = new Random();

    public Turista(String nombre, BarcaMonitor barca) {
        this.nombre = nombre;
        this.barca = barca;
    }

    // Al ser un hilo, run
    @Override
    public void run() {
        try {
        	// Numero random entre 1 y 2000
            int esperaLlegada = random.nextInt(2001);
            // El turista llega a la embarcación en x ms.
            System.out.println(nombre + " llegara en " + esperaLlegada + " ms.");
            // Logicamente, hace dormir ese turista ese tiempo.
            Thread.sleep(esperaLlegada);

            // true si ha subido, false si no
            boolean subio = barca.subirALaBarca(nombre);
            // si es true: espera a que la barca de la vuelta y luego se va
            if (subio) {
                barca.esperarYAbandonarBarca(nombre);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
