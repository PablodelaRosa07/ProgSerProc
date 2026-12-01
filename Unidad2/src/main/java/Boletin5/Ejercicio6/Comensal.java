package Boletin5.Ejercicio6;

public class Comensal extends Thread {

    private Restaurante restaurante;
    private int idComensal;

    public Comensal(Restaurante restaurante, int idComensal, String nombre) {
        super(nombre);
        this.restaurante = restaurante;
        this.idComensal = idComensal;
    }

    @Override
    public void run() {
        boolean haComido = false;
        try {
            long esperaInicial = idComensal * 500;
            Thread.sleep(esperaInicial);
            restaurante.avisarLlegadaCliente(idComensal);
            restaurante.esperarYComerMenu(idComensal);
            haComido = true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("(" + getName() + "): Interrumpido mientras esperaba menú.");
        }
        if (!haComido) {
            System.out.println("(" + getName() + "): No llegó a comer.");
        }
    }
}
