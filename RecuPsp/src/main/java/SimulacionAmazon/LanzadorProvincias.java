package SimulacionAmazon;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class LanzadorProvincias {
    
	
	// El padre va lanzando mini tareas al hijo para que este devuelva procesos en ejecucion y las guarde en una lista
	// Es como repartir encargos a varios trabajadores a la vez, apuntar en una lista quién está trabajando en cada encargo y, al pasar a recogerlos, leer lo que devuelve cada uno para sumar el total.
    public static void main(String[] args) {
        if (args.length == 0) {
        	// Si no está la ruta por parametros, la pide por consola
            System.out.println("Por favor, introduce la ruta del fichero de entrada como argumento.");
        }

        // Fichero txt
        String ficheroEntrada = args[0];
        LanzadorProvincias lanzador = new LanzadorProvincias();

        lanzador.compila();
        lanzador.ejecuta(ficheroEntrada);
    }
    
    public void compila() {
        try {
        	// javac: invoca el compilador de Java
        	// -d .: indica que los archivos .class generados se guarden respetando la estructura de paquetes.
        	// ".": significa el directorio actual de trabajo.
        	// "src/main/java/Simulacion/Provincias.java": es la ruta relativa del archivo fuente que se va a compilar.
            ProcessBuilder pb = new ProcessBuilder("javac", "-d", ".", "src/main/java/SimulacionAmazon/Provincias.java");
            // Captura todo y solo lo muestra por consola, quitar para que ejecute bien.
            // pb.inheritIO(); 
            Process proceso = pb.start();
            
            // Bloquea al padre hasta que javac termine y devuelve el código de salida.
            // Si el código de salida es 0, significa que compiló sin errores y devuelve true.
            // Si es distinto de 0, muestra un mensaje de error y devuelve false para que el padre no intente ejecutar una clase que no ha compilado bien.
            int codigoSalida = proceso.waitFor();

            if (codigoSalida == 0) {
                System.out.println("Clase compilada con éxito.");
            } else {
                System.out.println("Error durante la compilación. Revisa el código de la clase hija.");
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error al intentar compilar: " + e.getMessage());
        }
    }
    
    // Lanza un proceso hijo independiente por cada provincia
    public void ejecuta(String ficheroEntrada) {
    	// Crea una tabla de todas las provincias.
        String[] provinciasAndalucia = {"Almería", "Cádiz", "Córdoba", "Granada", "Huelva", "Jaén", "Málaga", "Sevilla"};
        // Crea una lista de procesos
        List<Process> procesos = new ArrayList<>();
        int totalPedidosGlobal = 0;

        try {
        	// Recorre la tabla de provincias
            for (String provincia : provinciasAndalucia) {
            	// Crea un nuevo proceso llamando a la clase hija.
                ProcessBuilder pb = new ProcessBuilder("java", "-cp", ".", "SimulacionAmazon.Provincias", ficheroEntrada);   
                // Inicia el proceso
                pb.redirectErrorStream(true);
                Process proceso = pb.start();

                // Abre un escritor sobre proceso.getOutputStream(), que conecta con la entrada estándar (System.in) del proceso hijo.
                try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(proceso.getOutputStream()))) {
                	// Envía el nombre de la provincia (por ejemplo, "Sevilla").
                    bw.write(provincia);
                    // Añade el salto de línea para que nextLine() o readLine() en el hijo termine de leer esa línea.
                    bw.newLine();
                    // Fuerza el vaciado inmediato del buffer hacia el flujo del hijo.
                    bw.flush();
                }

                // Añade a la lista de procesos el subproceso de la provincia
                procesos.add(proceso);
                System.out.println("Subproceso lanzado para: " + provincia);
            }

            System.out.println("Esperando a que todos los subprocesos finalicen.");

            // Una vez que se meten en la lista de procesos todos los subprocesos, se recorre la lista
            // Bucle para esperar y leer los resultados de cada hijo
            for (int i = 0; i < procesos.size(); i++) {
            	// Obtiene el subproceso
                Process proceso = procesos.get(i);
                
                // Conecta el flujo de bytes de salida del proceso hijo (getInputStream()) con un BufferedReader para poder leerlo como texto línea a línea
                try (BufferedReader br = new BufferedReader(new InputStreamReader(proceso.getInputStream()))) {
                	// Se guarda la linea leida
                	String linea = br.readLine();
                	while (linea != null) {
                		// Comprueba que la línea contenga : (como Sevilla : 9) y descarta mensajes que no correspondan al resultado esperado (por ejemplo, si hubiera un texto con "Introduce").
                        if (linea.contains(":") && !linea.contains("Introduce")) {
                        	// Muestra la línea tal cual en la consola del padre
                            System.out.println(linea); 
                            
                            // Divide por los dos puntos : en un array, donde [0] es el nombre de la provincia y [1] es el número de pedidos.
                            String[] partes = linea.split(":");
                            // Se asegura de que se haya hecho bien el split
                            if (partes.length > 1) {
                            	// Intenta parsear de String a Int
                                try {
                                    int pedidosProvincia = Integer.parseInt(partes[1].trim());
                                    // Añade la cantidad de pedidos al global
                                    totalPedidosGlobal += pedidosProvincia;
                                } catch (NumberFormatException e) {
                                    // Ignorar si no es un número
                                }
                            }
                        }
                        // Avance a la siguiente línea
                        linea = br.readLine();
                    }
                }
                // Hace que el proceso padre se pause y espere hasta que el subproceso termine su ejecución
                proceso.waitFor();
            }

            // 3. Imprimimos el resultado total global solicitado
            System.out.println("Nº total de Pedidos : " + totalPedidosGlobal);
            System.out.println("Todos los subprocesos han terminado correctamente");

        } catch (IOException | InterruptedException e) {
            System.out.println("Ocurrió un error durante la ejecución de los subprocesos: " + e.getMessage());
        }
    }
}