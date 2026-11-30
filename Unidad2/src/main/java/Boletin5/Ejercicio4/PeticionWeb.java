package Boletin5.Ejercicio4;

import java.util.concurrent.Semaphore;

public class PeticionWeb implements Runnable {

    private Semaphore semaforoPeticiones;
    private int idPeticion;

    public PeticionWeb(Semaphore semaforoPeticiones, int idPeticion) {
        this.semaforoPeticiones = semaforoPeticiones;
        this.idPeticion = idPeticion;
    }

    public void realizaRequest() {
        System.out.println("Petición " + idPeticion + ". Atendiendo solicitud en el servidor.");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Petición " + idPeticion + ". Solicitud interrumpida.");
        }
        System.out.println("Petición " + idPeticion + ". Solicitud completada.");
    }

    @Override
    public void run() {
        boolean permisoObtenido = false;
        try {
            semaforoPeticiones.acquire();
            permisoObtenido = true;
            realizaRequest();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (permisoObtenido) {
                semaforoPeticiones.release();
            } else {
                System.out.println("Petición " + idPeticion + ". No se pudo obtener permiso.");
            }
        }
    }
}