import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


public class ApuntesMultihilo {
	
	// Normalmente, el sujeto activo que hace cosas en bucle tiene un runnable y es iniciado con Thread
	// Cuando es un recurso por el que compiten (bandeja, cuenta bancaria, taller...), es monitor o semaforo
	
	// USAR MONITOR CUANDO EL PROBLEMA GIRA EN TORNO A UN RECURSO COMPARTIDO (bandeja..., solo pueden pasar de un lado, al contrario no, como una calle contramano). wait(), notify().
	// USAR SEMAFORO CUANDO EL ENUNCIADO PONE X PLAZAS (por ejemplo, un parking con 10 plazas). acquire() y realise().

    // =====================================================================
    // BLOQUE 1. HILOS: QUÉ SON Y CÓMO SE CREAN
    // =====================================================================

    // ---- 1.a) Extendiendo Thread -----------------------------------------
    // Inconveniente: Java solo permite heredar de un padre. Si la clase ya
    // extiende de otra (p. ej. Circulo extends Figura) -> usar Runnable.
    static class HiloThread extends Thread {
        public HiloThread(String nombre) {
            super(nombre); // nombre del hilo
        }

        @Override
        public void run() { // la tarea que será concurrente
            for (int i = 0; i < 3; i++) {
                System.out.println(i + " " + getName());
                try {
                    sleep((long) (Math.random() * 500)); // "duerme" el hilo
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("FIN! " + getName());
        }
    }

    static void demo1ExtendsThread() throws InterruptedException {
        System.out.println("\n=== 1. extends Thread ===");
        HiloThread uno = new HiloThread("Jamaica");
        HiloThread dos = new HiloThread("Fiji");
        uno.start(); // start() crea el hilo; run() directo NO crea hilo nuevo
        dos.start();
        System.out.println("main no hace nada");
        uno.join();
        dos.join();
    }

    // ---- 1.b) Implementando Runnable -------------------------------------
    static class HiloRunnable implements Runnable {
        private final String nombreHilo;
        private final long milisDormir;

        public HiloRunnable(String nombre, long milisDormir) {
            this.nombreHilo = nombre;
            this.milisDormir = milisDormir;
        }

        @Override
        public void run() {
            Thread.currentThread().setName(nombreHilo);
            System.out.println("Ejecutando Hilo:" + Thread.currentThread().getName());
            try {
                Thread.sleep(milisDormir);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Terminado Hilo:" + Thread.currentThread().getName());
        }
    }

    static void demo2RunnableYJoin() throws InterruptedException {
        System.out.println("\n=== 2. Runnable + join() ===");
        Thread hilo1 = new Thread(new HiloRunnable("Hilo1", 300));
        Thread hilo2 = new Thread(new HiloRunnable("Hilo2", 500));
        hilo1.start();
        hilo2.start();

        // Con lambda (Java 8+)
        Thread conLambda = new Thread(() -> System.out.println("Hola desde lambda"));
        conLambda.start();

        // join(): main se bloquea hasta que terminen
        hilo1.join();
        hilo2.join();
        conLambda.join();
        System.out.println("Hilo principal terminado"); // ahora sí sale el último
    }

    // ---- 1.c) Pool de hilos (lo que se usa en el mundo real) -------------
    static void demo3Pool() {
        System.out.println("\n=== 3. Pool de hilos ===");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.submit(new HiloRunnable("Hilo1", 200));
            pool.submit(new HiloRunnable("Hilo2", 200));
            pool.shutdown(); // no acepta más tareas, pero las en curso se ejecutan
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                pool.shutdownNow(); // interrumpe las que sigan en marcha
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt(); // restaura la marca
        }
        System.out.println("Hilo principal terminado");
    }

    // =====================================================================
    // BLOQUE 2. CICLO DE VIDA Y PRIORIDADES
    // =====================================================================

    // Estados: NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED
    static void demo4Estados() throws InterruptedException {
        System.out.println("\n=== 4. Estados de un hilo ===");
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "hiloEstados");

        System.out.println("Tras crearlo:   " + t.getState()); // NEW
        t.start();
        System.out.println("Tras start():   " + t.getState()); // RUNNABLE
        Thread.sleep(100);
        System.out.println("Durante sleep:  " + t.getState()); // TIMED_WAITING
        t.join();
        System.out.println("Tras terminar:  " + t.getState()); // TERMINATED
        System.out.println("isAlive():      " + t.isAlive());
    }

