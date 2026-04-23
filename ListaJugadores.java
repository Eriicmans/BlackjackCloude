package juego;

import java.util.ArrayList;
import java.util.Iterator;

public class ListaJugadores {

    private ArrayList<Humano> lista;
    private ArrayList<Humano> jugadoresEliminados;

    public ListaJugadores() {
        this.lista = new ArrayList<Humano>();
        this.jugadoresEliminados = new ArrayList<Humano>();
    }

    // -------------------------------------------------------------------------
    // Registro
    // -------------------------------------------------------------------------

    /**
     * Pide el número de jugadores y sus nombres. Todos comienzan con 300 BeiCoins.
     * Validaciones: nombre no vacío, número de jugadores entre 1 y 6.
     */
    public void registrarJugadores() {
        Teclado teclado = Teclado.getTeclado();
        final int SALDO_INICIAL = 300;

        int numJugadores = teclado.leerEntero("¿Cuántos jugadores van a participar?", 1, 6);

        for (int i = 1; i <= numJugadores; i++) {
            System.out.println("\n--- Jugador " + i + " ---");
            String nombre = teclado.leerString("Introduce tu nombre:");
            this.lista.add(new Humano(nombre, SALDO_INICIAL));
            System.out.println("  " + nombre + " registrado con " + SALDO_INICIAL + " BeiCoins.");
        }
    }

    // -------------------------------------------------------------------------
    // Fases del juego (delegadas desde Blackjack)
    // -------------------------------------------------------------------------

    /**
     * Recorre todos los jugadores y pide su apuesta para la ronda actual.
     * Valida que la apuesta sea positiva y no supere el saldo disponible.
     */
    public void faseInversiones() {
        Teclado teclado = Teclado.getTeclado();
        Iterator<Humano> itr = this.getIterador();

        System.out.println("\n========== FASE DE APUESTAS ==========");

        while (itr.hasNext()) {
            Humano jugador = itr.next();
            System.out.println("\n  " + jugador.getNombre()
                    + " — BeiCoins disponibles: " + jugador.getBeiCoins());

            boolean apuestaAceptada = false;
            while (!apuestaAceptada) {
                int apuesta = teclado.leerEntero(
                        "  ¿Cuántos BeiCoins apuestas?", 1, jugador.getBeiCoins());
                apuestaAceptada = jugador.invertir(apuesta);
                if (!apuestaAceptada) {
                    System.out.println("  [!] Saldo insuficiente. Inténtalo de nuevo.");
                }
            }
            System.out.println("  Apuesta registrada: " + jugador.getInversion() + " BeiCoins.");
        }
    }

    /**
     * Reparte 2 cartas a cada jugador (delega en Jugador.pedirCarta()).
     */
    public void repartirCartasJugadores() {
        Iterator<Humano> itr = this.getIterador();
        while (itr.hasNext()) {
            Humano jugador = itr.next();
            jugador.pedirCarta();
            jugador.pedirCarta();
        }
    }

    /**
     * Cada jugador humano juega su turno en orden.
     */
    public void jugadoresJuegan() {
        Iterator<Humano> itr = this.getIterador();
        while (itr.hasNext()) {
            itr.next().juega();
        }
    }

