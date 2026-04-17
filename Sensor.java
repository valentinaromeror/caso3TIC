import java.util.Random;                                 // para generar tipoEvento aleatorio

public class Sensor extends Thread {                     // hilo productor de eventos IoT
    private int idSensor;                                // identificador unico del sensor (1..ni)
    private int numEventos;                              // total de eventos a generar = base * idSensor
    private int ns;                                      // rango del tipoEvento: 1..ns
    private Buzon buzonEntrada;                          // buzon donde deposita los eventos
    private Random random;                               // generador de numeros aleatorios

    public Sensor(int idSensor, int numEventos, int ns, Buzon buzonEntrada) { // constructor
        this.idSensor = idSensor;                        // guarda el id del sensor
        this.numEventos = numEventos;                    // guarda la cantidad de eventos a generar
        this.ns = ns;                                    // guarda el rango de tipos de evento
        this.buzonEntrada = buzonEntrada;                // guarda referencia al buzon de entrada
        this.random = new Random();                      // inicializa el generador aleatorio
    }

    @Override
    public void run() {                                  // logica del hilo sensor
        try {
            for (int secuencial = 1; secuencial <= numEventos; secuencial++) { // genera cada evento
                String id = "S" + idSensor + "-" + secuencial;  // id unico: "S<sensor>-<seq>"
                int tipo = random.nextInt(ns) + 1;       // tipoEvento aleatorio entre 1 y ns
                buzonEntrada.depositarEvento(new Evento(id, tipo, false)); // deposita el evento
                Thread.yield();                          // espera semi-activa: cede CPU entre generaciones
            }
        } catch (InterruptedException e) {               // interrupcion inesperada del hilo
            e.printStackTrace();                         // imprime la traza del error
        }
    }
}
