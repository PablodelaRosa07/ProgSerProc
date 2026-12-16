package Ejercicio1;

import java.util.List;

public class EntornoProduccion {

	private String direccion;
	private int equiposCompilados;
	private int totalEquipos;
	private boolean despliegueDisponible;
	private List<Despliegue> listaDespliegues;
	
	public EntornoProduccion(String direccion) {
		super();
		this.direccion = direccion;
		this.totalEquipos = totalEquipos;
		this.despliegueDisponible = despliegueDisponible;
	}
	
	

	public void prepararYcrearDespliegue(int tiempoRandom) throws InterruptedException {
        System.out.println("Equipo: Empezando a hacer un despliegue.");
        Thread.sleep(tiempoRandom);
        this.despliegueDisponible = true;
        this.equiposCompilados = 0;
        System.out.println("Equipo: Despliegue listo. Notificando.");
        notifyAll();
    }
	
	public void esperarYdesplegar(int tiempoRandom) throws InterruptedException {
        while (!this.despliegueDisponible) {
            System.out.println(direccion+ ": Esperando a que el equipo tenga listo el despliegue.");
            wait();
        }
        System.out.println(direccion + ": Desplegando");
        Thread.sleep(tiempoRandom);
        if (this.equiposCompilados >= totalEquipos) {
            this.despliegueDisponible = false;
            System.out.println("Los equipos han terminado de desplegar.");
        } else {
            System.out.println(direccion + ": Terminó su parte (" + this.equiposCompilados + "/" + totalEquipos + ").");
        }
        System.out.println();
    }

    
}
