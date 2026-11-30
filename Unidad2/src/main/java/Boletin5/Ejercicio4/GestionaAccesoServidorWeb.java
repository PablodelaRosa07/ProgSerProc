package Boletin5.Ejercicio4;

import java.util.concurrent.Semaphore;

public class GestionaAccesoServidorWeb {

    private static int MAX_PETICIONES_PARALELAS = 12;
    private static int TOTAL_PETICIONES = 20;

    public static void main(String[] args) {
        Semaphore semaforo = new Semaphore(MAX_PETICIONES_PARALELAS);

        for (int i = 1; i <= TOTAL_PETICIONES; i++) {
            PeticionWeb tarea = new PeticionWeb(semaforo, i);
            Thread hiloPeticion = new Thread(tarea);
            hiloPeticion.start();
        }
    }
}