    // Detener un hilo: stop() ya no se puede usar -> interrupt() + isInterrupted()
    static class HiloInterrumpible implements Runnable {
        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("SERVICIOS");
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    // sleep() lanza la excepción y BORRA la marca de interrupción.
                    // Hay que restaurarla o el bucle no terminaría nunca
                    // (es el fallo de la diapositiva de la "condición de carrera").
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("Hilo interrumpido, termino.");
        }
    }

    static void demo5Interrupt() throws InterruptedException {
        System.out.println("\n=== 5. interrupt() ===");
        Thread th = new Thread(new HiloInterrumpible());
        th.start();
        Thread.sleep(700);
        th.interrupt();
        th.join();
    }

    // Prioridades (1..10, por defecto heredada = 5) y demonios
    static void demo6PrioridadesYDemonios() throws InterruptedException {
        System.out.println("\n=== 6. Prioridades y demonios ===");
        System.out.println("MIN=" + Thread.MIN_PRIORITY + " NORM=" + Thread.NORM_PRIORITY
                + " MAX=" + Thread.MAX_PRIORITY);
        Thread baja = new Thread(() -> System.out.println("Soy de prioridad baja"), "baja");
        Thread alta = new Thread(() -> System.out.println("Soy de prioridad alta"), "alta");
        baja.setPriority(Thread.MIN_PRIORITY);
        alta.setPriority(Thread.MAX_PRIORITY);
        baja.start();
        alta.start();
        baja.join();
        alta.join();
        System.out.println("La prioridad es solo una SUGERENCIA: no se garantiza el orden.");

        // Hilo demonio: la JVM termina sin esperarlo (ej. recolector de basura).
        // setDaemon(true) debe llamarse ANTES de start().
        Thread demonio = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "demonio");
        demonio.setDaemon(true);
        demonio.start();
        System.out.println("demonio.isDaemon() = " + demonio.isDaemon());
    }

    // =====================================================================
    // BLOQUE 3. CONCURRENCIA Y SINCRONIZACIÓN
    // =====================================================================

    // ---- 3.a) Condición de carrera ---------------------------------------
    // valor++ son 3 pasos (leer, sumar, escribir): se pueden perder incrementos.
    static class ContadorInseguro {
        private int valor = 0;

        public void incrementar() {
            valor++; // SECCIÓN CRÍTICA sin proteger
        }

        public int getValor() {
            return valor;
        }
    }

    // ---- 3.b) Solución 1: exclusión mutua con synchronized (monitor) ------
    static class ContadorSynchronized {
        private int valor = 0;

        public synchronized void incrementar() {
            valor++;
        }

        public synchronized int getValor() {
            return valor;
        }
    }

    // Variante: bloque sincronizado (solo la sección crítica más pequeña posible)
    static class ContadorBloque {
        private int valor = 0;

        public void incrementar() {
            // ... aquí podría haber código que no necesita sincronización ...
            synchronized (this) {
                valor++;
            }
        }

        public int getValor() {
            synchronized (this) {
                return valor;
            }
        }
    }

    // ---- 3.c) Solución 2: clases atómicas (una sola variable) -------------
    static class ContadorAtomico {
        private final AtomicInteger valor = new AtomicInteger(0);

        public void incrementar() {
            valor.incrementAndGet(); // operación atómica
        }

        public int getValor() {
            return valor.get();
        }
    }

    // ---- 3.d) Solución 3: semáforo con 1 permiso (exclusión mutua) --------
    static class ContadorSemaforo {
        private final Semaphore sem = new Semaphore(1);
        private int valor = 0;

        public void incrementar() throws InterruptedException {
            sem.acquire(); // fuera del try: si no se adquiere, no hay que liberar
            try {
                valor++;
            } finally {
                sem.release();
            }
        }

        public int getValor() {
            return valor;
        }
    }

    /** Lanza 2 hilos que incrementan 100_000 veces cada uno y devuelve el tiempo. */
    interface Incrementador {
        void incrementar() throws InterruptedException;
    }

    static void lanzarDosHilos(Incrementador inc) throws InterruptedException {
        Runnable tarea = () -> {
            try {
                for (int i = 0; i < 100_000; i++) {
                    inc.incrementar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread t1 = new Thread(tarea);
        Thread t2 = new Thread(tarea);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    static void demo7CondicionDeCarrera() throws InterruptedException {
        System.out.println("\n=== 7. Condición de carrera y soluciones (esperado: 200000) ===");

        ContadorInseguro c1 = new ContadorInseguro();
        lanzarDosHilos(c1::incrementar);
        System.out.println("Inseguro (casi seguro < 200000): " + c1.getValor());

        ContadorSynchronized c2 = new ContadorSynchronized();
        lanzarDosHilos(c2::incrementar);
        System.out.println("synchronized (método):           " + c2.getValor());

        ContadorBloque c3 = new ContadorBloque();
        lanzarDosHilos(c3::incrementar);
        System.out.println("synchronized (bloque):           " + c3.getValor());

        ContadorAtomico c4 = new ContadorAtomico();
        lanzarDosHilos(c4::incrementar);
        System.out.println("AtomicInteger:                   " + c4.getValor());

        ContadorSemaforo c5 = new ContadorSemaforo();
        lanzarDosHilos(c5::incrementar);
        System.out.println("Semaphore(1):                    " + c5.getValor());
    }

    // ---- 3.e) Monitores: métodos sincronizados (lock por objeto) ----------
    static class CuentaBancaria {
        private double saldo;

        public CuentaBancaria(double saldoInicial) {
            this.saldo = saldoInicial;
        }

        public synchronized double getSaldo() {
            return saldo;
        }

        public synchronized void ingresa(double cantidad) {
            saldo = saldo + cantidad;
        }

        // static synchronized -> lock de CLASE (independiente del lock de los objetos)
        public static synchronized void metodoDeClase() {
            System.out.println("Lock de clase adquirido");
        }
    }

    static void demo8Cuenta() throws InterruptedException {
        System.out.println("\n=== 8. Monitor: CuentaBancaria ===");
        CuentaBancaria cuenta = new CuentaBancaria(0);
        Runnable ingreso = () -> {
            for (int i = 0; i < 1000; i++) {
                cuenta.ingresa(1);
            }
        };
        Thread a = new Thread(ingreso);
        Thread b = new Thread(ingreso);
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("Saldo final (esperado 2000.0): " + cuenta.getSaldo());
        CuentaBancaria.metodoDeClase();
    }

    // ---- 3.f) Sincronización condicional: wait() / notifyAll() -------------
    // Productor-Consumidor con un Buffer que actúa de monitor.
    // wait()/notify()/notifyAll() son métodos de Object y solo se pueden llamar
    // con el lock del objeto (si no: IllegalMonitorStateException).
    static class Buffer {
        private final int capacidad = 5;
        private final Queue<Integer> cola = new LinkedList<>();

        public synchronized void put(int dato) throws InterruptedException {
            while (cola.size() == capacidad) { // while, NO if: se revalida la condición
                wait(); // buffer lleno: libera el lock y espera
            }
            cola.add(dato);
            notifyAll(); // hay datos
        }

        public synchronized int get() throws InterruptedException {
            while (cola.isEmpty()) {
                wait(); // buffer vacío
            }
            int dato = cola.remove();
            notifyAll(); // hay espacio
            return dato;
        }
    }

    static class Productor extends Thread {
        private final Buffer buffer;

        Productor(Buffer buffer) {
            super("Productor");
            this.buffer = buffer;
        }

        @Override
        public void run() {
            try {
                for (int i = 1; i <= 8; i++) {
                    buffer.put(i);
                    System.out.println("Productor pone " + i);
                    Thread.sleep(50);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Consumidor extends Thread {
        private final Buffer buffer;

        Consumidor(Buffer buffer) {
            super("Consumidor");
            this.buffer = buffer;
        }

        @Override
        public void run() {
            try {
                for (int i = 1; i <= 8; i++) {
                    int dato = buffer.get();
                    System.out.println("    Consumidor toma " + dato);
                    Thread.sleep(150); // más lento: el buffer se llena
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static void demo9ProductorConsumidor() throws InterruptedException {
        System.out.println("\n=== 9. Productor-Consumidor (wait/notifyAll) ===");
        Buffer buffer = new Buffer();
        Productor p = new Productor(buffer);
        Consumidor c = new Consumidor(buffer);
        p.start();
        c.start();
        p.join();
        c.join();
    }

    // ---- 3.g) Variables volatile (problema de visibilidad) ----------------
    // Sin volatile, el hilo podría no ver nunca activo = false (caché por núcleo).
    // volatile garantiza VISIBILIDAD, pero NO atomicidad de contador++.
    static class TareaVolatile implements Runnable {
        private volatile boolean activo = true;

        public void parar() {
            activo = false;
        }

        @Override
        public void run() {
            long vueltas = 0;
            while (activo) {
                vueltas++;
            }
            System.out.println("Parado tras " + vueltas + " vueltas");
        }
    }

    static void demo10Volatile() throws InterruptedException {
        System.out.println("\n=== 10. volatile ===");
        TareaVolatile tarea = new TareaVolatile();
        Thread hilo = new Thread(tarea);
        hilo.start();
        Thread.sleep(500);
        tarea.parar();
        System.out.println("main ha pedido parar");
        hilo.join();
    }

    // ---- 3.h) Semáforo binario casero (con monitor) ------------------------
    static class Impresora {
        public void imprime(String nombreHilo) {
            System.out.println(nombreHilo + " está imprimiendo.");
            try {
                Thread.sleep(400); // simulamos la operación
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println(nombreHilo + " ha terminado de imprimir.");
        }
    }

    static class SemaforoBinario {
        private boolean estaLibre = true; // bandera

        public synchronized void adquirir() throws InterruptedException {
            while (!estaLibre) {
                wait();
            }
            estaLibre = false;
        }

        public synchronized void liberar() {
            estaLibre = true;
            notifyAll();
        }
    }

    static class HiloSemaforoBinario implements Runnable {
        private final SemaforoBinario semaforo;
        private final Impresora impresora;
        private final String nombre;

        HiloSemaforoBinario(SemaforoBinario semaforo, Impresora impresora, String nombre) {
            this.semaforo = semaforo;
            this.impresora = impresora;
            this.nombre = nombre;
        }

        @Override
        public void run() {
            try {
                semaforo.adquirir(); // fuera del try-finally
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return; // no lo tenemos: no hay que liberarlo
            }
            try {
                System.out.println(nombre + " ha adquirido el semáforo.");
                impresora.imprime(nombre);
            } finally {
                System.out.println(nombre + " libera el semáforo.");
                semaforo.liberar();
            }
        }
    }

    static void demo11SemaforoBinario() throws InterruptedException {
        System.out.println("\n=== 11. Semáforo binario (impresora) ===");
        SemaforoBinario semaforo = new SemaforoBinario();
        Impresora impresora = new Impresora();
        Thread u1 = new Thread(new HiloSemaforoBinario(semaforo, impresora, "Usuario 1"));
        Thread u2 = new Thread(new HiloSemaforoBinario(semaforo, impresora, "Usuario 2"));
        Thread u3 = new Thread(new HiloSemaforoBinario(semaforo, impresora, "Usuario 3"));
        u1.start();
        u2.start();
        u3.start();
        u1.join();
        u2.join();
        u3.join();
    }

    // ---- 3.i) Semáforo contador: java.util.concurrent.Semaphore -----------
    // Semaphore(permisos) / Semaphore(permisos, fair). Con fair = true los
    // permisos se conceden por orden de llegada. La prioridad NO garantiza orden.
    static class ConexionBBDD {
        private final Semaphore semaforo;

        public ConexionBBDD(int numeroConexiones) {
            semaforo = new Semaphore(numeroConexiones);
        }

        public void conexion() {
            try {
                semaforo.acquire();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                System.out.println(Thread.currentThread().getName() + " tiene conexión");
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                System.out.println(Thread.currentThread().getName() + " libera conexión");
                semaforo.release();
            }
        }
    }

    static class HiloConAccesoBD extends Thread {
        private final ConexionBBDD conexionBD;

        public HiloConAccesoBD(ConexionBBDD conexionBD, String nombre) {
            super(nombre);
            this.conexionBD = conexionBD;
        }

        @Override
        public void run() {
            conexionBD.conexion();
        }
    }

    static void demo12SemaforoContador() throws InterruptedException {
        System.out.println("\n=== 12. Semáforo contador (3 conexiones, 6 hilos) ===");
        ConexionBBDD baseDatos = new ConexionBBDD(3);
        int numHilos = 6;
        List<Thread> hilos = new ArrayList<>();
        for (int i = 0; i < numHilos; i++) {
            hilos.add(new HiloConAccesoBD(baseDatos, "hilo" + (i + 1)));
        }
        for (Thread hilo : hilos) {
            hilo.start();
        }
        for (Thread hilo : hilos) {
            hilo.join();
        }
    }

    // =====================================================================
    // INTERBLOQUEO (DEADLOCK): se muestra el problema y su solución
    // Condiciones: exclusión mutua, retención y espera, no expropiación y
    // espera circular. Basta con romper una: pedir los locks SIEMPRE en el
    // mismo orden.
    // =====================================================================
    static void demo13InterbloqueoEvitado() throws InterruptedException {
        System.out.println("\n=== 13. Interbloqueo evitado (mismo orden de locks) ===");
        final Object recursoA = new Object();
        final Object recursoB = new Object();

        // Si P1 pidiera A->B y P2 pidiera B->A podrían quedarse esperando
        // eternamente. Aquí AMBOS piden primero A y luego B: no hay espera circular.
        Runnable tarea = () -> {
            synchronized (recursoA) {
                synchronized (recursoB) {
                    System.out.println(Thread.currentThread().getName() + " usa A y B");
                }
            }
        };
        Thread p1 = new Thread(tarea, "P1");
        Thread p2 = new Thread(tarea, "P2");
        p1.start();
        p2.start();
        p1.join();
        p2.join();
    }

    // =====================================================================
    // MAIN
    // =====================================================================
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Hilo principal: " + Thread.currentThread().getName());

        // Bloque 1
        demo1ExtendsThread();
        demo2RunnableYJoin();
        demo3Pool();

        // Bloque 2
        demo4Estados();
        demo5Interrupt();
        demo6PrioridadesYDemonios();

        // Bloque 3
        demo7CondicionDeCarrera();
        demo8Cuenta();
        demo9ProductorConsumidor();
        demo10Volatile();
        demo11SemaforoBinario();
        demo12SemaforoContador();
        demo13InterbloqueoEvitado();

        System.out.println("\nHilo principal terminado");
    }
    
    
    
    /*  
        1.  run() llamado directamente no crea un hilo; hay que usar start().
		2.  El orden de ejecución entre hilos es impredecible: no hay una única salida correcta.
		3.  volatile garantiza visibilidad, no atomicidad (contador++ sigue siendo una condición de carrera).
		4.  wait(), notify() y notifyAll() son de Object, no de Thread, y exigen tener el lock (si no: IllegalMonitorStateException).
		5.  wait() se pone siempre dentro de un while, no de un if.
		6.  sleep() no libera el lock; wait() sí lo libera.
		7.  La prioridad es solo una sugerencia; no garantiza el orden. fair = true en Semaphore sí concede por orden de llegada.
		8.  stop() ya no se puede usar (Java 20+ lanza UnsupportedOperationException): se usa interrupt().
		9.  synchronized en método estático bloquea el lock de clase, no el del objeto.
		10.  Los estados de Java son: NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED. Esperar E/S sigue siendo RUNNABLE.
		11.  Interbloqueo = 4 condiciones a la vez (exclusión mutua, retención y espera, no expropiación, espera circular). Basta romper una.
		12.  Inanición ≠ interbloqueo: en la inanición el sistema sigue funcionando, pero un hilo nunca consigue el recurso.
     */
}