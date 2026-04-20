import java.util.ArrayList;                              // lista para los eventos
import java.util.List;                                   // tipo de la lista

public class Buzon {                                     // recurso compartido entre hilos productores y consumidores
    private List<Evento> listaEventos;                   // cola de eventos pendientes
    private int capacidad;                               // limite de eventos; -1 = ilimitado
    private boolean depositoPasivo;                      // true = depositar usa wait, false = depositar usa yield
    private boolean sacarPasivo;                         // true = sacar usa wait,     false = sacar usa yield

    public Buzon(int capacidad, boolean depositoPasivo, boolean sacarPasivo) { // constructor
        this.capacidad = capacidad;                      // guarda la capacidad maxima
        this.listaEventos = new ArrayList<>();            // inicializa la lista vacia
        this.depositoPasivo = depositoPasivo;            // guarda el modo de espera al depositar
        this.sacarPasivo = sacarPasivo;                  // guarda el modo de espera al sacar
    }

    // ── depositar ─────────────────────────────────────────────────────────────

    public void depositarEvento(Evento evento) throws InterruptedException { // agrega un evento al buzon
        if (depositoPasivo) {                            // modo pasivo: bloquea con wait si esta lleno
            depositarModoPasivo(evento);                 // delega al metodo sincronizado con wait
        } else {                                         // modo semi-activo: reintenta con yield
            while (!depositarSiHayEspacio(evento)) {     // intenta agregar; si no pudo, cede CPU
                Thread.yield();                          // yield fuera del lock para que otros hilos accedan
            }
        }
    }

    private synchronized void depositarModoPasivo(Evento evento) throws InterruptedException { // bloquea si lleno
        while (capacidad != -1 && listaEventos.size() >= capacidad) { // espera mientras este lleno
            wait();                                      // suspende el hilo y libera el monitor
        }
        listaEventos.add(evento);                        // agrega el evento
        notifyAll();                                     // despierta hilos que esperaban por eventos o por espacio
    }

    private synchronized boolean depositarSiHayEspacio(Evento evento) { // intento atomico de depositar
        if (capacidad == -1 || listaEventos.size() < capacidad) { // hay espacio disponible
            listaEventos.add(evento);                    // agrega el evento de forma segura
            notifyAll();                                 // despierta lectores pasivos que esperaban con wait
            return true;                                 // indica que pudo agregar
        }
        return false;                                    // no habia espacio, el caller hara yield
    }

    // ── sacar ─────────────────────────────────────────────────────────────────

    public Evento sacarEvento() throws InterruptedException { // retira y retorna el primer evento
        if (sacarPasivo) {                               // modo pasivo: bloquea con wait si esta vacio
            return sacarModoPasivo();                    // delega al metodo sincronizado con wait
        } else {                                         // modo semi-activo: reintenta con yield
            Evento evento = sacarSiHayEvento();          // intento inicial de sacar
            while (evento == null) {                     // mientras no haya evento disponible
                Thread.yield();                          // yield fuera del lock para que otros hilos depositen
                evento = sacarSiHayEvento();             // reintenta sacar
            }
            return evento;                               // retorna el evento obtenido
        }
    }

    private synchronized Evento sacarModoPasivo() throws InterruptedException { // bloquea si vacio
        while (listaEventos.isEmpty()) {                 // espera mientras este vacio
            wait();                                      // suspende el hilo y libera el monitor
        }
        Evento evento = listaEventos.remove(0);          // extrae el primer evento
        notifyAll();                                     // despierta depositores pasivos que esperaban con wait
        return evento;                                   // retorna el evento extraido
    }

    private synchronized Evento sacarSiHayEvento() {    // intento atomico de sacar
        if (!listaEventos.isEmpty()) {                   // hay al menos un evento
            return listaEventos.remove(0);               // extrae y retorna el evento de forma segura
        }
        return null;                                     // no habia evento, el caller hara yield
    }

    public synchronized boolean estaVacio() {           // consulta si el buzon no tiene eventos
        return listaEventos.isEmpty();                   // retorna true si la lista esta vacia
    }
}