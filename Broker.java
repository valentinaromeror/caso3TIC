import java.util.Random;                                 // para clasificar eventos como anomalos

public class Broker extends Thread {                     // hilo que mueve eventos a alertas o clasificacion
    private int totalEventos;                            // cantidad total de eventos a procesar
    private Buzon buzonEntrada;                          // origen: lee eventos generados por los sensores
    private Buzon buzonAlertas;                          // destino si el evento es anomalo
    private Buzon buzonClasificacion;                    // destino si el evento es normal
    private Random random;                               // generador para decidir si el evento es anomalo

    public Broker(int totalEventos, Buzon buzonEntrada,  // constructor
                  Buzon buzonAlertas, Buzon buzonClasificacion) {
        this.totalEventos = totalEventos;                // guarda total de eventos esperados
        this.buzonEntrada = buzonEntrada;                // guarda referencia al buzon de entrada
        this.buzonAlertas = buzonAlertas;                // guarda referencia al buzon de alertas
        this.buzonClasificacion = buzonClasificacion;    // guarda referencia al buzon de clasificacion
        this.random = new Random();                      // inicializa el generador aleatorio
    }

    @Override
    public void run() {                                  // logica del hilo broker
        try {
            for (int i = 0; i < totalEventos; i++) {     // procesa exactamente totalEventos eventos
                Evento evento = buzonEntrada.sacarEvento();      // lee el siguiente evento (semi-activa: yield si vacio)
                int numero = random.nextInt(201);             // numero aleatorio entre 0 y 200 inclusive
                if (numero % 8 == 0) {                        // multiplo de 8: evento anomalo
                    buzonAlertas.depositarEvento(evento);     // envia al administrador (semi-activa, ilimitado)
                } else {                                       // no es multiplo de 8: evento normal
                    buzonClasificacion.depositarEvento(evento); // envia a los clasificadores (pasiva)
                }
            }
            buzonAlertas.depositarEvento(new Evento("FIN", -1, true)); // señal de fin al administrador
        } catch (InterruptedException e) {               // interrupcion inesperada del hilo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}
