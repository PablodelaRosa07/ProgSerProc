package Boletin5.Ejercicio1;

public class SemaforoBinario {

    private boolean disponible;

    public SemaforoBinario(boolean valorInicial) {
        this.disponible = valorInicial;
    }

    public synchronized void acquire() throws InterruptedException {
        while (!disponible) {
            wait();
        }
        disponible = false;
    }

    public synchronized void release() {
        disponible = true;
        notify();
    }
}