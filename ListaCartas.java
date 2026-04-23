package juego;

import java.util.ArrayList;
import java.util.Iterator;

public class ListaCartas {

    private ArrayList<Carta> lista;

    public ListaCartas() {
        this.lista = new ArrayList<Carta>();
    }

    public void añadirCarta(Carta pCarta) {
        this.lista.add(pCarta);
    }

    public void vaciar() {
        this.lista.clear();
    }

    public Iterator<Carta> getIterador() {
        return this.lista.iterator();
    }

    /**
     * Suma el valor de la mano aplicando la lógica de los Ases:
     * - Cada As comienza valiendo 11.
     * - Si la suma supera 21 y hay Ases que aún cuentan como 11,
     *   se reduce el primero de ellos a 1 (restando 10).
     * - Se repite hasta que no se pase o no queden Ases "altos".
     *
     * Ejemplos cubiertos (casos 9-23 del informe):
     *   A + 8             = 19  (As=11)
     *   A + 8 + 5         = 14  (As=1, porque 11+8+5=24 → resta 10 → 14)
     *   A + A             = 12  (11+1)
     *   A + A + carta alta = baja ambos Ases a 1 si hace falta
     *   4 Ases            = 14  (11+1+1+1)
     */
    public int sumarMano() {
        int suma = 0;
        int asesAltos = 0; // Ases contando como 11

        Iterator<Carta> itr = this.getIterador();
        while (itr.hasNext()) {
            Carta c = itr.next();
            if (c.esAs()) {
                suma += 11;
                asesAltos++;
            } else {
                suma += c.valorCarta();
            }
        }

        // Reducir Ases de 11 a 1 mientras nos pasemos y haya Ases "altos"
        while (suma > 21 && asesAltos > 0) {
            suma -= 10;
            asesAltos--;
        }

        return suma;
    }

    /**
     * Devuelve true si la mano es un Blackjack natural:
     * exactamente 2 cartas, una de ellas As y la otra con valor 10 (figura o 10).
     */
    public boolean esBlackjackNatural() {
        if (this.lista.size() != 2) return false;
        Carta c1 = this.lista.get(0);
        Carta c2 = this.lista.get(1);
        boolean primerAsSegundoDiez  = c1.esAs() && c2.valorCarta() == 10;
        boolean primerDiezSegundoAs  = c2.esAs() && c1.valorCarta() == 10;
        return primerAsSegundoDiez || primerDiezSegundoAs;
    }

    /**
     * Devuelve una representación legible de las cartas de la mano.
     */
    public String mostrar() {
        StringBuilder sb = new StringBuilder();
        Iterator<Carta> itr = this.getIterador();
        while (itr.hasNext()) {
            Carta c = itr.next();
            sb.append("  [").append(c.toString()).append("]");
        }
        return sb.toString();
    }
}
