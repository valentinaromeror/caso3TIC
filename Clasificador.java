public class Clasificador extends Thread {               // hilo que enruta eventos al servidor correcto
    private int numServidores;                           // = ns, uno por cada buzonConsolidacion
    private Buzon buzonClasificacion;                    // origen: lee eventos normales
    private Buzon[] buzonesConsolidacion;                // destinos: uno por tipo de evento (1..ns)

    static int clasificadoresActivos = 0;                // cuantos clasificadores siguen corriendo (static = compartido)

    public Clasificador(int numServidores, Buzon buzonClasificacion, Buzon[] buzonesConsolidacion) { // constructor
        this.numServidores = numServidores;               // guarda cantidad de servidores
        this.buzonClasificacion = buzonClasificacion;    // guarda referencia al buzon de clasificacion
        this.buzonesConsolidacion = buzonesConsolidacion; // guarda referencia al arreglo de buzones
    }

    @Override
    public void run() {                                  // logica del hilo clasificador
        try {
            while (true) {                               // procesa eventos hasta recibir fin
                Evento evento = buzonClasificacion.sacarEvento(); // lee evento (espera pasiva: wait si vacio)
                if (evento.esFin()) {                    // evento de fin enviado por el administrador
                    synchronized (Clasificador.class) {  // seccion critica: acceso atomico al contador
                        clasificadoresActivos--;          // este clasificador ya termino
                        if (clasificadoresActivos == 0) { // soy el ultimo clasificador activo
                            for (int i = 0; i < numServidores; i++) { // notifica a cada servidor
                                buzonesConsolidacion[i].depositarEvento(new Evento("FIN", -1, true)); // envia fin
                            }
                        }
                    }                                    // libera el lock de Clasificador.class
                    break;                               // el clasificador termina
                }
                int tipo = evento.getTipoEvento();       // obtiene el tipo de evento (1..ns)
                buzonesConsolidacion[tipo - 1].depositarEvento(evento); // envia al servidor correspondiente (pasiva)
            }
        } catch (InterruptedException e) {               // interrupcion inesperada del hilo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}
