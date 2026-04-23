package juego;

public class Humano extends Jugador {

    private int beiCoins;
    private int inversion;
    private int puntos;

    public Humano(String pNombre, int pSaldoInicial) {
        super(pNombre);
        this.beiCoins = pSaldoInicial;
        this.inversion = 0;
        this.puntos = 0;
    }

    public int getBeiCoins() {
        return this.beiCoins;
    }

    public int getInversion() {
        return this.inversion;
    }
    
    public int getPuntos() {
        return this.puntos;
    }

    public boolean tieneSaldo() {
        return this.beiCoins > 0;
    }

    /**
     * Resta la inversión del saldo. Devuelve false si el saldo es insuficiente.
     */
    public boolean invertir(int pInversion) {
        if (pInversion <= 0 || pInversion > this.beiCoins) {
            return false;
        }
        this.inversion = pInversion;
        this.beiCoins -= pInversion;
        return true;
    }

    /**
     * Suma la ganancia al saldo (incluye la devolución de la apuesta inicial).
     */
    public void cobrar(int pCantidad) {
        this.beiCoins += pCantidad;
    }
    
    /**
     * Suma puntos al jugador (se usan para el ranking final).
     */
    public void sumarPuntos(int pPuntos) {
        this.puntos += pPuntos;
    }
    
   

    /**
     * Turno interactivo del jugador humano.
     * - Si tiene Blackjack natural, gana automáticamente (se gestiona en resolverRonda).
     * - Si llega a 21, se planta automáticamente.
     * - En cada paso muestra la mano, el valor y pregunta si quiere carta.
     */
    @Override
    public void juega() {
        Teclado teclado = Teclado.getTeclado();
        boolean seHaPlantado = false;

        System.out.println("\n--- Turno de " + this.getNombre() + " ---");

        // Blackjack natural: avisamos pero no terminamos aquí,
        // resolverRonda() se encargará del pago 3:2.
        if (this.mano.esBlackjackNatural()) {
            this.mostrarMano();
            System.out.println("  ¡BLACKJACK! Espera a que el crupier juegue.");
            return;
        }

        while (!seHaPlantado && !this.seHaPasado()) {
            this.mostrarMano();

            // Llegar a 21: plante automático
            if (this.valorMano() == 21) {
                System.out.println("  ¡21! Te plantas automáticamente.");
                seHaPlantado = true;
                break;
            }

            boolean quiereCarta = teclado.leerSiNo(
                    "\n  " + this.getNombre() + ", ¿quieres carta?", "S", "N");

            if (quiereCarta) {
                this.pedirCarta();
            } else {
                seHaPlantado = true;
            }
        }

        if (this.seHaPasado()) {
            this.mostrarMano();
            System.out.println("  ¡Te has pasado de 21!");
        } else if (seHaPlantado) {
            System.out.println("  " + this.getNombre() + " se planta con " + this.valorMano() + ".");
        }
    }
}
