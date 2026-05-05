import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Ventana principal de la aplicación.
 * Contiene:
 *   - Panel superior: input + botones de operaciones
 *   - Panel central izquierdo: PanelArbol (con scroll)
 *   - Panel central derecho: log de operaciones + control de animación
 */
public class VentanaPrincipal extends JFrame {

    private final ArbolBinarioBusqueda arbol = new ArbolBinarioBusqueda();
    private final PanelArbol panelArbol = new PanelArbol(arbol);

    private final JTextField campoValor = new JTextField(8);
    private final JTextArea areaLog = new JTextArea();
    private final JLabel lblPasoActual = new JLabel(" ");
    private final JSlider sliderVelocidad = new JSlider(100, 2000, 800);

    // Botones que se deshabilitan durante la animación
    private final java.util.List<JButton> botonesOperacion = new java.util.ArrayList<>();

    public VentanaPrincipal() {
        super("Árbol Binario de Búsqueda — Visualizador Interactivo");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(crearPanelCentral(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        panelArbol.setLogger(this::log);
        panelArbol.setOnAnimacionTerminada(this::onAnimacionTerminada);

        log("Bienvenido. Inserta valores con el botón 'Agregar' para comenzar.");
        log("Tip: prueba insertando 50, 30, 70, 20, 40, 60, 80 para tener un árbol balanceado.");
    }

    // ====================================================================
    // PANEL SUPERIOR (input + botones agrupados por categoría)
    // ====================================================================
    private JPanel crearPanelSuperior() {
        JPanel cont = new JPanel();
        cont.setLayout(new BoxLayout(cont, BoxLayout.Y_AXIS));
        cont.setBorder(new EmptyBorder(8, 10, 0, 10));

        // --- Fila 1: input
        JPanel filaInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filaInput.add(new JLabel("Valor (entero):"));
        filaInput.add(campoValor);
        campoValor.setFont(campoValor.getFont().deriveFont(14f));
        filaInput.add(crearBoton("Agregar", e -> accionAgregar(), new Color(0x1ABC9C)));
        filaInput.add(crearBoton("Eliminar", e -> accionEliminar(), new Color(0xE74C3C)));
        filaInput.add(crearBoton("Existe", e -> accionExiste(), new Color(0x3498DB)));
        filaInput.add(crearBoton("Obtener Nivel", e -> accionObtenerNivel(), new Color(0x3498DB)));
        cont.add(filaInput);

        // --- Fila 2: recorridos
        JPanel filaRec = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filaRec.setBorder(new TitledBorder("Recorridos"));
        filaRec.add(crearBoton("Inorden",  e -> reproducir(arbol.recorrerInorden()),  new Color(0x2980B9)));
        filaRec.add(crearBoton("Preorden", e -> reproducir(arbol.recorrerPreorden()), new Color(0x2980B9)));
        filaRec.add(crearBoton("Postorden",e -> reproducir(arbol.recorrerPostorden()),new Color(0x2980B9)));
        filaRec.add(crearBoton("Por Niveles (Amplitud)", e -> reproducir(arbol.imprimirAmplitud()), new Color(0x2980B9)));
        cont.add(filaRec);

        // --- Fila 3: consultas
        JPanel filaCons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filaCons.setBorder(new TitledBorder("Consultas / Estadísticas"));
        filaCons.add(crearBoton("¿Está vacío?",  e -> accionEstaVacio(), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Obtener Peso",  e -> reproducir(arbol.obtenerPeso()), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Obtener Altura",e -> reproducir(arbol.obtenerAltura()), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Contar Hojas",  e -> reproducir(arbol.contarHojas()), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Nodo Menor",    e -> reproducir(arbol.obtenerNodoMenor()), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Nodo Mayor",    e -> reproducir(arbol.obtenerNodoMayor()), new Color(0x7F8C8D)));
        filaCons.add(crearBoton("Borrar Árbol",  e -> accionBorrarArbol(), new Color(0xC0392B)));
        cont.add(filaCons);

        return cont;
    }

    private JButton crearBoton(String texto, java.awt.event.ActionListener al, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                new EmptyBorder(6, 12, 6, 12)));
        b.addActionListener(al);
        botonesOperacion.add(b);
        return b;
    }

    // ====================================================================
    // PANEL CENTRAL (árbol + log)
    // ====================================================================
    private JComponent crearPanelCentral() {
        JScrollPane scrollArbol = new JScrollPane(panelArbol);
        scrollArbol.setBorder(BorderFactory.createTitledBorder("Visualización del Árbol"));
        scrollArbol.getVerticalScrollBar().setUnitIncrement(16);
        scrollArbol.getHorizontalScrollBar().setUnitIncrement(16);

        // Panel derecho con log y controles de animación
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Registro de operaciones (paso a paso)"));

        JPanel ctrlAnim = crearPanelControlAnimacion();

        JPanel derecha = new JPanel(new BorderLayout(0, 8));
        derecha.add(scrollLog, BorderLayout.CENTER);
        derecha.add(ctrlAnim, BorderLayout.SOUTH);
        derecha.setPreferredSize(new Dimension(380, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollArbol, derecha);
        split.setResizeWeight(0.72);
        split.setContinuousLayout(true);
        return split;
    }

    private JPanel crearPanelControlAnimacion() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Control de Animación"));

        // Velocidad
        JPanel vel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        vel.add(new JLabel("Velocidad:"));
        sliderVelocidad.setInverted(true); // izq = lento, der = rápido (visual más intuitivo)
        sliderVelocidad.setPreferredSize(new Dimension(180, 30));
        sliderVelocidad.addChangeListener(e -> panelArbol.setVelocidad(sliderVelocidad.getValue()));
        vel.add(sliderVelocidad);
        JLabel hint = new JLabel("(lento ← → rápido)");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 10f));
        vel.add(hint);
        p.add(vel);

        // Botones pausar / siguiente / limpiar log
        JPanel bots = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPausar = new JButton("Pausar");
        JButton btnReanudar = new JButton("Reanudar");
        JButton btnPaso = new JButton("Siguiente paso ►");
        JButton btnLimpiar = new JButton("Limpiar log");

        btnPausar.addActionListener(e -> panelArbol.pausar());
        btnReanudar.addActionListener(e -> panelArbol.reanudar());
        btnPaso.addActionListener(e -> { panelArbol.pausar(); panelArbol.siguientePaso(); });
        btnLimpiar.addActionListener(e -> areaLog.setText(""));

        bots.add(btnPausar);
        bots.add(btnReanudar);
        bots.add(btnPaso);
        bots.add(btnLimpiar);
        p.add(bots);

        // Leyenda de colores
        p.add(crearLeyenda());

        return p;
    }

