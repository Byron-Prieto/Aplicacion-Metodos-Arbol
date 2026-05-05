import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Clase ArbolBinarioBusqueda - implementación completa del ABB.
 *
 * IMPORTANTE: las operaciones que MODIFICAN el árbol (agregar, eliminar,
 * borrarArbol) NO modifican la estructura de inmediato. En su lugar, las
 * modificaciones se encapsulan en callbacks (Runnable) dentro de cada paso
 * de animación, y se ejecutan en el momento adecuado durante la animación.
 *
 * De este modo:
 *   - Al agregar: el nodo nuevo aparece en pantalla justo en el paso INSERTAR.
 *   - Al eliminar: el nodo permanece visible (resaltado en rojo) durante el
 *                  paso ELIMINAR, y solo se desconecta del árbol al pasar al
 *                  siguiente paso.
 *
 * Métodos implementados (los que pide la diapositiva, sección 6):
 *   estaVacio, agregar, existe, recorrerInorden/Preorden/Postorden,
 *   imprimirAmplitud, obtenerPeso, obtenerAltura, obtenerNivel,
 *   contarHojas, obtenerNodoMenor, obtenerNodoMayor, eliminar, borrarArbol.
 */
public class ArbolBinarioBusqueda {

    private Nodo raiz;

    public Nodo getRaiz() { return raiz; }

    // =====================================================================
    // 1. estaVacio
    // =====================================================================
    public boolean estaVacio() {
        return raiz == null;
    }

    // =====================================================================
    // 2. agregar  (inserción ABB clásica)
    // =====================================================================
    public List<PasoAnimacion> agregar(int valor) {
        List<PasoAnimacion> pasos = new ArrayList<>();

        // Caso especial: árbol vacío
        if (raiz == null) {
            final Nodo nuevo = new Nodo(valor);
            pasos.add(PasoAnimacion.conAccionInicio(
                    PasoAnimacion.Tipo.INSERTAR, nuevo,
                    "Árbol vacío. " + valor + " se inserta como raíz.",
                    () -> raiz = nuevo));
            return pasos;
        }

        // Recorrer hasta encontrar posición libre
        Nodo actual = raiz;
        Nodo padre = null;
        boolean fueIzquierda = false;

        while (actual != null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "Comparando " + valor + " con " + actual.getDato()));

