package SimulacionExamenUltimo;

import java.util.ArrayList;

import java.util.List;
import java.util.Random;

public class GestionaDespliegues {

    private final Random random = new Random();

    public static void main(String[] args) {
        GestionaDespliegues gestiona = new GestionaDespliegues();

        // ===== APARTADO 1 =====
        // Le pasas la direccion del entorno de produccion
        EntornoProduccion produccion = new EntornoProduccion("prod.cloudsur.es");
        // Lista de equipos ya producidos
        List<Equipo> equiposProd = new ArrayList<>();
        // Cuenta el inicio del despliegue
        long inicioProdNs = System.currentTimeMillis();

        // Como son 10 equipos, for de 10 para hacer el codigo
        for (int i = 1; i <= 10; i++) {
            String codigo = "";
            if (i < 10) {
                codigo = "E0" + i;
            } else {
                codigo = "E" + i;
            }
            // Creamos el objeto equipo
            Equipo eq = new Equipo(codigo, gestiona, produccion);
            // Lo metemos a una lista de equipos producidos
            equiposProd.add(eq);
            // Iniciamos el hilo
            eq.start();
        }

        // Una vez que está la lista completa, hacemos esperar hasta que acaben todos
        esperarTodos(equiposProd);
        // Una vez que terminan obtiene cuanto tiempo lleva
        long finProdNs = System.currentTimeMillis();
        // Y obtiene la diferencia desde el inicio hasta el final
        long tiempoTotalProdMs = (finProdNs - inicioProdNs);

        
        System.out.println("--- Resumen apartado 1 ---");
        for (Despliegue d : produccion.getHistorial()) {
        	// Llama a la funcion para que resuma cada despliegue
            System.out.println(d.formatearResumen());
        }
        System.out.println("Tiempo total de la prueba: " + tiempoTotalProdMs + " ms");
        }

        // ===== APARTADO 2 - PRIMERA SITUACIÓN (4 plazas) =====
        

        // ===== APARTADO 2 - SEGUNDA SITUACIÓN (10 plazas) =====
        
        // LOS 2 SE HACEN IGUAL PERO CON MAS PLAZAS

    // Pasa la lista de equipos para hacer un join y que se esperen a que terminen todos
    private static void esperarTodos(List<Equipo> equipos) {
        if (equipos != null) {
            for (Equipo eq : equipos) {
                try {
                    eq.join();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    // Devuelve una duración aleatoria en milisegundos entre minMs y maxMs (ambos incluidos)
    public int generaDuracion(int minMs, int maxMs) {
        return minMs + random.nextInt(maxMs - minMs + 1);
    }
}