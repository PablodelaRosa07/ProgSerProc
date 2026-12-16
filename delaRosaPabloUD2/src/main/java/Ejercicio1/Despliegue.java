package Ejercicio1;

import java.time.LocalDateTime;

public class Despliegue implements Runnable{

	private String id;
	private long duracionDespliegueMS;
	private String versionInstalada;
	private LocalDateTime fechaHoraInicio;
	private LocalDateTime fechaHoraFin;
	private EntornoProduccion entornoProduccion;
	private GestionaDespliegues gestiona = new GestionaDespliegues();
	
	public Despliegue(String id, EntornoProduccion entornoProduccion) {
		super();
		this.id = id;
		this.duracionDespliegueMS = duracionDespliegueMS;
		this.versionInstalada = versionInstalada;
		this.fechaHoraInicio = null;
		this.fechaHoraFin = null;
		this.entornoProduccion = entornoProduccion;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public long getDuracionDespliegueMS() {
		return duracionDespliegueMS;
	}

	public void setDuracionDespliegueMS(long duracionDespliegueMS) {
		this.duracionDespliegueMS = duracionDespliegueMS;
	}

	public String getVersionInstalada() {
		return versionInstalada;
	}

	public void setVersionInstalada(String versionInstalada) {
		this.versionInstalada = versionInstalada;
	}

	public LocalDateTime getFechaHoraInicio() {
		return fechaHoraInicio;
	}

	public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
		this.fechaHoraInicio = fechaHoraInicio;
	}

	public LocalDateTime getFechaHoraFin() {
		return fechaHoraFin;
	}

	public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
		this.fechaHoraFin = fechaHoraFin;
	}
	
	
	@Override
    public void run() {
        try {
        	System.out.println("DESPLEGANDO");
        	int tiempo = gestiona.generaDuracion(500, 1000);
            entornoProduccion.esperarYdesplegar(tiempo);;
            fechaHoraInicio = LocalDateTime.now();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Equipo: Interrumpido mientras esperaba o desplegaba.");
        }
        
    }

	@Override
	public String toString() {
		return "Despliegue [id=" + id + ", duracionDespliegueMS=" + duracionDespliegueMS + ", versionInstalada="
				+ versionInstalada + ", fechaHoraInicio=" + fechaHoraInicio + ", fechaHoraFin=" + fechaHoraFin + "]";
	}

	
	
	
}