            if (valor == actual.getDato()) {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                        "El valor " + valor + " ya existe. No se inserta (no se permiten duplicados)."));
                return pasos;
            }
            padre = actual;
            if (valor < actual.getDato()) {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                        valor + " < " + actual.getDato() + " → bajar por la IZQUIERDA"));
                actual = actual.getIzquierdo();
                fueIzquierda = true;
            } else {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                        valor + " > " + actual.getDato() + " → bajar por la DERECHA"));
                actual = actual.getDerecho();
                fueIzquierda = false;
            }
        }

        // Agregar el paso INSERTAR con callback que conecta el nodo nuevo
        final Nodo nuevo = new Nodo(valor);
        final Nodo padreFinal = padre;
        final boolean izq = fueIzquierda;
        pasos.add(PasoAnimacion.conAccionInicio(
                PasoAnimacion.Tipo.INSERTAR, nuevo,
                "Hueco encontrado. " + valor + " se inserta como hijo "
                        + (izq ? "izquierdo" : "derecho")
                        + " de " + padreFinal.getDato(),
                () -> {
                    if (izq) padreFinal.setIzquierdo(nuevo);
                    else padreFinal.setDerecho(nuevo);
                }));

        return pasos;
    }

    // =====================================================================
    // 3. existe / buscar
    // =====================================================================
    public List<PasoAnimacion> existe(int valor) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.NO_ENCONTRADO,
                    "El árbol está vacío. " + valor + " no existe."));
            return pasos;
        }
        Nodo actual = raiz;
        while (actual != null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "Comparando " + valor + " con " + actual.getDato()));
            if (valor == actual.getDato()) {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, actual,
                        "¡ENCONTRADO! El valor " + valor + " sí existe en el árbol."));
                return pasos;
            }
            if (valor < actual.getDato()) {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                        valor + " < " + actual.getDato() + " → buscar por la IZQUIERDA"));
                actual = actual.getIzquierdo();
            } else {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                        valor + " > " + actual.getDato() + " → buscar por la DERECHA"));
                actual = actual.getDerecho();
            }
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.NO_ENCONTRADO,
                "Llegamos a un null. El valor " + valor + " NO existe en el árbol."));
        return pasos;
    }

    // =====================================================================
    // 4. Recorridos en profundidad
    // =====================================================================
    public List<PasoAnimacion> recorrerInorden() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                "RECORRIDO INORDEN (Izquierda, Raíz, Derecha):"));
        inorden(raiz, pasos, sb);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "Resultado: " + sb.toString().trim()));
        return pasos;
    }

    private void inorden(Nodo nodo, List<PasoAnimacion> pasos, StringBuilder sb) {
        if (nodo == null) return;
        inorden(nodo.getIzquierdo(), pasos, sb);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Visitando " + nodo.getDato()));
        sb.append(nodo.getDato()).append(" ");
        inorden(nodo.getDerecho(), pasos, sb);
    }

    public List<PasoAnimacion> recorrerPreorden() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                "RECORRIDO PREORDEN (Raíz, Izquierda, Derecha):"));
        preorden(raiz, pasos, sb);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "Resultado: " + sb.toString().trim()));
        return pasos;
    }

    private void preorden(Nodo nodo, List<PasoAnimacion> pasos, StringBuilder sb) {
        if (nodo == null) return;
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Visitando " + nodo.getDato()));
        sb.append(nodo.getDato()).append(" ");
        preorden(nodo.getIzquierdo(), pasos, sb);
        preorden(nodo.getDerecho(), pasos, sb);
    }

    public List<PasoAnimacion> recorrerPostorden() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                "RECORRIDO POSTORDEN (Izquierda, Derecha, Raíz):"));
        postorden(raiz, pasos, sb);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "Resultado: " + sb.toString().trim()));
        return pasos;
    }

    private void postorden(Nodo nodo, List<PasoAnimacion> pasos, StringBuilder sb) {
        if (nodo == null) return;
        postorden(nodo.getIzquierdo(), pasos, sb);
        postorden(nodo.getDerecho(), pasos, sb);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Visitando " + nodo.getDato()));
        sb.append(nodo.getDato()).append(" ");
    }

    // =====================================================================
    // 5. imprimirAmplitud (recorrido por niveles - BFS)
    // =====================================================================
    public List<PasoAnimacion> imprimirAmplitud() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                "RECORRIDO POR NIVELES (Amplitud / BFS):"));
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO, "Árbol vacío."));
            return pasos;
        }
        Queue<Nodo> cola = new LinkedList<>();
        cola.offer(raiz);
        while (!cola.isEmpty()) {
            Nodo n = cola.poll();
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, n,
                    "Visitando " + n.getDato()));
            sb.append(n.getDato()).append(" ");
            if (n.getIzquierdo() != null) cola.offer(n.getIzquierdo());
            if (n.getDerecho() != null) cola.offer(n.getDerecho());
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "Resultado: " + sb.toString().trim()));
        return pasos;
    }

    // =====================================================================
    // 6. obtenerPeso  (cantidad total de nodos)
    // =====================================================================
    public List<PasoAnimacion> obtenerPeso() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        int[] contador = {0};
        contarPeso(raiz, pasos, contador);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "El árbol tiene " + contador[0] + " nodos en total (peso = " + contador[0] + ")."));
        return pasos;
    }

    private void contarPeso(Nodo nodo, List<PasoAnimacion> pasos, int[] contador) {
        if (nodo == null) return;
        contador[0]++;
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Contando nodo " + nodo.getDato() + " (subtotal: " + contador[0] + ")"));
        contarPeso(nodo.getIzquierdo(), pasos, contador);
        contarPeso(nodo.getDerecho(), pasos, contador);
    }

    // =====================================================================
    // 7. obtenerAltura
    // =====================================================================
    public List<PasoAnimacion> obtenerAltura() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        int altura = calcularAltura(raiz, pasos);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "La altura del árbol es: " + altura));
        return pasos;
    }

    private int calcularAltura(Nodo nodo, List<PasoAnimacion> pasos) {
        if (nodo == null) return 0;
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Calculando altura desde " + nodo.getDato()));
        int izq = calcularAltura(nodo.getIzquierdo(), pasos);
        int der = calcularAltura(nodo.getDerecho(), pasos);
        return Math.max(izq, der) + 1;
    }

    // =====================================================================
    // 8. obtenerNivel  (nivel donde está un nodo; raíz = 0)
    // =====================================================================
    public List<PasoAnimacion> obtenerNivel(int valor) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO, "Árbol vacío."));
            return pasos;
        }
        Nodo actual = raiz;
        int nivel = 0;
        while (actual != null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "Visitando " + actual.getDato() + " (nivel " + nivel + ")"));
            if (valor == actual.getDato()) {
                pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, actual,
                        "El nodo " + valor + " está en el nivel " + nivel));
                return pasos;
            }
            if (valor < actual.getDato()) actual = actual.getIzquierdo();
            else actual = actual.getDerecho();
            nivel++;
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.NO_ENCONTRADO,
                "El valor " + valor + " no existe en el árbol."));
        return pasos;
    }

    // =====================================================================
    // 9. contarHojas
    // =====================================================================
    public List<PasoAnimacion> contarHojas() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        int[] cont = {0};
        contarHojasRec(raiz, pasos, cont);
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO,
                "El árbol tiene " + cont[0] + " hoja(s)."));
        return pasos;
    }

    private void contarHojasRec(Nodo nodo, List<PasoAnimacion> pasos, int[] cont) {
        if (nodo == null) return;
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, nodo,
                "Visitando " + nodo.getDato()
                        + (nodo.esHoja() ? "  ✔ ES HOJA" : "  (no es hoja)")));
        if (nodo.esHoja()) cont[0]++;
        contarHojasRec(nodo.getIzquierdo(), pasos, cont);
        contarHojasRec(nodo.getDerecho(), pasos, cont);
    }

    // =====================================================================
    // 10. obtenerNodoMenor  (el más a la izquierda)
    // =====================================================================
    public List<PasoAnimacion> obtenerNodoMenor() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO, "Árbol vacío."));
            return pasos;
        }
        Nodo actual = raiz;
        while (actual.getIzquierdo() != null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "En " + actual.getDato() + " → bajar por la izquierda"));
            actual = actual.getIzquierdo();
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, actual,
                "El nodo MENOR es: " + actual.getDato()));
        return pasos;
    }

    // =====================================================================
    // 11. obtenerNodoMayor  (el más a la derecha)
    // =====================================================================
    public List<PasoAnimacion> obtenerNodoMayor() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.RESULTADO, "Árbol vacío."));
            return pasos;
        }
        Nodo actual = raiz;
        while (actual.getDerecho() != null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "En " + actual.getDato() + " → bajar por la derecha"));
            actual = actual.getDerecho();
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, actual,
                "El nodo MAYOR es: " + actual.getDato()));
        return pasos;
    }

    // =====================================================================
    // 12. eliminar   (3 casos: hoja, 1 hijo, 2 hijos)
    // =====================================================================
    public List<PasoAnimacion> eliminar(int valor) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                    "Árbol vacío. No hay nada que eliminar."));
            return pasos;
        }

        // 1) Localizar el nodo y su padre
        Nodo padre = null;
        Nodo actual = raiz;
        while (actual != null && actual.getDato() != valor) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, actual,
                    "Buscando " + valor + "... estoy en " + actual.getDato()));
            padre = actual;
            if (valor < actual.getDato()) actual = actual.getIzquierdo();
            else actual = actual.getDerecho();
        }

        if (actual == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.NO_ENCONTRADO,
                    "El valor " + valor + " no existe. No se puede eliminar."));
            return pasos;
        }

        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, actual,
                "Encontré el nodo " + valor + ". Tiene " + actual.cantidadHijos() + " hijo(s)."));

        final Nodo aEliminar = actual;
        final Nodo padreFinal = padre;

        // CASO 1: nodo hoja
        if (actual.esHoja()) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                    "CASO 1 - Nodo hoja. Simplemente lo eliminamos."));
            pasos.add(PasoAnimacion.conAccionFin(
                    PasoAnimacion.Tipo.ELIMINAR, aEliminar,
                    "Eliminando " + valor,
                    () -> {
                        if (padreFinal == null) raiz = null;
                        else if (padreFinal.getIzquierdo() == aEliminar) padreFinal.setIzquierdo(null);
                        else padreFinal.setDerecho(null);
                    }));
            return pasos;
        }

        // CASO 2: nodo con UN solo hijo
        if (actual.cantidadHijos() == 1) {
            final Nodo hijo = (actual.getIzquierdo() != null)
                    ? actual.getIzquierdo() : actual.getDerecho();
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                    "CASO 2 - Nodo con 1 hijo. El padre apunta directamente al hijo (" + hijo.getDato() + ")."));
            pasos.add(PasoAnimacion.conAccionFin(
                    PasoAnimacion.Tipo.ELIMINAR, aEliminar,
                    "Eliminando " + valor,
                    () -> {
                        if (padreFinal == null) raiz = hijo;
                        else if (padreFinal.getIzquierdo() == aEliminar) padreFinal.setIzquierdo(hijo);
                        else padreFinal.setDerecho(hijo);
                    }));
            return pasos;
        }

        // CASO 3: nodo con DOS hijos (estrategia: menor del subárbol derecho)
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                "CASO 3 - Nodo con 2 hijos. Buscaremos el MENOR del subárbol DERECHO para reemplazarlo."));

        Nodo padreSuc = actual;
        Nodo sucesor = actual.getDerecho();
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, sucesor,
                "Empezando por el hijo derecho: " + sucesor.getDato()));
        while (sucesor.getIzquierdo() != null) {
            padreSuc = sucesor;
            sucesor = sucesor.getIzquierdo();
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.VISITAR, sucesor,
                    "Bajando por la izquierda → " + sucesor.getDato()));
        }
        pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.ENCONTRADO, sucesor,
                "El menor del subárbol derecho es: " + sucesor.getDato()));

        final int valorSucesor = sucesor.getDato();
        final Nodo sucesorFinal = sucesor;
        final Nodo padreSucFinal = padreSuc;

        pasos.add(PasoAnimacion.conAccionFin(
                PasoAnimacion.Tipo.REEMPLAZAR, aEliminar,
                "Reemplazando " + valor + " con " + valorSucesor,
                () -> aEliminar.setDato(valorSucesor)));

        pasos.add(PasoAnimacion.conAccionFin(
                PasoAnimacion.Tipo.ELIMINAR, sucesorFinal,
                "Eliminando el nodo sucesor original (" + valorSucesor + ")",
                () -> {
                    if (padreSucFinal.getIzquierdo() == sucesorFinal)
                        padreSucFinal.setIzquierdo(sucesorFinal.getDerecho());
                    else
                        padreSucFinal.setDerecho(sucesorFinal.getDerecho());
                }));

        return pasos;
    }

    // =====================================================================
    // 13. borrarArbol  (eliminar TODO el árbol en postorden)
    // =====================================================================
    public List<PasoAnimacion> borrarArbol() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(PasoAnimacion.Tipo.MENSAJE,
                    "El árbol ya estaba vacío."));
            return pasos;
        }
        // En postorden: primero hijos, luego padre. Cada nodo se "marca" como
        // eliminado y al finalizar el paso se desconecta del padre. Al final
        // de todo, raiz queda null.
        borrarRec(raiz, null, pasos);
        pasos.add(PasoAnimacion.conAccionFin(
                PasoAnimacion.Tipo.MENSAJE, null,
                "Árbol borrado completamente.",
                () -> raiz = null));
        return pasos;
    }

    private void borrarRec(Nodo nodo, Nodo padre, List<PasoAnimacion> pasos) {
        if (nodo == null) return;
        borrarRec(nodo.getIzquierdo(), nodo, pasos);
        borrarRec(nodo.getDerecho(), nodo, pasos);
        final Nodo nodoF = nodo;
        final Nodo padreF = padre;
        pasos.add(PasoAnimacion.conAccionFin(
                PasoAnimacion.Tipo.ELIMINAR, nodo,
                "Eliminando " + nodo.getDato(),
                () -> {
                    if (padreF != null) {
                        if (padreF.getIzquierdo() == nodoF) padreF.setIzquierdo(null);
                        else if (padreF.getDerecho() == nodoF) padreF.setDerecho(null);
                    }
                }));
    }
}
