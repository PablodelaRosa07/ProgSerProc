package SimulacionGym;

public class Liberador extends Thread {

    private Curso curso;
    private int segundosEspera;

    public Liberador(Curso curso, int segundosEspera) {
        this.curso = curso;
        this.segundosEspera = segundosEspera;
    }

    @Override
    public void run() {
        try {
            long milisegundos = segundosEspera * 1000;
            Thread.sleep(milisegundos);
            curso.liberarPlazasTrasActividad();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}