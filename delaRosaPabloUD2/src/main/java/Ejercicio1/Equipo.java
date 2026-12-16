package Ejercicio1;

import java.time.LocalDateTime;

public class Equipo implements Runnable{
	
	private EntornoProduccion entornoProduccion;
	private Despliegue despliegue;
	private GestionaDespliegues gestiona = new GestionaDespliegues();

	public Equipo(EntornoProduccion entornoProduccion) {
		super();
		this.entornoProduccion = entornoProduccion;
		this.despliegue = despliegue;
	}
	

	@Override
    public void run() {
        try {
        	System.out.println("PREPARANDO DESPLIEGUE");
            entornoProduccion.prepararYcrearDespliegue(gestiona.generaDuracion(200, 500));
            despliegue.setFechaHoraFin(LocalDateTime.now());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Equipo: Interrumpido durante el despliegue.");
        }
    }
}
