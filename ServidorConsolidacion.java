import java.util.Random;                                 // para generar tiempo de procesamiento

public class ServidorConsolidacion extends Thread {      // hilo que consolida y despliega eventos
    private int idServidor;                              // identificador unico del servidor (1..ns)
    private Buzon buzonConsolidacion;                    // buzon exclusivo de este servidor
    private Random random;                               // generador para el tiempo de procesamiento

    public ServidorConsolidacion(int idServidor, Buzon buzonConsolidacion) { // constructor
        this.idServidor = idServidor;                    // guarda el id del servidor
        this.buzonConsolidacion = buzonConsolidacion;    // guarda referencia a su buzon
        this.random = new Random();                      // inicializa el generador aleatorio
    }

    @Override
    public void run() {                                  // logica del hilo servidor
        try {
            while (true) {                               // procesa eventos hasta recibir fin
                Evento evento = buzonConsolidacion.sacarEvento(); // lee evento (espera pasiva: wait si vacio)
                if (evento.esFin()) break;               // evento de fin: el servidor termina
                int tiempoMs = 100 + random.nextInt(901); // tiempo aleatorio entre 100 y 1000 ms
                Thread.sleep(tiempoMs);                  // simula el procesamiento del evento
                System.out.println("Servidor " + idServidor + " proceso evento " + evento.getIdEvento()); // informa
            }
        } catch (InterruptedException e) {               // interrupcion inesperada del hilo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}
