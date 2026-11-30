package Boletin5.Ejercicio5;

public class BandejaRestaurante {

    private static final int TOTAL_COMENSALES = 3;
    private boolean platoDisponible;
    private int comensalesQueComieron;

    public BandejaRestaurante() {
        this.platoDisponible = false;
        this.comensalesQueComieron = 0;
    }

    public synchronized void prepararYServirPlato() throws InterruptedException {
        System.out.println("Cocinero: Empezando a preparar un plato.");
        Thread.sleep(3000);
        this.platoDisponible = true;
        this.comensalesQueComieron = 0;
        System.out.println("Cocinero: Plato listo. Notificando a los comensales.");
        notifyAll();
    }

    public synchronized void esperarYComer(String nombreComensal) throws InterruptedException {
        while (!this.platoDisponible) {
            System.out.println(nombreComensal+ ": Esperando a que el cocinero tenga listo el plato.");
            wait();
        }
        System.out.println(nombreComensal + ": Compartiendo el plato y comiendo.");
        this.comensalesQueComieron = this.comensalesQueComieron + 1;
        if (this.comensalesQueComieron >= TOTAL_COMENSALES) {
            this.platoDisponible = false;
            System.out.println("Restaurante: Los 3 comensales han terminado de compartir el plato.");
        } else {
            System.out.println(nombreComensal + ": Terminó su parte (" + this.comensalesQueComieron + "/" + TOTAL_COMENSALES + ").");
        }
    }
}
