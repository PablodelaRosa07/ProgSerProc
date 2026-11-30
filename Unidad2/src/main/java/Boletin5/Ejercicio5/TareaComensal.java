package Boletin5.Ejercicio5;

public class TareaComensal implements Runnable {

    private BandejaRestaurante bandeja;
    private String nombreComensal;

    public TareaComensal(BandejaRestaurante bandeja, String nombreComensal) {
        this.bandeja = bandeja;
        this.nombreComensal = nombreComensal;
    }

    @Override
    public void run() {
        try {
            bandeja.esperarYComer(nombreComensal);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(nombreComensal + ": Interrumpido mientras esperaba o comía.");
        }
    }
}