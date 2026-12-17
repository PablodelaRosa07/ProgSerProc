package SimulacionSemaforos;

public class Liberador extends Thread {

    private Curso curso;
    private int segundosEspera;

    public Liberador(Curso curso, int segundosEspera) {
        this.curso = curso;
        this.segundosEspera = segundosEspera;
    }

    // El tiempo que pasa para intentar liberar
    @Override
    public void run() {
        try {
        	// Multiplica los segundos de espera para pasarlos a MS
            long milisegundos = segundosEspera * 1000;
            // Hace dormir al thread esa cantidad de milisegundos
            Thread.sleep(milisegundos);
            // Una vez que ha pasado ese tiempo, el curso queda libre (llama a la funcion)
            curso.liberarPlazasTrasActividad();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}