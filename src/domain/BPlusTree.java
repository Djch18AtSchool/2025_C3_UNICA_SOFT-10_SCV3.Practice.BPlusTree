package domain;

import java.util.Collections;

/**
 * La clase principal del Árbol B+.
 * Contiene la raíz y el orden (m).
 * Expone la interfaz pública para insertar, buscar, eliminar y recorrer.
 */
public class BPlusTree<K extends Comparable<K>, V> {

    // --- Atributos Requeridos ---

    /**
     * El nodo raíz del árbol.
     * Puede ser una hoja (árbol vacío o con pocos elementos) o un nodo interno.
     */
    private Node<K, V> raiz;

    /**
     * El orden (m) del árbol.
     * Cada nodo puede tener como máximo 'm-1' claves y 'm' hijos.
     * (La especificación "m/2 a m hijos" es la estándar).
     */
    private final int orden; // 'm'

    // --- Constructor ---

    /**
     * Crea un nuevo Árbol B+ vacío.
     * @param orden El orden (m) del árbol.
     */
    public BPlusTree(int orden) {
        if (orden < 3) {
            // El orden debe ser al menos 3 para que las divisiones y fusiones funcionen
            throw new IllegalArgumentException("El orden (m) debe ser al menos 3.");
        }
        this.orden = orden;
        // Un árbol nuevo comienza con un solo nodo hoja como raíz
        this.raiz = new Node<>(true);
        this.raiz.padre = null;
    }

    // --- Métodos de la Interfaz Pública ---

    /**
     * Inserta un nuevo par clave-valor en el árbol.
     * @param key La clave a insertar.
     * @param value El valor asociado a la clave.
     */
    public void insertar(K key, V value) {
        // Llamar al método de inserción recursivo en la raíz
        Node.SplitResult<K, V> splitResult = raiz.insertarClave(key, value, this.orden);

        // Comprobar si la raíz se dividió
        if (splitResult != null) {
            // La raíz se dividió, hay que crear una nueva raíz
            Node<K, V> newRoot = new Node<>(false); // La nueva raíz es un nodo interno
            newRoot.listaClaves.add(splitResult.key);
            newRoot.listaHijos.add(this.raiz); // El hijo izquierdo es la raíz antigua
            newRoot.listaHijos.add(splitResult.newNode); // El hijo derecho es el nuevo hermano

            // Actualizar los punteros del padre
            this.raiz.padre = newRoot;
            splitResult.newNode.padre = newRoot;
            
            // Reemplazar la raíz del árbol
            this.raiz = newRoot;
        }
    }

    /**
     * Busca un valor basado en su clave.
     * @param key La clave a buscar.
     * @return El valor asociado si se encuentra, o null si no se encuentra.
     */
    public V buscar(K key) {
        if (key == null) {
            return null;
        }
        // La búsqueda comienza en la raíz
        return this.raiz.buscar(key);
    }

    /**
     * Elimina un par clave-valor basado en la clave.
     * @param key La clave a eliminar.
     */
    public void eliminar(K key) {
        if (key == null) {
            return;
        }
        
        // 1. Encontrar la hoja donde está la clave
        Node<K, V> leafNode = this.raiz.findLeafNode(key);
        
        // 2. Llamar a la eliminación recursiva (que maneja la actualización del padre)
        this.raiz.eliminar(key, this.orden);

        // 3. Comprobar el subflujo (underflow) en la hoja
        // (La lógica de handleUnderflow es compleja y se propaga hacia arriba)
        leafNode.handleUnderflow(this.orden);

        // 4. Manejar el caso de una raíz vacía después de la fusión
        if (!this.raiz.esHoja && this.raiz.listaClaves.isEmpty()) {
            // Si la raíz es interna y se quedó sin claves (después de una fusión de sus hijos),
            // el único hijo restante se convierte en la nueva raíz.
            this.raiz = this.raiz.listaHijos.getFirst();
            this.raiz.padre = null; // Es la nueva raíz
        }
    }

    /**
     * Realiza una búsqueda de rango.
     * Encuentra la clave 'key' (o la siguiente más cercana) y luego
     * imprime los siguientes 'n' elementos en orden.
     *
     * @param key La clave desde la cual comenzar el recorrido.
     * @param n La cantidad de elementos a imprimir.
     */
    public void recorrer(K key, int n) {
        System.out.println("--- Recorriendo " + n + " elementos desde la clave " + key + " ---");
        
        // 1. Encontrar el nodo hoja donde debería estar la clave
        Node<K, V> startNode = this.raiz.findLeafNode(key);
        
        // 2. Encontrar el índice exacto para comenzar en esa hoja
        int startIndex = Collections.binarySearch(startNode.listaClaves, key);
        if (startIndex < 0) {
            // La clave no existe, comenzamos en el "punto de inserción"
            // (el primer elemento mayor que la clave)
            startIndex = -(startIndex + 1);
        }
        
        // 3. Iterar n veces, saltando de hoja en hoja
        int count = 0;
        Node<K, V> currentNode = startNode;
        int currentIndex = startIndex;

        while (count < n && currentNode != null) {
            
            // Recorrer los elementos en el nodo actual
            while (currentIndex < currentNode.listaClaves.size() && count < n) {
                K currentKey = currentNode.listaClaves.get(currentIndex);
                V currentValue = currentNode.listaValores.get(currentIndex);
                System.out.println("  -> Clave: " + currentKey + ", Valor: " + currentValue);
                
                currentIndex++;
                count++;
            }
            
            // Si terminamos el nodo actual, pasar al siguiente
            if (currentIndex == currentNode.listaClaves.size()) {
                currentNode = currentNode.siguienteHoja;
                currentIndex = 0; // Empezar desde el inicio del siguiente nodo
            }
        }
        
        if (count == 0) {
            System.out.println("No se encontraron elementos a partir de esa clave.");
        }
        System.out.println("--- Fin del recorrido ---");
    }

    /**
     * (Método de Ayuda para Depuración)
     * Imprime el árbol (para visualización simple).
     */
    public void imprimirArbol() {
        System.out.println("--- Estructura del Árbol B+ (Orden " + orden + ") ---");
        if (raiz == null || raiz.listaClaves.isEmpty()) {
            System.out.println("(Árbol vacío)");
            return;
        }
        imprimirNodo(raiz, "", true);
        System.out.println("----------------------------------------");
    }

    private void imprimirNodo(Node<K, V> node, String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "└── " : "├── ") + (node.esHoja ? "[HOJA] " : "[INT] ") + node.listaClaves);

        if (!node.esHoja) {
            for (int i = 0; i < node.listaHijos.size() - 1; i++) {
                imprimirNodo(node.listaHijos.get(i), prefix + (isTail ? "    " : "│   "), false);
            }
            if (!node.listaHijos.isEmpty()) {
                imprimirNodo(node.listaHijos.getLast(), prefix + (isTail ? "    " : "│   "), true);
            }
        }
    }
}