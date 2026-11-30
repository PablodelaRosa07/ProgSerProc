package Boletin5.Ejercicio1;

public class PrincipalSemaforoBinario {

    private static class TareaCajeroBinario implements Runnable {

        private Cuenta cuenta;
        private  SemaforoBinario semaforo;
        private String nombreCajero;

        public TareaCajeroBinario(Cuenta cuenta, SemaforoBinario semaforo, String nombreCajero) {
            this.cuenta = cuenta;
            this.semaforo = semaforo;
            this.nombreCajero = nombreCajero;
        }

        @Override
        public void run() {
            boolean adquirido = false;
            try {
                semaforo.acquire();
                adquirido = true;
                cuenta.consultaDatos(nombreCajero);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                if (adquirido) {
                    semaforo.release();
                }
            }
        }
    }

    public static void main(String[] args) {
        Cuenta cuenta = new Cuenta(1500.0);
        SemaforoBinario semaforo = new SemaforoBinario(true);

        TareaCajeroBinario tarea1 = new TareaCajeroBinario(cuenta, semaforo, "Cajero 1");
        TareaCajeroBinario tarea2 = new TareaCajeroBinario(cuenta, semaforo, "Cajero 2");

        Thread cajero1 = new Thread(tarea1);
        Thread cajero2 = new Thread(tarea2);

        cajero1.start();
        cajero2.start();
    }
}