package Boletin5.Ejercicio6;

public class Cocinero extends Thread {

    private Restaurante restaurante;
    private int menusObjetivo;

    public Cocinero(Restaurante restaurante, int menusObjetivo, String nombre) {
        super(nombre);
        this.restaurante = restaurante;
        this.menusObjetivo = menusObjetivo;
    }

    @Override
    public void run() {
        int menusPreparados = 0;
        boolean enServicio = true;
        while (enServicio) {
            try {
                restaurante.esperarCliente();
                menusPreparados = menusPreparados + 1;
                restaurante.prepararMenu(menusPreparados);
                if (menusPreparados >= menusObjetivo) {
                    enServicio = false;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                enServicio = false;
            }
        }
        System.out.println("[" + getName() + "] Servicio terminado. Menús preparados: " + menusPreparados);
    }
}
