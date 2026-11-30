package Boletin5.Ejercicio5;

public class TareaCocinero implements Runnable {

    private final BandejaRestaurante bandeja;

    public TareaCocinero(BandejaRestaurante bandeja) {
        this.bandeja = bandeja;
    }

    @Override
    public void run() {
        try {
            bandeja.prepararYServirPlato();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Cocinero: Interrumpido durante la preparación.");
        }
    }
}