package juego;

public abstract class Jugador {

    protected ListaCartas mano;
    private String nombre;

    public Jugador(String pNombre) {
        this.nombre = pNombre;
        this.mano = new ListaCartas();
    }

    public String getNombre() {
        return this.nombre;
    }

    /**
     * Delega el cálculo del valor de la mano a ListaCartas,
     * donde reside la lógica de los Ases.
     */
    public int valorMano() {
        return this.mano.sumarMano();
    }

    public boolean seHaPasado() {
        return this.valorMano() > 21;
    }

    /**
     * Muestra por pantalla la mano actual del jugador y su valor.
     */
    public void mostrarMano() {
        System.out.println("  Mano de " + this.nombre + ":");
        System.out.println(this.mano.mostrar());
        System.out.println("  Valor: " + this.valorMano());
    }

    /**
     * Pide una carta a la Baraja (Singleton) y la añade a la mano.
     */
    public void pedirCarta() {
        Baraja baraja = Baraja.getBaraja();
        Carta nuevaCarta = baraja.extraerCarta();
        if (nuevaCarta != null) {
            this.mano.añadirCarta(nuevaCarta);
        }
    }

    /**
     * Vacía la mano al inicio de cada ronda.
     */
    public void reiniciarMano() {
        this.mano.vaciar();
    }

    /**
     * Turno de juego. Cada subclase implementa sus propias reglas.
     */
    public abstract void juega();
}
