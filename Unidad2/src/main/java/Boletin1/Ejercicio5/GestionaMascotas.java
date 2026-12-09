package Boletin1.Ejercicio5;

public class GestionaMascotas {
    public static void main(String[] args) {
        Mascota lulu = new Mascota("Lulú");
        int numCuidadores = 100;
        Thread[] cuidadores = new Thread[numCuidadores];  // Crea la tabla para meter los cuidadores

        for (int i = 0; i < numCuidadores; i++) {
            cuidadores[i] = new Thread(lulu, "Cuidador-" + (i + 1));  // Crea a los cuidadores
            cuidadores[i].start();
        }

        for (int i = 0; i < numCuidadores; i++) {
            try {
                cuidadores[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Valor final real del contador de Lulú: " + lulu.getVecesComida());
    }
}