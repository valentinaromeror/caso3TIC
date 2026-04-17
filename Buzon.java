import java.util.ArrayList;                              // lista dinamica para los eventos
import java.util.List;                                   // tipo de la lista

public class Buzon {                                     // recurso compartido entre hilos productores y consumidores
    private List<Evento> listaEventos;                   // cola de eventos pendientes
    private int capacidad;                               // limite de eventos; -1 = ilimitado
    private boolean esperaPasiva;                        // true = wait/notifyAll, false = yield (semi-activa)

    public Buzon(int capacidad, boolean esperaPasiva) {  // constructor: define capacidad y modo de espera
        this.capacidad = capacidad;                      // guarda la capacidad maxima
        this.listaEventos = new ArrayList<>();            // inicializa la lista vacia
        this.esperaPasiva = esperaPasiva;                // guarda el modo de espera
    }

    public void depositarEvento(Evento e) throws InterruptedException { // agrega un evento al buzon
        if (esperaPasiva) {                              // modo pasivo: usa wait/notifyAll
            synchronized (this) {                        // adquiere el monitor del buzon
                while (capacidad != -1 && listaEventos.size() >= capacidad) { // espera si esta lleno
                    wait();                              // libera el monitor y suspende el hilo
                }
                listaEventos.add(e);                     // agrega el evento a la lista
                notifyAll();                             // despierta hilos que esperan por eventos
            }                                            // libera el monitor
        } else {                                         // modo semi-activo: yield fuera del lock
            while (true) {                               // reintenta hasta que haya espacio
                synchronized (this) {                    // adquiere el monitor brevemente
                    if (capacidad == -1 || listaEventos.size() < capacidad) { // hay espacio disponible
                        listaEventos.add(e);             // agrega el evento
                        return;                          // sale del metodo
                    }
                }                                        // libera el monitor antes de yield
                Thread.yield();                          // cede CPU sin retener el lock
            }
        }
    }

    public Evento sacarEvento() throws InterruptedException { // retira y retorna el primer evento
        if (esperaPasiva) {                              // modo pasivo: usa wait/notifyAll
            synchronized (this) {                        // adquiere el monitor del buzon
                while (listaEventos.isEmpty()) {         // espera si no hay eventos
                    wait();                              // libera el monitor y suspende el hilo
                }
                Evento e = listaEventos.remove(0);       // extrae el primer evento
                notifyAll();                             // despierta hilos que esperan por espacio
                return e;                                // retorna el evento extraido
            }                                            // libera el monitor
        } else {                                         // modo semi-activo: yield fuera del lock
            while (true) {                               // reintenta hasta encontrar un evento
                synchronized (this) {                    // adquiere el monitor brevemente
                    if (!listaEventos.isEmpty()) {        // hay al menos un evento
                        return listaEventos.remove(0);   // extrae y retorna el evento
                    }
                }                                        // libera el monitor antes de yield
                Thread.yield();                          // cede CPU sin retener el lock
            }
        }
    }

    public synchronized boolean estaVacio() {           // consulta si el buzon no tiene eventos
        return listaEventos.isEmpty();                   // retorna true si la lista esta vacia
    }
}
