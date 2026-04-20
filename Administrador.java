import java.util.Random;                                 // para decidir si el evento es inofensivo

public class Administrador extends Thread {              // hilo que inspecciona eventos sospechosos
    private int numClasificadores;                       // cantidad de clasificadores a notificar al terminar
    private Buzon buzonAlertas;                          // lee alertas enviadas por el broker
    private Buzon buzonClasificacion;                    // eventos inofensivos que pasan inspeccion
    private Random random;                               // generador para decidir si el evento es inofensivo

    public Administrador(int numClasificadores, Buzon buzonAlertas, Buzon buzonClasificacion) { // constructor
        this.numClasificadores = numClasificadores;      // guarda cantidad de clasificadores
        this.buzonAlertas = buzonAlertas;                // guarda referencia al buzon de alertas
        this.buzonClasificacion = buzonClasificacion;    // guarda referencia al buzon de clasificacion
        this.random = new Random();                      // inicializa el generador aleatorio
    }

    @Override
    public void run() {                                  // logica del hilo administrador
        try {
            boolean termino = false;                     // bandera para saber cuando terminar
            while (!termino) {                           // procesa alertas hasta recibir evento de fin
                Evento evento = buzonAlertas.sacarEvento(); // lee alerta (semi-activa: yield si vacio)
                if (evento.esFin()) {                    // evento de fin enviado por el broker
                    for (int i = 0; i < numClasificadores; i++) { // notifica a cada clasificador
                        buzonClasificacion.depositarEvento(new Evento("FIN", -1, true)); // envia fin (pasiva)
                    }
                    termino = true;                      // indica que ya termino el loop
                } else {                                 // es un evento normal sospechoso
                    int numero = random.nextInt(21);     // numero aleatorio entre 0 y 20 inclusive
                    if (numero % 4 == 0) {               // multiplo de 4: evento inofensivo
                        buzonClasificacion.depositarEvento(evento); // va a clasificacion (pasiva)
                    } else {                             // no es multiplo de 4: evento malicioso
                        System.out.println("Evento descartado: " + evento.getIdEvento()); // descarta e informa
                    }
                }
            }
        } catch (InterruptedException e) {               // interrupcion inesperada del hilo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}