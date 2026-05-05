import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Panel donde se dibuja el árbol binario de búsqueda.
 *
 * Es responsable de:
 *   1. Calcular automáticamente la posición (x, y) de cada nodo
 *      en pantalla cuando el árbol cambia.
 *   2. Animar suavemente el desplazamiento de los nodos cuando
 *      se reorganiza el árbol (por inserciones o eliminaciones).
 *   3. Reproducir paso a paso una lista de PasoAnimacion (resaltando
 *      el nodo correspondiente y reportando el mensaje al log).
 *      - Ejecuta accionInicio al ENTRAR a un paso (ej: conectar un nuevo nodo)
 *      - Ejecuta accionFin al SALIR de un paso (ej: desconectar un nodo eliminado)
 *   4. Permite control de velocidad y avance manual paso a paso.
 */
public class PanelArbol extends JPanel {

    // ----- Constantes de dibujo -----
    private static final int RADIO_NODO = 24;
    private static final int SPACING_X = 60;
    private static final int NIVEL_ALTURA = 90;
    private static final int MARGEN = 50;
    private static final int FPS = 60;

    // ----- Colores -----
    private static final Color COLOR_FONDO          = new Color(0xFAFAFA);
    private static final Color COLOR_NODO           = new Color(0x3498DB);
    private static final Color COLOR_NODO_BORDE     = new Color(0x21618C);
    private static final Color COLOR_VISITADO       = new Color(0xF39C12);
    private static final Color COLOR_ENCONTRADO     = new Color(0x27AE60);
    private static final Color COLOR_INSERTADO      = new Color(0x1ABC9C);
    private static final Color COLOR_ELIMINADO      = new Color(0xE74C3C);
    private static final Color COLOR_REEMPLAZAR     = new Color(0x9B59B6);
    private static final Color COLOR_ARISTA         = new Color(0x566573);
    private static final Color COLOR_TEXTO          = Color.WHITE;

    // ----- Modelo -----
    private final ArbolBinarioBusqueda arbol;

    // ----- Animación -----
    private final List<PasoAnimacion> pasos = new ArrayList<>();
    private int indicePaso = -1;
    private boolean reproduciendo = false;
    private int velocidadMs = 800;
    private long tiempoInicioPaso = 0;
    private Nodo nodoResaltado = null;
    private Color colorResaltado = null;

    private final Timer timerRender;
    private Consumer<String> logger;
    private Runnable onAnimacionTerminada;

    public PanelArbol(ArbolBinarioBusqueda arbol) {
        this.arbol = arbol;
        setBackground(COLOR_FONDO);

        timerRender = new Timer(1000 / FPS, e -> {
            interpolarPosiciones();
            avanzarSiCorresponde();
            repaint();
        });
        timerRender.start();
    }

    // ====================================================================
    // CALCULO AUTOMÁTICO DE POSICIONES (basado en recorrido inorden)
    // ====================================================================
    public void recalcularPosiciones() {
        int[] index = {0};
        asignarIndicesInorden(arbol.getRaiz(), index);
        int totalNodos = index[0];

        int altura = calcularAltura(arbol.getRaiz());
        int ancho = Math.max(getWidth(), MARGEN * 2 + Math.max(1, totalNodos) * SPACING_X);
        int alto = Math.max(MARGEN * 2 + Math.max(1, altura) * NIVEL_ALTURA, 300);
        setPreferredSize(new Dimension(ancho, alto));

        asignarPosiciones(arbol.getRaiz(), 0);
        revalidate();
    }

    private void asignarIndicesInorden(Nodo nodo, int[] index) {
        if (nodo == null) return;
        asignarIndicesInorden(nodo.getIzquierdo(), index);
        nodo.targetX = index[0]++;  // se sobrescribe enseguida en asignarPosiciones
        asignarIndicesInorden(nodo.getDerecho(), index);
    }

    private void asignarPosiciones(Nodo nodo, int profundidad) {
        if (nodo == null) return;
        int idx = (int) nodo.targetX;
        nodo.targetX = MARGEN + idx * SPACING_X + RADIO_NODO;
        nodo.targetY = MARGEN + profundidad * NIVEL_ALTURA + RADIO_NODO;

        // Si el nodo nunca tuvo posición, aparece en su sitio destino directamente
        if (nodo.x == 0 && nodo.y == 0) {
            nodo.x = nodo.targetX;
            nodo.y = nodo.targetY;
        }

        asignarPosiciones(nodo.getIzquierdo(), profundidad + 1);
        asignarPosiciones(nodo.getDerecho(), profundidad + 1);
    }

