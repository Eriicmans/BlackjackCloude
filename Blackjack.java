package juego;

import java.util.Iterator;

public class Blackjack {

    private static Blackjack miBlackjack;
    private ListaJugadores listaJugadores;
    private Crupier crupier;

    private Blackjack() {
        this.listaJugadores = new ListaJugadores();
        this.crupier = new Crupier();
    }

    public static Blackjack getBlackjack() {
        if (miBlackjack == null) {
            miBlackjack = new Blackjack();
        }
        return miBlackjack;
    }

    // -------------------------------------------------------------------------
    // Punto de entrada
    // -------------------------------------------------------------------------

    /**
     * Método principal del juego. Orquesta todas las fases en orden:
     * 1. Registro de jugadores
     * 2. Bucle de rondas:
     *    a) Fase de inversiones
     *    b) Reparto de cartas
     *    c) Turno de los jugadores
     *    d) Turno del crupier
     *    e) Resolución de ronda
     *    f) Reinicio de ronda (limpia manos, elimina insolventes)
     *    g) Pregunta si se quiere seguir jugando
     */
    public void jugarPartida() {
        Teclado teclado = Teclado.getTeclado();

        System.out.println("********************************************");
        System.out.println("********* BIENVENIDO A BEICON-CHEESE *******");
        System.out.println("************* B L A C K J A C K ************");
        System.out.println("********************************************\n");

        this.registrarJugadores();

        boolean seguirJugando = true;

        while (seguirJugando && this.listaJugadores.hayJugadores()) {
            this.faseInversiones();
            this.repartirCartas();
            this.jugadoresJuegan();
            this.crupierJuega();
            this.resolverRonda();
            this.reiniciarRonda();
            this.mostrarResumenFinal();
            System.out.println("========= �GRACIAS POR JUGAR! =========");
            if (this.listaJugadores.hayJugadores()) {
                seguirJugando = teclado.leerSiNo(
                        "\n¿Quereis jugar otra ronda?", "S", "N");
            } else {
                System.out.println("\nTodos los jugadores han quebrado. �Fin de la partida!");
            }
        }

        // Mostrar resumen final con ranking
       

       
    }

    // -------------------------------------------------------------------------
    // Fases delegadas
    // -------------------------------------------------------------------------

    private void registrarJugadores() {
        this.listaJugadores.registrarJugadores();
    }

    private void faseInversiones() {
        this.listaJugadores.faseInversiones();
    }

    /**
     * Reparte 2 cartas a cada jugador y 2 al crupier.
     */
    private void repartirCartas() {
        System.out.println("\n========== REPARTO DE CARTAS ==========");
        this.listaJugadores.repartirCartasJugadores();
        this.crupier.pedirCarta();
        this.crupier.pedirCarta();
        System.out.println("  Cartas repartidas.");

        // Mostrar primera carta del crupier (la segunda queda oculta)
        System.out.println("\n  Primera carta del crupier visible:");
        System.out.println("  [" + obtenerPrimeraCarta() + "] y [carta oculta]");
    }

    private void jugadoresJuegan() {
        System.out.println("\n========== TURNO DE LOS JUGADORES ==========");
        this.listaJugadores.jugadoresJuegan();
    }

    private void crupierJuega() {
        this.crupier.juega();
    }

    private void resolverRonda() {
        this.listaJugadores.resolverRonda(this.crupier);
    }
    
    private void mostrarResumenFinal() {
        Ranking ranking = Ranking.getMiRanking();
        ranking.limpiarRanking();

        // Obtener todos los jugadores incluyendo los que quebraron
        java.util.ArrayList<Humano> todosLosJugadores = this.listaJugadores.obtenerTodosLosJugadores();

        for (Humano jugador : todosLosJugadores) {
            ranking.aniadirPuntuacion(new Puntuacion(jugador.getNombre(), jugador.getPuntos(), jugador.getBeiCoins()));
        }

        ranking.mostrarRanking();
    }

    private void reiniciarRonda() {
        this.crupier.reiniciarMano();
        this.listaJugadores.reiniciarRonda();
    }

    // -------------------------------------------------------------------------
    // Auxiliar
    // -------------------------------------------------------------------------

    /**
     * Devuelve la representación de la primera carta del crupier para mostrarla
     * antes de que juegue (la segunda queda oculta, como en el Blackjack real).
     */
    private String obtenerPrimeraCarta() {
        // Accedemos iterando la mano del crupier
        Iterator<Carta> itr = this.crupier.mano.getIterador();
        if (itr.hasNext()) {
            return itr.next().toString();
        }
        return "?";
    }

    // -------------------------------------------------------------------------
    // Resumen Final
    // -------------------------------------------------------------------------

    /**
     * Muestra el resumen final de la partida con un ranking de los jugadores
     * ordenados por puntos y BeiCoins.
     */
   
}
