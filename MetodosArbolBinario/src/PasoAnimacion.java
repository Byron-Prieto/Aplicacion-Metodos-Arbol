/**
 * Clase PasoAnimacion - representa un paso individual durante la animación
 * de cualquier operación del ABB.
 *
 * Incluye dos callbacks opcionales:
 *   - accionInicio: se ejecuta justo cuando el paso comienza
 *                   (típicamente: conectar un nodo nuevo al árbol antes de
 *                    resaltarlo como recién insertado).
 *   - accionFin:    se ejecuta justo antes de avanzar al siguiente paso
 *                   (típicamente: desconectar el nodo eliminado del árbol
 *                    después de mostrarlo resaltado en rojo).
 *
 * Esto permite que la animación refleje fielmente lo que ocurre, sin que el
 * árbol cambie todo de golpe ANTES de que la animación empiece.
 */
public class PasoAnimacion {

    public enum Tipo {
        VISITAR,        // Estamos visitando este nodo (resaltar amarillo)
        COMPARAR,       // Comparando con un valor (mensaje informativo)
        ENCONTRADO,     // El nodo buscado se encontró (verde)
        NO_ENCONTRADO,  // No existe en el árbol
        INSERTAR,       // Se insertó un nodo nuevo (turquesa)
        ELIMINAR,       // Se eliminó un nodo (rojo)
        REEMPLAZAR,     // Reemplazo de un nodo por otro (al eliminar con 2 hijos)
        RESULTADO,      // Resultado final de una operación que retorna valor
        MENSAJE         // Solo un mensaje para el log
    }

    public final Tipo tipo;
    public final Nodo nodo;            // El nodo afectado (puede ser null)
    public final String mensaje;       // Mensaje para mostrar en el log
    public final Runnable accionInicio;
    public final Runnable accionFin;

    public PasoAnimacion(Tipo tipo, Nodo nodo, String mensaje,
                         Runnable accionInicio, Runnable accionFin) {
        this.tipo = tipo;
        this.nodo = nodo;
        this.mensaje = mensaje;
        this.accionInicio = accionInicio;
        this.accionFin = accionFin;
    }

    public PasoAnimacion(Tipo tipo, Nodo nodo, String mensaje) {
        this(tipo, nodo, mensaje, null, null);
    }

    public PasoAnimacion(Tipo tipo, String mensaje) {
        this(tipo, null, mensaje, null, null);
    }

    // Helpers de creación para mejor legibilidad
    public static PasoAnimacion conAccionInicio(Tipo tipo, Nodo nodo, String mensaje, Runnable a) {
        return new PasoAnimacion(tipo, nodo, mensaje, a, null);
    }

    public static PasoAnimacion conAccionFin(Tipo tipo, Nodo nodo, String mensaje, Runnable a) {
        return new PasoAnimacion(tipo, nodo, mensaje, null, a);
    }
}
