import java.io.File;                                     // para leer el archivo de configuracion
import java.util.Scanner;                                // para parsear los parametros del archivo

public class Main {                                      // punto de entrada del simulador IoT

    public static void main(String[] args) {             // metodo principal
        try {
            String rutaConfig = (args.length > 0) ? args[0] : "parametros.txt"; // ruta del archivo de parametros
            int ni, base, nc, ns, tam1, tam2;            // parametros del archivo de configuracion
            try (Scanner scanner = new Scanner(new File(rutaConfig))) { // abre y cierra el archivo automaticamente
                ni   = scanner.nextInt();                // numero de sensores
                base = scanner.nextInt();                // eventos base: sensor i genera base*i eventos
                nc   = scanner.nextInt();                // numero de clasificadores
                ns   = scanner.nextInt();                // numero de servidores y tipos de evento
                tam1 = scanner.nextInt();                // capacidad del buzonClasificacion
                tam2 = scanner.nextInt();                // capacidad de cada buzonConsolidacion
            }

            int totalEventos = base * ni * (ni + 1) / 2; // suma base*(1+2+...+ni)

            System.out.println("Configuracion leida: ni=" + ni + " base=" + base + " nc=" + nc
                    + " ns=" + ns + " tam1=" + tam1 + " tam2=" + tam2);
            System.out.println("Total de eventos a generar: " + totalEventos);

            // ── crear buzones ─────────────────────────────────────────────────
            //                                         capacidad  depositoPasivo  sacarPasivo
            Buzon buzonEntrada       = new Buzon(-1,   false,     true);  // deposito semi-activa (sensores), sacar pasiva (broker)
            Buzon buzonAlertas       = new Buzon(-1,   false,     false); // deposito semi-activa (broker),   sacar semi-activa (admin)
            Buzon buzonClasificacion = new Buzon(tam1, false,     true);  // deposito semi-activa (broker/admin), sacar pasiva (clasificadores)

            Buzon[] buzonesConsolidacion = new Buzon[ns];                 // un buzon por cada tipo de evento
            for (int i = 0; i < ns; i++) {
                buzonesConsolidacion[i] = new Buzon(tam2, true, true);    // deposito pasiva (clasificadores), sacar pasiva (servidores)
            }

            Clasificador.clasificadoresActivos = nc;     // inicializa el contador antes de crear los hilos

            // ── crear hilos ───────────────────────────────────────────────────
            Thread[] sensores = new Thread[ni];          // arreglo con los ni sensores
            for (int i = 0; i < ni; i++) {
                sensores[i] = new Sensor(i + 1, base * (i + 1), ns, buzonEntrada); // sensor i+1 genera base*(i+1) eventos
            }

            Broker broker = new Broker(totalEventos, buzonEntrada, buzonAlertas, buzonClasificacion); // unico broker
            Administrador administrador = new Administrador(nc, buzonAlertas, buzonClasificacion);    // unico administrador

            Thread[] clasificadores = new Thread[nc];    // arreglo con los nc clasificadores
            for (int i = 0; i < nc; i++) {
                clasificadores[i] = new Clasificador(ns, buzonClasificacion, buzonesConsolidacion); // todos leen del mismo buzon
            }

            Thread[] servidores = new Thread[ns];        // arreglo con los ns servidores
            for (int i = 0; i < ns; i++) {
                servidores[i] = new ServidorConsolidacion(i + 1, buzonesConsolidacion[i]); // cada uno tiene su propio buzon
            }

            // ── lanzar hilos ──────────────────────────────────────────────────
            System.out.println("Lanzando hilos...");
            for (Thread s : sensores)       s.start();   // lanza los sensores
            broker.start();                              // lanza el broker
            administrador.start();                       // lanza el administrador
            for (Thread c : clasificadores) c.start();   // lanza los clasificadores
            for (Thread s : servidores)     s.start();   // lanza los servidores

            // ── esperar que todos terminen ────────────────────────────────────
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

            // ── revisar que los buzones quedaron vacios ───────────────────────
            System.out.println("Todos los hilos terminaron.");
            System.out.println("Revisando los buzones...");

            boolean todosVacios = true;                  // se actualiza si algun buzon no queda vacio

            boolean vBuzonEntrada = buzonEntrada.estaVacio();
            System.out.println("  buzonEntrada:       " + vBuzonEntrada);
            todosVacios = todosVacios && vBuzonEntrada;

            boolean vBuzonAlertas = buzonAlertas.estaVacio();
            System.out.println("  buzonAlertas:       " + vBuzonAlertas);
            todosVacios = todosVacios && vBuzonAlertas;

            boolean vBuzonClasificacion = buzonClasificacion.estaVacio();
            System.out.println("  buzonClasificacion: " + vBuzonClasificacion);
            todosVacios = todosVacios && vBuzonClasificacion;

            for (int i = 0; i < ns; i++) {
                boolean vConsolidacion = buzonesConsolidacion[i].estaVacio();
                System.out.println("  buzonesConsolidacion[" + i + "]: " + vConsolidacion);
                todosVacios = todosVacios && vConsolidacion;
            }

            if (todosVacios) {
                System.out.println("Todos los buzones quedaron vacios, simulacion correcta.");
            } else {
                System.out.println("Ojo: algun buzon no quedo vacio.");
            }

        } catch (Exception e) {                          // error al leer el archivo u otro fallo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}