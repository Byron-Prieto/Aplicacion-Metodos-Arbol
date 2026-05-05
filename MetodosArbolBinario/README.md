# Árbol Binario de Búsqueda — Visualizador Interactivo

Aplicación Java Swing que muestra de forma **animada paso a paso** todos los métodos de un Árbol Binario de Búsqueda (ABB), basada en las diapositivas de la materia.

![Tema: ABB](https://img.shields.io/badge/Tema-Árbol%20Binario%20de%20Búsqueda-blue)
![Lenguaje: Java](https://img.shields.io/badge/Lenguaje-Java%2011%2B-orange)
![GUI: Swing](https://img.shields.io/badge/GUI-Swing-green)

---

## ✨ Características

- Visualización gráfica del árbol que se reorganiza automáticamente cuando insertas o eliminas nodos.
- **Animación paso a paso** de cada operación con resaltado de colores.
- Control de velocidad de la animación (slider).
- Botones para **pausar, reanudar y avanzar manualmente** paso a paso.
- Log detallado de cada operación con marca de tiempo.
- Leyenda visual de colores.

## 📋 Métodos implementados (los 13 de la diapositiva)

| # | Método | Descripción |
|---|--------|-------------|
| 1 | `estaVacio()` | Indica si el árbol no tiene nodos |
| 2 | `agregar(valor)` | Inserta un nuevo valor (sin duplicados) |
| 3 | `existe(valor)` | Busca si un valor existe en el árbol |
| 4 | `recorrerInorden()` | Recorrido IZQ-RAÍZ-DER (resultado ordenado) |
| 5 | `recorrerPreorden()` | Recorrido RAÍZ-IZQ-DER |
| 6 | `recorrerPostorden()` | Recorrido IZQ-DER-RAÍZ |
| 7 | `imprimirAmplitud()` | Recorrido por niveles (BFS) |
| 8 | `obtenerPeso()` | Cantidad total de nodos |
| 9 | `obtenerAltura()` | Altura del árbol |
| 10 | `obtenerNivel(valor)` | Nivel de un nodo (raíz = 0) |
| 11 | `contarHojas()` | Cantidad de nodos hoja |
| 12 | `obtenerNodoMenor()` | Nodo más pequeño (extremo izq) |
| 13 | `obtenerNodoMayor()` | Nodo más grande (extremo der) |
| 14 | `eliminar(valor)` | Elimina un nodo (3 casos: hoja, 1 hijo, 2 hijos) |
| 15 | `borrarArbol()` | Vacía el árbol completo |

## 🎨 Leyenda de colores

| Color | Significado |
|-------|-------------|
| 🔵 Azul | Nodo normal |
| 🟠 Naranja | Nodo siendo visitado |
| 🟢 Verde | Nodo encontrado |
| 🟦 Turquesa | Nodo recién insertado |
| 🔴 Rojo | Nodo siendo eliminado |
| 🟣 Morado | Nodo que está siendo reemplazado (caso 3 de eliminación) |

---

## 🚀 Cómo compilar y ejecutar

### Opción A — Línea de comandos

Necesitas tener instalado el **JDK 11 o superior** (`javac` debe estar disponible).

```bash
# Posiciónate en la carpeta raíz del proyecto
cd ProyectoABB

# Compilar todos los .java a la carpeta build/
mkdir -p build
javac -d build src/*.java

# Ejecutar
java -cp build Main
```

En Windows (cmd):
```cmd
cd ProyectoABB
mkdir build
javac -d build src\*.java
java -cp build Main
```

### Opción B — NetBeans

1. File → New Project → Java with Ant → Java Application.
2. Borra la clase `Main` que crea por defecto.
3. Copia los 6 archivos `.java` de la carpeta `src/` al `Source Packages > <default package>` del proyecto.
4. Click derecho en `Main.java` → Run File (o pulsa F6).

### Opción C — IntelliJ IDEA

1. New Project → Java → Sin frameworks.
2. Marca la carpeta `src/` como **Sources Root**.
3. Copia los 6 archivos `.java` dentro de `src/`.
4. Click derecho en `Main` → Run 'Main.main()'.

### Opción D — Eclipse

1. File → New → Java Project.
2. Click derecho en el proyecto → Properties → Java Build Path → Source.
3. Marca `src/` como folder de fuentes.
4. Copia los 6 archivos al `src/`.
5. Click derecho en `Main.java` → Run As → Java Application.

---

## 📂 Estructura del proyecto

```
ProyectoABB/
├── README.md                 (este archivo)
└── src/
    ├── Main.java                  (punto de entrada)
    ├── Nodo.java                  (clase Nodo con dato e hijos)
    ├── ArbolBinarioBusqueda.java  (toda la lógica del ABB)
    ├── PasoAnimacion.java         (un paso individual de la animación)
    ├── PanelArbol.java            (panel que dibuja y anima el árbol)
    └── VentanaPrincipal.java      (ventana principal con controles)
```

## 💡 Cómo probarla

1. Lanza la aplicación.
2. En el campo **"Valor"** escribe un número y pulsa **Agregar**. Repite con varios valores.
3. **Sugerencia:** prueba insertando estos números en orden para tener un árbol balanceado:
   - `50, 30, 70, 20, 40, 60, 80`
4. Después prueba los recorridos (Inorden, Preorden, Postorden, Por Niveles) — verás cómo cada nodo se ilumina cuando es visitado.
5. Prueba **Eliminar** con un valor que sea hoja (ej: `20`), uno con un solo hijo, y uno con dos hijos (ej: `30` o `70` después del paso 3) para ver los 3 casos.
6. Usa el **slider de velocidad** y los botones **Pausar / Siguiente paso** para revisar la animación con detenimiento.

## 🧠 Notas técnicas

- La animación usa un `javax.swing.Timer` a 60 FPS que **interpola** las posiciones de los nodos cuando el árbol se reorganiza, dando la sensación de movimiento suave.
- Cada paso de la animación puede llevar un **callback** (`accionInicio` o `accionFin`) que modifica el árbol exactamente en el momento correcto, para que la animación refleje fielmente lo que está pasando.
- El layout del árbol se calcula automáticamente con un recorrido inorden (índice horizontal) más la profundidad (índice vertical), garantizando que nunca haya nodos superpuestos.

## 📝 Requisitos

- JDK 11 o superior (probado mentalmente para JDK 11, 17 y 21).
- No requiere ninguna librería externa.

## 👨‍🎓 Para tu profesor

El código está organizado siguiendo el modelo conceptual de las diapositivas:
- La clase `Nodo` corresponde a la "Composición de un árbol" (sección 3 de la diapositiva).
- La clase `ArbolBinarioBusqueda` implementa todos los métodos de la sección 7 ("Métodos del ABB").
- Los recorridos siguen exactamente las definiciones de la sección 5 ("Recorridos en árboles binarios").