    private int calcularAltura(Nodo nodo) {
        if (nodo == null) return 0;
        return 1 + Math.max(calcularAltura(nodo.getIzquierdo()),
                            calcularAltura(nodo.getDerecho()));
    }

    /** Mueve cada nodo suavemente hacia su posición destino (interpolación). */
    private void interpolarPosiciones() {
        interpolarRec(arbol.getRaiz());
    }

    private void interpolarRec(Nodo nodo) {
        if (nodo == null) return;
        double dx = nodo.targetX - nodo.x;
        double dy = nodo.targetY - nodo.y;
        nodo.x += dx * 0.18;
        nodo.y += dy * 0.18;
        if (Math.abs(dx) < 0.5) nodo.x = nodo.targetX;
        if (Math.abs(dy) < 0.5) nodo.y = nodo.targetY;
        interpolarRec(nodo.getIzquierdo());
        interpolarRec(nodo.getDerecho());
    }

    // ====================================================================
    // CONTROL DE LA ANIMACIÓN
    // ====================================================================
    public void setLogger(Consumer<String> logger) { this.logger = logger; }
    public void setOnAnimacionTerminada(Runnable r) { this.onAnimacionTerminada = r; }
    public void setVelocidad(int ms) { this.velocidadMs = ms; }
    public boolean estaReproduciendo() { return reproduciendo && indicePaso < pasos.size(); }

    /** Carga una nueva lista de pasos y comienza la reproducción. */
    public void reproducirPasos(List<PasoAnimacion> nuevosPasos) {
        // Por seguridad, ejecutar el accionFin pendiente del último paso anterior
        // (en caso de que se haya quedado a medias).
        finalizarPasoActualSinAvanzar();

        this.pasos.clear();
        this.pasos.addAll(nuevosPasos);
        this.indicePaso = -1;
        this.nodoResaltado = null;
        this.reproduciendo = true;
        recalcularPosiciones();
        ejecutarPaso(0);
    }

    public void pausar() { reproduciendo = false; }

    public void reanudar() {
        if (indicePaso < pasos.size() - 1) {
            reproduciendo = true;
            tiempoInicioPaso = System.currentTimeMillis();
        }
    }

    /** Avanza UN paso manualmente (cuando está pausado). */
    public void siguientePaso() {
        if (indicePaso < pasos.size() - 1) {
            // Ejecutar accionFin del paso actual antes de avanzar
            finalizarPasoActualSinAvanzar();
            ejecutarPaso(indicePaso + 1);
        }
    }

    private void finalizarPasoActualSinAvanzar() {
        if (indicePaso >= 0 && indicePaso < pasos.size()) {
            PasoAnimacion p = pasos.get(indicePaso);
            if (p.accionFin != null) {
                p.accionFin.run();
                recalcularPosiciones();
            }
        }
    }

    private void avanzarSiCorresponde() {
        if (!reproduciendo) return;

        long ahora = System.currentTimeMillis();
        if (ahora - tiempoInicioPaso < velocidadMs) return;

        // Tiempo del paso actual cumplido. Ejecutar su accionFin.
        if (indicePaso >= 0 && indicePaso < pasos.size()) {
            PasoAnimacion p = pasos.get(indicePaso);
            if (p.accionFin != null) {
                p.accionFin.run();
                recalcularPosiciones();
            }
        }

        // ¿Hay siguiente paso?
        if (indicePaso >= pasos.size() - 1) {
            reproduciendo = false;
            nodoResaltado = null;
            if (onAnimacionTerminada != null) onAnimacionTerminada.run();
            return;
        }

        ejecutarPaso(indicePaso + 1);
    }

    private void ejecutarPaso(int idx) {
        indicePaso = idx;
        tiempoInicioPaso = System.currentTimeMillis();
        if (idx < 0 || idx >= pasos.size()) return;
        PasoAnimacion p = pasos.get(idx);

        // Ejecutar accionInicio (típicamente: conectar nodo nuevo)
        if (p.accionInicio != null) {
            p.accionInicio.run();
            recalcularPosiciones();
        }

        // Asignar resaltado según el tipo
        switch (p.tipo) {
            case VISITAR:
            case COMPARAR:
                nodoResaltado = p.nodo; colorResaltado = COLOR_VISITADO; break;
            case ENCONTRADO:
                nodoResaltado = p.nodo; colorResaltado = COLOR_ENCONTRADO; break;
            case INSERTAR:
                nodoResaltado = p.nodo; colorResaltado = COLOR_INSERTADO; break;
            case ELIMINAR:
                nodoResaltado = p.nodo; colorResaltado = COLOR_ELIMINADO; break;
            case REEMPLAZAR:
                nodoResaltado = p.nodo; colorResaltado = COLOR_REEMPLAZAR; break;
            case NO_ENCONTRADO:
                nodoResaltado = null; break;
            case RESULTADO:
            case MENSAJE:
                /* no cambiar resaltado: solo log */ break;
        }

        if (logger != null && p.mensaje != null) logger.accept(p.mensaje);
    }

