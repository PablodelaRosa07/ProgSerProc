package SimulacionSemaforos;

import java.time.LocalDateTime;

public class Reserva {

    private String idCliente;
    private Curso curso;
    private LocalDateTime fechaHoraReserva;

    public Reserva(String idCliente, Curso curso) {
        this.idCliente = idCliente;
        this.curso = curso;
        this.fechaHoraReserva = null;
    }

    public void confirmarFechaReserva(LocalDateTime fechaHoraReserva) {
        this.fechaHoraReserva = fechaHoraReserva;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public Curso getCurso() {
        return curso;
    }

    public LocalDateTime getFechaHoraReserva() {
        return fechaHoraReserva;
    }
}