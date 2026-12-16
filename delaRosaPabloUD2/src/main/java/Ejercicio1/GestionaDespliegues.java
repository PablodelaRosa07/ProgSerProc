package Ejercicio1;

import java.util.Random;

public class GestionaDespliegues {
    private final Random random = new Random();
    
    public static void main(String[] args) {
        GestionaDespliegues gestiona = new GestionaDespliegues();
        EntornoProduccion produccion1 = new EntornoProduccion("prod.nubesur.es");
        // ===== APARTADO 1 - PRUEBA 1 =====
        
        Despliegue despliegue1 = new Despliegue("Equipo E01", produccion1);
        Despliegue despliegue2 = new Despliegue("Equipo E02", produccion1);
        Despliegue despliegue3 = new Despliegue("Equipo E03", produccion1);
        Despliegue despliegue4 = new Despliegue("Equipo E04", produccion1);
        Despliegue despliegue5 = new Despliegue("Equipo E05", produccion1);
        Despliegue despliegue6 = new Despliegue("Equipo E06", produccion1);
        Despliegue despliegue7 = new Despliegue("Equipo E07", produccion1);
        Despliegue despliegue8 = new Despliegue("Equipo E08", produccion1);
        Despliegue despliegue9 = new Despliegue("Equipo E09", produccion1);
        Despliegue despliegue10 = new Despliegue("Equipo E10", produccion1);
     
        Equipo equipo1 = new Equipo(produccion1);
        
        Thread hiloEquipo = new Thread(equipo1);
        Thread hiloDespliegue1 = new Thread(despliegue1);
        Thread hiloDespliegue2 = new Thread(despliegue2);
        Thread hiloDespliegue3 = new Thread(despliegue3);
        Thread hiloDespliegue4 = new Thread(despliegue4);
        Thread hiloDespliegue5 = new Thread(despliegue5);
        Thread hiloDespliegue6 = new Thread(despliegue6);
        Thread hiloDespliegue7 = new Thread(despliegue7);
        Thread hiloDespliegue8 = new Thread(despliegue8);
        Thread hiloDespliegue9 = new Thread(despliegue9);
        Thread hiloDespliegue10 = new Thread(despliegue10);
        
        hiloDespliegue1.start();
        hiloDespliegue2.start();
        hiloDespliegue3.start();
        hiloDespliegue4.start();
        hiloDespliegue5.start();
        hiloDespliegue6.start();
        hiloDespliegue7.start();
        hiloDespliegue8.start();
        hiloDespliegue9.start();
        hiloDespliegue10.start();
        hiloEquipo.start();

        
        // TODO
        // ===== APARTADO 2 - PRUEBA 2 =====
   //     EntornoProduccion produccion2 = new EntornoProduccion("prod.nubesur.es");
   //     EntornoPruebas pruebas2 = new EntornoPruebas("test.nubesur.es", 4);
        // TODO
        // ===== APARTADO 2 - PRUEBA 3 =====
   //     EntornoProduccion produccion3 = new EntornoProduccion("prod.nubesur.es");
   //     EntornoPruebas pruebas3 = new EntornoPruebas("test.nubesur.es", 10);
        // TODO
        // TODO: comentario con la comparación de las Pruebas 2 y 3
    }
    // Devuelve una duración aleatoria en milisegundos entre minMs y maxMs (ambos incluidos)
    public int generaDuracion(int minMs, int maxMs) {
        return minMs + random.nextInt(maxMs - minMs + 1);
    }
}