    // ====================================================================
    // DIBUJO
    // ====================================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (arbol.getRaiz() == null && nodoResaltado == null) {
            dibujarMensajeVacio(g2);
            g2.dispose();
            return;
        }

        // Dibujar primero todas las aristas (líneas) para que queden DEBAJO de los círculos
        dibujarAristas(g2, arbol.getRaiz());
        dibujarNodos(g2, arbol.getRaiz());

        // Si hay un nodo resaltado pero ya no está en el árbol (raro tras eliminación
        // por timing), dibujarlo igualmente para no perderlo de vista.
        if (nodoResaltado != null && !contieneNodo(arbol.getRaiz(), nodoResaltado)) {
            dibujarNodo(g2, nodoResaltado);
        }

        g2.dispose();
    }

    private boolean contieneNodo(Nodo raiz, Nodo objetivo) {
        if (raiz == null) return false;
        if (raiz == objetivo) return true;
        return contieneNodo(raiz.getIzquierdo(), objetivo)
            || contieneNodo(raiz.getDerecho(), objetivo);
    }

    private void dibujarMensajeVacio(Graphics2D g2) {
        g2.setColor(new Color(0x999999));
        g2.setFont(new Font("SansSerif", Font.ITALIC, 18));
        String msg = "El árbol está vacío. Inserta un valor para comenzar.";
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(msg)) / 2;
        int y = getHeight() / 2;
        g2.drawString(msg, x, y);
    }

    private void dibujarAristas(Graphics2D g2, Nodo n) {
        if (n == null) return;
        g2.setColor(COLOR_ARISTA);
        g2.setStroke(new BasicStroke(2f));
        if (n.getIzquierdo() != null) {
            g2.draw(new Line2D.Double(n.x, n.y, n.getIzquierdo().x, n.getIzquierdo().y));
            dibujarAristas(g2, n.getIzquierdo());
        }
        if (n.getDerecho() != null) {
            g2.draw(new Line2D.Double(n.x, n.y, n.getDerecho().x, n.getDerecho().y));
            dibujarAristas(g2, n.getDerecho());
        }
    }

    private void dibujarNodos(Graphics2D g2, Nodo n) {
        if (n == null) return;
        dibujarNodos(g2, n.getIzquierdo());
        dibujarNodos(g2, n.getDerecho());
        dibujarNodo(g2, n);
    }

    private void dibujarNodo(Graphics2D g2, Nodo n) {
        boolean resaltado = (n == nodoResaltado);

        // Aureola si está resaltado
        if (resaltado && colorResaltado != null) {
            g2.setColor(new Color(colorResaltado.getRed(),
                                   colorResaltado.getGreen(),
                                   colorResaltado.getBlue(), 70));
            int r = RADIO_NODO + 10;
            g2.fill(new Ellipse2D.Double(n.x - r, n.y - r, r * 2, r * 2));
        }

        // Círculo
        Color fondo = (resaltado && colorResaltado != null) ? colorResaltado : COLOR_NODO;
        g2.setColor(fondo);
        g2.fill(new Ellipse2D.Double(n.x - RADIO_NODO, n.y - RADIO_NODO,
                                     RADIO_NODO * 2, RADIO_NODO * 2));

        // Borde
        g2.setColor(COLOR_NODO_BORDE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(n.x - RADIO_NODO, n.y - RADIO_NODO,
                                     RADIO_NODO * 2, RADIO_NODO * 2));

        // Texto (el dato)
        g2.setColor(COLOR_TEXTO);
        Font f = new Font("SansSerif", Font.BOLD, 14);
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        String txt = String.valueOf(n.getDato());
        int tw = fm.stringWidth(txt);
        int th = fm.getAscent();
        g2.drawString(txt, (int) (n.x - tw / 2.0), (int) (n.y + th / 2.0 - 2));
    }
}
