package Boletin5.Ejercicio1;

import java.util.concurrent.Semaphore;

public class PrincipalSemaphoreEstandar {

    private static class TareaCajeroEstandar implements Runnable {

        private Cuenta cuenta;
        private Semaphore semaforo;
        private String nombreCajero;

        public TareaCajeroEstandar(Cuenta cuenta, Semaphore semaforo, String nombreCajero) {
            this.cuenta = cuenta;
            this.semaforo = semaforo;
            this.nombreCajero = nombreCajero;
        }

        @Override
        public void run() {
            boolean permisoObtenido = false;
            try {
                semaforo.acquire();
                permisoObtenido = true;
                cuenta.consultaDatos(nombreCajero);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                if (permisoObtenido) {
                    semaforo.release();
                }
            }
        }
    }

    public static void main(String[] args) {
        Cuenta cuenta = new Cuenta(1500.0);
        Semaphore semaforo = new Semaphore(1);

        TareaCajeroEstandar tarea1 = new TareaCajeroEstandar(cuenta, semaforo, "Cajero 1");
        TareaCajeroEstandar tarea2 = new TareaCajeroEstandar(cuenta, semaforo, "Cajero 2");

        Thread cajero1 = new Thread(tarea1);
        Thread cajero2 = new Thread(tarea2);

        cajero1.start();
        cajero2.start();
    }
}