    private JPanel crearLeyenda() {
        JPanel l = new JPanel(new GridLayout(0, 2, 4, 2));
        l.setBorder(new TitledBorder("Leyenda"));
        l.add(itemLeyenda("Normal",       new Color(0x3498DB)));
        l.add(itemLeyenda("Visitado",     new Color(0xF39C12)));
        l.add(itemLeyenda("Encontrado",   new Color(0x27AE60)));
        l.add(itemLeyenda("Insertado",    new Color(0x1ABC9C)));
        l.add(itemLeyenda("Eliminado",    new Color(0xE74C3C)));
        l.add(itemLeyenda("Reemplazo",    new Color(0x9B59B6)));
        return l;
    }

    private JPanel itemLeyenda(String texto, Color c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JPanel cuadro = new JPanel();
        cuadro.setBackground(c);
        cuadro.setPreferredSize(new Dimension(16, 16));
        cuadro.setBorder(BorderFactory.createLineBorder(c.darker()));
        p.add(cuadro);
        p.add(new JLabel(texto));
        return p;
    }

    // ====================================================================
    // PANEL INFERIOR (estado / mensaje del paso actual)
    // ====================================================================
    private JComponent crearPanelInferior() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(2, 10, 6, 10));
        lblPasoActual.setFont(lblPasoActual.getFont().deriveFont(Font.BOLD, 13f));
        lblPasoActual.setForeground(new Color(0x2C3E50));
        p.add(lblPasoActual, BorderLayout.CENTER);
        return p;
    }

    // ====================================================================
    // ACCIONES
    // ====================================================================
    private Integer leerValor() {
        try {
            int v = Integer.parseInt(campoValor.getText().trim());
            return v;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Por favor ingresa un número entero válido.",
                    "Valor inválido", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void accionAgregar() {
        Integer v = leerValor();
        if (v == null) return;
        log("\n>> AGREGAR(" + v + ")");
        reproducir(arbol.agregar(v));
        campoValor.setText("");
        campoValor.requestFocus();
    }

    private void accionEliminar() {
        Integer v = leerValor();
        if (v == null) return;
        log("\n>> ELIMINAR(" + v + ")");
        reproducir(arbol.eliminar(v));
    }

    private void accionExiste() {
        Integer v = leerValor();
        if (v == null) return;
        log("\n>> EXISTE(" + v + ")");
        reproducir(arbol.existe(v));
    }

    private void accionObtenerNivel() {
        Integer v = leerValor();
        if (v == null) return;
        log("\n>> OBTENER_NIVEL(" + v + ")");
        reproducir(arbol.obtenerNivel(v));
    }

    private void accionEstaVacio() {
        boolean v = arbol.estaVacio();
        log("\n>> ESTA_VACIO()  =>  " + (v ? "SÍ, el árbol está vacío." : "NO, el árbol tiene nodos."));
        lblPasoActual.setText(v ? "El árbol está vacío." : "El árbol NO está vacío.");
    }

    private void accionBorrarArbol() {
        int op = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de borrar TODO el árbol?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) return;
        log("\n>> BORRAR_ARBOL()");
        reproducir(arbol.borrarArbol());
    }

    // ====================================================================
    // REPRODUCCION DE ANIMACION
    // ====================================================================
    private void reproducir(List<PasoAnimacion> pasos) {
        // Deshabilitar botones para evitar que se mezclen animaciones
        setBotonesHabilitados(false);
        panelArbol.reproducirPasos(pasos);
    }

    private void onAnimacionTerminada() {
        setBotonesHabilitados(true);
    }

    private void setBotonesHabilitados(boolean b) {
        for (JButton boton : botonesOperacion) boton.setEnabled(b);
    }

    // ====================================================================
    // UTILIDADES DE LOG
    // ====================================================================
    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            String hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
            areaLog.append("[" + hora + "] " + msg + "\n");
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
            lblPasoActual.setText(msg);
        });
    }
}
