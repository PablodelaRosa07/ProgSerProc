package Boletin5.Ejercicio6;

import java.util.concurrent.Semaphore;

public class Restaurante {

    private int capacidadPorMenu;
    private int tiempoCocinarMs;
    private Semaphore hayMenu;
    private Semaphore hayClientes;

    public Restaurante() {
        this.capacidadPorMenu = 2;
        this.tiempoCocinarMs = 4000;
        this.hayMenu = new Semaphore(0);
        this.hayClientes = new Semaphore(0);
    }

    public void esperarCliente() throws InterruptedException {
        System.out.println("(Cocinero) Esperando a que haya clientes...");
        hayClientes.acquire();   // Solicita y toma un permiso antes de que un hilo acceda a un recurso compartido.
    }

    public void prepararMenu(int numeroMenu) throws InterruptedException {
        System.out.println("(Cocinero) Cliente detectado. Preparando menú " + numeroMenu + "...");
        Thread.sleep(tiempoCocinarMs);
        System.out.println("(Cocinero) Menú:" + numeroMenu + " listo para "+ capacidadPorMenu + " comensales.");
        hayMenu.release(capacidadPorMenu);  // Devuelve un permiso al semaforo
    }

    public void avisarLlegadaCliente(int idComensal) {
        System.out.println("(Comensal-" + idComensal + ") Llega y avisa de que hay cliente.");
        hayClientes.release();
    }

    public void esperarYComerMenu(int idComensal) throws InterruptedException {
        hayMenu.acquire();
        System.out.println("(Comensal-" + idComensal + ") Adquiere menú y empieza a comer.");
    }
}