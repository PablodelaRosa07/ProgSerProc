package SimulacionExamenUltimo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Despliegue {

	// Para que el formato sea siempre igual
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String equipoId;
    private final int duracionMs;
    private int numeroVersion;
    private LocalDateTime inicio;
    private LocalDateTime fin;

    public Despliegue(String equipoId, int duracionMs) {
        this.equipoId = equipoId;
        this.duracionMs = duracionMs;
    }

    // Actualiza la info del despliegue
    public void registrarEjecucion(int numeroVersion, LocalDateTime inicio, LocalDateTime fin) {
        this.numeroVersion = numeroVersion;
        this.inicio = inicio;
        this.fin = fin;
    }

    public String getEquipoId() {
        return this.equipoId;
    }

    public int getDuracionMs() {
        return this.duracionMs;
    }

    public int getNumeroVersion() {
        return this.numeroVersion;
    }

    public LocalDateTime getInicio() {
        return this.inicio;
    }

    public LocalDateTime getFin() {
        return this.fin;
    }

    // Formatea el resumen para que la fecha salga como debe
    public String formatearResumen() {
        String horaInicio = "";
        String horaFin = "";
        if (this.inicio != null) {
            horaInicio = this.inicio.format(HORA_FMT);
        }
        if (this.fin != null) {
            horaFin = this.fin.format(HORA_FMT);
        }
        // v(01) - Equipo (01) - inicio (hora) - fin (horafin) - (duracion) ms
        return "v" + this.numeroVersion + " - Equipo " + this.equipoId
                + " - inicio " + horaInicio
                + " - fin " + horaFin
                + " - " + this.duracionMs + " ms";
    }
}