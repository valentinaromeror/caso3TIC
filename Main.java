import java.io.File;                                     // para leer el archivo de configuracion
import java.util.Scanner;                                // para parsear los parametros del archivo

public class Main {                                      // punto de entrada del simulador IoT

    public static void main(String[] args) {             // metodo principal
        try {
            String rutaConfig = (args.length > 0) ? args[0] : "config.txt"; // ruta del config (arg o default)
            Scanner scanner = new Scanner(new File(rutaConfig)); // abre el archivo de configuracion
            int ni   = scanner.nextInt();                // numero de sensores
            int base = scanner.nextInt();                // eventos base: sensor i genera base*i eventos
            int nc   = scanner.nextInt();                // numero de clasificadores
            int ns   = scanner.nextInt();                // numero de servidores y tipos de evento
            int tam1 = scanner.nextInt();                // capacidad del buzonClasificacion
            int tam2 = scanner.nextInt();                // capacidad de cada buzonConsolidacion
            scanner.close();                             // cierra el archivo

            int totalEventos = base * ni * (ni + 1) / 2; // suma base*(1+2+...+ni)

            System.out.println("=== Configuracion ===");
            System.out.println("ni=" + ni + " base=" + base + " nc=" + nc
                    + " ns=" + ns + " tam1=" + tam1 + " tam2=" + tam2);
            System.out.println("Total eventos: " + totalEventos);

            // ── buzones ───────────────────────────────────────────────────────
            Buzon buzonEntrada       = new Buzon(-1,   false); // ilimitado, semi-activa (sensores depositan, broker lee)
            Buzon buzonAlertas       = new Buzon(-1,   false); // ilimitado, semi-activa (broker deposita, admin lee)
            Buzon buzonClasificacion = new Buzon(tam1, true);  // limitado, pasiva (broker/admin depositan, clasificadores leen)

            Buzon[] buzonesConsolidacion = new Buzon[ns];       // un buzon por cada tipo de evento
            for (int i = 0; i < ns; i++) {
                buzonesConsolidacion[i] = new Buzon(tam2, true); // limitado, pasiva (clasificadores depositan, servidores leen)
            }

            Clasificador.clasificadoresActivos = nc;     // inicializa contador antes de crear los hilos

            // ── creacion de hilos ─────────────────────────────────────────────
            Thread[] sensores = new Thread[ni];          // arreglo de ni sensores
            for (int i = 0; i < ni; i++) {
                sensores[i] = new Sensor(i + 1, base * (i + 1), ns, buzonEntrada); // sensor i+1 genera base*(i+1) eventos
            }

            Broker broker = new Broker(totalEventos, buzonEntrada, buzonAlertas, buzonClasificacion); // unico broker
            Administrador administrador = new Administrador(nc, buzonAlertas, buzonClasificacion);    // unico administrador

            Thread[] clasificadores = new Thread[nc];    // arreglo de nc clasificadores
            for (int i = 0; i < nc; i++) {
                clasificadores[i] = new Clasificador(ns, buzonClasificacion, buzonesConsolidacion); // cada uno lee del mismo buzon
            }

            Thread[] servidores = new Thread[ns];        // arreglo de ns servidores
            for (int i = 0; i < ns; i++) {
                servidores[i] = new ServidorConsolidacion(i + 1, buzonesConsolidacion[i]); // cada uno tiene su propio buzon
            }

            // ── inicio de hilos ───────────────────────────────────────────────
            System.out.println("\n=== Iniciando simulacion ===");
            for (Thread s : sensores)       s.start();   // lanza los sensores
            broker.start();                              // lanza el broker
            administrador.start();                       // lanza el administrador
            for (Thread c : clasificadores) c.start();   // lanza los clasificadores
            for (Thread s : servidores)     s.start();   // lanza los servidores

            // ── join: espera que todos terminen ───────────────────────────────
            for (Thread s : sensores) {
                try { s.join(); } catch (InterruptedException e) { e.printStackTrace(); } // espera cada sensor
            }
            try { broker.join();        } catch (InterruptedException e) { e.printStackTrace(); } // espera broker
            try { administrador.join(); } catch (InterruptedException e) { e.printStackTrace(); } // espera administrador
            for (Thread c : clasificadores) {
                try { c.join(); } catch (InterruptedException e) { e.printStackTrace(); } // espera cada clasificador
            }
            for (Thread s : servidores) {
                try { s.join(); } catch (InterruptedException e) { e.printStackTrace(); } // espera cada servidor
            }

            // ── verificacion final ────────────────────────────────────────────
            System.out.println("\n=== Sistema finalizado. ===");
            boolean todosVacios = true;                  // bandera: todos los buzones deben quedar vacios
            todosVacios &= verificarVacio("buzonEntrada",       buzonEntrada);
            todosVacios &= verificarVacio("buzonAlertas",       buzonAlertas);
            todosVacios &= verificarVacio("buzonClasificacion", buzonClasificacion);
            for (int i = 0; i < ns; i++) {
                todosVacios &= verificarVacio("buzonesConsolidacion[" + i + "]", buzonesConsolidacion[i]);
            }
            if (todosVacios) {
                System.out.println("Todos los buzones quedaron vacios."); // terminacion correcta
            } else {
                System.out.println("ADVERTENCIA: algun buzon no quedo vacio."); // indica error logico
            }

        } catch (Exception e) {                          // error al leer el archivo u otro fallo
            e.printStackTrace();                         // imprime la traza del error
        }
    }

    private static boolean verificarVacio(String nombre, Buzon buzon) { // imprime estado del buzon y retorna resultado
        boolean vacio = buzon.estaVacio();               // consulta si el buzon esta vacio
        System.out.println(nombre + " vacio: " + vacio); // imprime el resultado
        return vacio;                                    // retorna para acumular en todosVacios
    }
}
