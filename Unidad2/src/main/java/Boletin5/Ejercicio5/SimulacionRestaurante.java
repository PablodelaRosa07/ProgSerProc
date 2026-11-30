package Boletin5.Ejercicio5;

public class SimulacionRestaurante {

    public static void main(String[] args) {
        BandejaRestaurante bandeja = new BandejaRestaurante();

        TareaCocinero tareaCocinero = new TareaCocinero(bandeja);
        TareaComensal tareaComensal1 = new TareaComensal(bandeja, "Comensal 1");
        TareaComensal tareaComensal2 = new TareaComensal(bandeja, "Comensal 2");
        TareaComensal tareaComensal3 = new TareaComensal(bandeja, "Comensal 3");

        Thread hiloCocinero = new Thread(tareaCocinero);
        Thread hiloComensal1 = new Thread(tareaComensal1);
        Thread hiloComensal2 = new Thread(tareaComensal2);
        Thread hiloComensal3 = new Thread(tareaComensal3);

        hiloComensal1.start();
        hiloComensal2.start();
        hiloComensal3.start();
        hiloCocinero.start();
    }
}