    /**
     * Compara el resultado de cada jugador contra el crupier y actualiza BeiCoins y Puntos.
     *
     * Reglas:
     *  - Blackjack natural del jugador (y crupier sin BJ): pago 3:2 → cobran apuesta + apuesta*1.5, 3 puntos
     *  - Jugador pasado:                                  pierde la apuesta (ya descontada), 0 puntos
     *  - Crupier pasado o jugador > crupier:              gana → cobran apuesta * 2, 1 punto
     *  - Empate (push):                                   devuelven la apuesta exacta, 0.5 puntos
     *  - Jugador < crupier:                               pierde (ya descontada), 0 puntos
     */
    public void resolverRonda(Crupier crupier) {
        System.out.println("\n========== RESULTADO DE LA RONDA ==========");

        int valorCrupier = crupier.valorMano();
        boolean crupierPasado = crupier.seHaPasado();
        boolean crupierBJ = crupier.mano.esBlackjackNatural();

        Iterator<Humano> itr = this.getIterador();
        while (itr.hasNext()) {
            Humano jugador = itr.next();
            int valorJugador = jugador.valorMano();
            int apuesta = jugador.getInversion();
            boolean jugadorPasado = jugador.seHaPasado();
            boolean jugadorBJ = jugador.mano.esBlackjackNatural();

            System.out.println("\n  " + jugador.getNombre()
                    + " — mano: " + valorJugador
                    + " | Crupier: " + valorCrupier);

            if (jugadorPasado) {
                // Pierde — apuesta ya descontada en faseInversiones
                System.out.println("  --> PIERDE (se pasó de 21). Pierde " + apuesta + " BeiCoins.");
                jugador.sumarPuntos(0);

            } else if (jugadorBJ && !crupierBJ) {
                // Blackjack natural: pago 3:2
                int pago = apuesta + (int) Math.floor(apuesta * 1.5);
                jugador.cobrar(pago);
                System.out.println("  --> ¡BLACKJACK! Cobra " + pago + " BeiCoins.");
                jugador.sumarPuntos(3);

            } else if (jugadorBJ && crupierBJ) {
                // Ambos BJ: push
                jugador.cobrar(apuesta);
                System.out.println("  --> EMPATE (ambos Blackjack). Se devuelven " + apuesta + " BeiCoins.");
                jugador.sumarPuntos(1);

            } else if (!crupierBJ && crupierPasado) {
                // Crupier se pasó, jugador no: gana
                jugador.cobrar(apuesta * 2);
                System.out.println("  --> GANA (crupier se pasó). Cobra " + (apuesta * 2) + " BeiCoins.");
                jugador.sumarPuntos(1);

            } else if (!crupierPasado && valorJugador > valorCrupier) {
                // Jugador gana normalmente
                jugador.cobrar(apuesta * 2);
                System.out.println("  --> GANA. Cobra " + (apuesta * 2) + " BeiCoins.");
                jugador.sumarPuntos(1);

            } else if (valorJugador == valorCrupier) {
                // Empate (push): devolvemos la apuesta
                jugador.cobrar(apuesta);
                System.out.println("  --> EMPATE. Se devuelven " + apuesta + " BeiCoins.");
                jugador.sumarPuntos(1);

            } else {
                // Pierde
                System.out.println("  --> PIERDE. Pierde " + apuesta + " BeiCoins.");
                jugador.sumarPuntos(0);
            }

            System.out.println("  Saldo actual: " + jugador.getBeiCoins() + " BeiCoins.");
        }
    }

    /**
     * Limpia la mano de todos los jugadores y elimina a los que se han quedado
     * sin BeiCoins (bancarrota).
     */
    public void reiniciarRonda() {
        Iterator<Humano> itr = this.lista.iterator();
        while (itr.hasNext()) {
            Humano jugador = itr.next();
            jugador.reiniciarMano();
            if (!jugador.tieneSaldo()) {
                System.out.println("\n  " + jugador.getNombre()
                        + " se ha quedado sin BeiCoins y abandona la partida.");
                this.jugadoresEliminados.add(jugador);
                itr.remove();
            }
        }
    }

    /**
     * Devuelve true si queda al menos un jugador activo.
     */
    public boolean hayJugadores() {
        return !this.lista.isEmpty();
    }

    // -------------------------------------------------------------------------
    // Acceso interno
    // -------------------------------------------------------------------------

    private Iterator<Humano> getIterador() {
        return this.lista.iterator();
    }

    /**
     * Devuelve la lista de jugadores para procesarla en el ranking
     */
    public ArrayList<Humano> obtenerJugadores() {
        return this.lista;
    }

    /**
     * Devuelve todos los jugadores (activos y eliminados) para el ranking final
     */
    public ArrayList<Humano> obtenerTodosLosJugadores() {
        ArrayList<Humano> todos = new ArrayList<Humano>(this.lista);
        todos.addAll(this.jugadoresEliminados);
        return todos;
    }
}
