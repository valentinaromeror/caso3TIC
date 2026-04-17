public class Evento {                                    // DTO que representa un evento del sistema IoT
    private String idEvento;                             // identificador unico del evento
    private int tipoEvento;                              // tipo 1..ns (indica el servidor destino)
    private boolean esFin;                               // true = señal de terminacion para el hilo receptor

    public Evento(String id, int tipo, boolean esFin) {  // constructor con los tres campos
        this.idEvento = id;                              // asigna identificador
        this.tipoEvento = tipo;                          // asigna tipo
        this.esFin = esFin;                              // asigna bandera de fin
    }

    public String getIdEvento() { return idEvento; }     // retorna el id del evento
    public int getTipoEvento()  { return tipoEvento; }   // retorna el tipo del evento
    public boolean esFin()      { return esFin; }        // retorna si es evento de terminacion
}
