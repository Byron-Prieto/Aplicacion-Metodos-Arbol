/**
 * Clase Nodo - Representa un nodo del árbol binario de búsqueda.
 *
 * Cada nodo guarda:
 * - su dato (entero)
 * - referencias a sus hijos izquierdo y derecho
 * - su posición actual (x, y) en pantalla, para animación
 * - su posición destino (targetX, targetY) cuando el árbol se reorganiza
 */
public class Nodo {

    private int dato;
    private Nodo izquierdo;
    private Nodo derecho;

    // Posición actual en pantalla (donde se está dibujando AHORA)
    public double x;
    public double y;

    // Posición a donde el nodo debe moverse (la posición "correcta")
    public double targetX;
    public double targetY;

    public Nodo(int dato) {
        this.dato = dato;
        this.izquierdo = null;
        this.derecho = null;
    }

    public int getDato() {
        return dato;
    }

    public void setDato(int dato) {
        this.dato = dato;
    }

    public Nodo getIzquierdo() {
        return izquierdo;
    }

    public void setIzquierdo(Nodo izquierdo) {
        this.izquierdo = izquierdo;
    }

    public Nodo getDerecho() {
        return derecho;
    }

    public void setDerecho(Nodo derecho) {
        this.derecho = derecho;
    }

    /** Dice si el nodo es una hoja (no tiene hijos). */
    public boolean esHoja() {
        return izquierdo == null && derecho == null;
    }

    /** Cuenta cuántos hijos tiene (0, 1 o 2). */
    public int cantidadHijos() {
        int c = 0;
        if (izquierdo != null) c++;
        if (derecho != null) c++;
        return c;
    }
}
