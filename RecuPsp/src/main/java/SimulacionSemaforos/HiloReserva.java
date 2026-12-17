package SimulacionSemaforos;

public class HiloReserva extends Thread {

    private String idCliente;
    private Curso curso;
    private boolean comprobarFuturo;

    public HiloReserva(String idCliente, Curso curso, boolean comprobarFuturo) {
        this.idCliente = idCliente;
        this.curso = curso;
        this.comprobarFuturo = comprobarFuturo;
    }

    // Intentas reservar
    @Override
    public void run() {  // No llamas a run, usas el objeto Thread para ejecutar la clase. 
        if (comprobarFuturo) {
            curso.intentarReservarAFuturo(idCliente);
        } else {
            curso.intentarReservar(idCliente);
        }
    }
}