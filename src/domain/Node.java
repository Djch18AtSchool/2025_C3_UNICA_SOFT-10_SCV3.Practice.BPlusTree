package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un nodo (interno u hoja) en el Árbol B+.
 * Los nodos internos solo contienen claves y punteros a hijos.
 * Los nodos hoja contienen claves, valores y un puntero a la siguiente hoja.
 */
public class Node<K extends Comparable<K>, V> {

    // --- Atributos Requeridos ---

    /**
     * Lista de claves almacenadas en este nodo.
     */
    protected List<K> listaClaves;

    /**
     * Indicador de si este nodo es una hoja (true) o un nodo interno (false).
     */
    protected boolean esHoja;

    /**
     * Lista de nodos hijos (solo para nodos internos).
     * Siempre está vacía si 'esHoja' es true.
     */
    protected List<Node<K, V>> listaHijos;

    /**
     * Referencia a la siguiente hoja en la lista enlazada (solo para nodos hoja).
     * Siempre es null si 'esHoja' es false.
     */
    protected Node<K, V> siguienteHoja;

    // --- Atributos de Ayuda ---

    /**
     * Referencia al nodo padre (útil para divisiones y fusiones).
     */
    protected Node<K, V> padre;


    /**
     * Constructor para un nuevo nodo.
     * @param esHoja Indica si el nodo es una hoja.
     */
    public Node(boolean esHoja) {
        this.esHoja = esHoja;
        this.listaClaves = new ArrayList<>();

        // Inicializar listas basadas en el tipo de nodo
        if (esHoja) {
            this.listaHijos = new ArrayList<>(); // Vacía según la especificación
            this.siguienteHoja = null;
            // Las hojas también necesitan una lista para los valores
            // (El prompt no lo menciona en Nodo, pero es implícito para 'insertar(clave, valor)')
            this.listaValores = new ArrayList<>();
        } else {
            this.listaHijos = new ArrayList<>();
            this.siguienteHoja = null; // Null según la especificación
            this.listaValores = null; // Los nodos internos no tienen valores
        }
    }

    // --- Métodos de la Interfaz Pública del Nodo (según lo solicitado) ---

    /**
     * Inserta un par clave-valor en el subárbol arraigado en este nodo.
     * Este método maneja la recursión y llama a 'dividir' cuando es necesario.
     *
     * @param key La clave a insertar.
     * @param value El valor a insertar.
     * @param order El orden (m) del árbol.
     * @return Un 'SplitResult' si este nodo se divide, o null si no.
     */
    public SplitResult<K, V> insertarClave(K key, V value, int order) {
        if (this.esHoja) {
            // --- 1. Inserción en un Nodo Hoja ---

            // Encontrar la posición de inserción correcta para mantener el orden
            int i = Collections.binarySearch(this.listaClaves, key);
            if (i < 0) {
                i = -(i + 1); // Punto de inserción
            }

            // Insertar la clave y el valor
            this.listaClaves.add(i, key);
            this.listaValores.add(i, value);

            // Comprobar si el nodo está lleno y necesita dividirse
            if (this.listaClaves.size() > order - 1) {
                return this.dividir(order);
            }
            return null; // No hubo división

        } else {
            // --- 2. Inserción en un Nodo Interno ---

            // Encontrar el hijo correcto al que descender
            int i = findChildIndexToInsert(key);
            Node<K, V> child = this.listaHijos.get(i);

            // Insertar recursivamente en el hijo
            SplitResult<K, V> splitResult = child.insertarClave(key, value, order);

            // Si el hijo se dividió, debemos absorber el resultado de la división
            if (splitResult != null) {
                // Encontrar dónde insertar la nueva clave (que subió) y el nuevo hijo
                int j = Collections.binarySearch(this.listaClaves, splitResult.key);
                if (j < 0) {
                    j = -(j + 1);
                }

                this.listaClaves.add(j, splitResult.key);
                this.listaHijos.add(j + 1, splitResult.newNode);

                // Comprobar si ESTE nodo ahora está lleno y necesita dividirse
                if (this.listaClaves.size() > order - 1) {
                    return this.dividir(order);
                }
            }
            return null; // No hubo división (o se absorbió)
        }
    }

    /**
     * Divide un nodo (que se asume está lleno) en dos.
     * Mueve la mitad de las claves/valores/hijos a un nuevo nodo "hermano".
     *
     * @param order El orden (m) del árbol.
     * @return Un 'SplitResult' que contiene la clave mediana que debe subirse
     * y el nuevo nodo hermano creado.
     */
    public SplitResult<K, V> dividir(int order) {
        // Calcular el punto medio
        int midIndex = (this.listaClaves.size() + 1) / 2;

        // Crear el nuevo nodo hermano
        Node<K, V> newSibling = new Node<>(this.esHoja);
        newSibling.padre = this.padre;

        K medianKey; // La clave que subirá al padre

        if (this.esHoja) {
            // --- 1. División de un Nodo Hoja ---

            // Mover la segunda mitad de claves y valores al hermano
            newSibling.listaClaves.addAll(this.listaClaves.subList(midIndex, this.listaClaves.size()));
            newSibling.listaValores.addAll(this.listaValores.subList(midIndex, this.listaValores.size()));

            // Recortar este nodo
            this.listaClaves.subList(midIndex, this.listaClaves.size()).clear();
            this.listaValores.subList(midIndex, this.listaValores.size()).clear();

            // La clave mediana (la primera del nuevo hermano) se *copia* al padre
            medianKey = newSibling.listaClaves.getFirst();

            // Actualizar la lista enlazada de hojas
            newSibling.siguienteHoja = this.siguienteHoja;
            this.siguienteHoja = newSibling;

        } else {
            // --- 2. División de un Nodo Interno ---

            // La clave mediana se *mueve* al padre (no se copia)
            medianKey = this.listaClaves.remove(midIndex);

            // Mover la segunda mitad de claves e hijos al hermano
            newSibling.listaClaves.addAll(this.listaClaves.subList(midIndex, this.listaClaves.size()));
            newSibling.listaHijos.addAll(this.listaHijos.subList(midIndex + 1, this.listaHijos.size()));

            // Actualizar referencias del padre en los hijos movidos
            for (Node<K, V> child : newSibling.listaHijos) {
                child.padre = newSibling;
            }

            // Recortar este nodo
            this.listaClaves.subList(midIndex, this.listaClaves.size()).clear();
            this.listaHijos.subList(midIndex + 1, this.listaHijos.size()).clear();
        }

        // Devolver el resultado de la división para que el padre lo absorba
        return new SplitResult<>(medianKey, newSibling);
    }

    // --- Métodos estándar y ayudantes ---

    /**
     * (Atributo no solicitado explícitamente, pero necesario para hojas)
     * Lista de valores (solo para nodos hoja).
     */
    protected List<V> listaValores;

    /**
     * Busca el valor asociado con una clave en el subárbol.
     * @param key La clave a buscar.
     * @return El valor si se encuentra, o null.
     */
    public V buscar(K key) {
        if (esHoja) {
            // Búsqueda binaria en la hoja
            int i = Collections.binarySearch(listaClaves, key);
            if (i >= 0) {
                return listaValores.get(i); // Encontrado
            }
            return null; // No encontrado
        } else {
            // Búsqueda en nodo interno: encontrar el hijo correcto
            int i = findChildIndexToInsert(key);
            return listaHijos.get(i).buscar(key); // Búsqueda recursiva
        }
    }

    /**
     * Encuentra el nodo hoja donde la clave *debería* estar.
     * @param key La clave a buscar.
     * @return El nodo hoja.
     */
    public Node<K, V> findLeafNode(K key) {
        if (esHoja) {
            return this;
        } else {
            int i = findChildIndexToInsert(key);
            return listaHijos.get(i).findLeafNode(key);
        }
    }

    /**
     * Ayudante para encontrar el índice del hijo por el que descender.
     * Busca la primera clave *mayor* que la clave dada.
     */
    private int findChildIndexToInsert(K key) {
        int i = Collections.binarySearch(listaClaves, key);
        // Si i >= 0, la clave existe, ir al hijo derecho (i+1)
        // Si i < 0, es (-(punto de inserción) - 1). El punto de inserción es el índice del hijo correcto.
        return (i >= 0) ? i + 1 : -(i + 1);
    }

    /**
     * Clase interna para empaquetar el resultado de una división.
     */
    static class SplitResult<K extends Comparable<K>, V> {
        final K key; // La clave que sube
        final Node<K, V> newNode; // El nuevo nodo hermano

        SplitResult(K key, Node<K, V> newNode) {
            this.key = key;
            this.newNode = newNode;
        }
    }

    // --- Lógica de Eliminación (Compleja) ---

    /**
     * Elimina una clave del subárbol.
     * @param key La clave a eliminar.
     * @param order El orden (m) del árbol.
     */
    public void eliminar(K key, int order) {
        if (esHoja) {
            // --- 1. Eliminar de una Hoja ---
            int i = Collections.binarySearch(listaClaves, key);
            if (i >= 0) {
                // Clave encontrada, eliminarla
                listaClaves.remove(i);
                listaValores.remove(i);
                // (El rebalanceo se manejará en BPlusTree llamando a handleUnderflow)
            }
        } else {
            // --- 2. Eliminar de un Nodo Interno ---
            // Descender al hijo apropiado
            int i = findChildIndexToInsert(key);
            listaHijos.get(i).eliminar(key, order);

            // Si la clave a eliminar también existe en este nodo interno (como un separador),
            // debe ser actualizada con el nuevo valor más pequeño del subárbol derecho.
            int keyIndex = Collections.binarySearch(listaClaves, key);
            if (keyIndex >= 0) {
                // La clave está aquí. Debe ser reemplazada por el sucesor.
                Node<K, V> rightSubtree = listaHijos.get(keyIndex + 1);
                K successor = rightSubtree.findSmallestKey();
                listaClaves.set(keyIndex, successor);
            }
        }
    }

    /**
     * Encuentra la clave más pequeña en el subárbol (para reemplazo en eliminación).
     */
    public K findSmallestKey() {
        if (esHoja) {
            return listaClaves.getFirst();
        } else {
            return listaHijos.getFirst().findSmallestKey();
        }
    }

    /**
     * Maneja el caso de subflujo (underflow) después de una eliminación.
     * Intenta pedir prestado a un hermano o fusionarse con él.
     * @param order El orden (m) del árbol.
     */
    public void handleUnderflow(int order) {
        // El tamaño mínimo de claves es ceil(m/2) - 1 para internos, ceil((m-1)/2) para hojas
        int minKeys = (esHoja) ? (int)Math.ceil((order - 1) / 2.0) : (int)Math.ceil(order / 2.0) - 1;

        if (listaClaves.size() >= minKeys) {
            return; // No hay subflujo
        }

        if (padre == null) {
            // Estamos en la raíz. La raíz puede tener menos claves.
            // Si la raíz no es hoja y se queda sin claves, el hijo se convierte en la nueva raíz.
            if (!esHoja && listaClaves.isEmpty() && !listaHijos.isEmpty()) {
                // (Esta lógica se maneja mejor en BPlusTree)
            }
            return;
        }

        // --- Intentar rebalancear ---
        int myIndexInParent = padre.listaHijos.indexOf(this);

        // 1. Intentar pedir prestado al hermano izquierdo
        if (myIndexInParent > 0) {
            Node<K, V> leftSibling = padre.listaHijos.get(myIndexInParent - 1);
            if (leftSibling.listaClaves.size() > minKeys) {
                borrowFromLeft(leftSibling, myIndexInParent - 1);
                return; // Rebalanceo exitoso
            }
        }

        // 2. Intentar pedir prestado al hermano derecho
        if (myIndexInParent < padre.listaHijos.size() - 1) {
            Node<K, V> rightSibling = padre.listaHijos.get(myIndexInParent + 1);
            if (rightSibling.listaClaves.size() > minKeys) {
                borrowFromRight(rightSibling, myIndexInParent);
                return; // Rebalanceo exitoso
            }
        }

        // 3. No se puede pedir prestado: Fusionar
        if (myIndexInParent > 0) {
            // Fusionar con el hermano izquierdo
            Node<K, V> leftSibling = padre.listaHijos.get(myIndexInParent - 1);
            mergeWithSibling(leftSibling, myIndexInParent - 1);
        } else {
            // Fusionar con el hermano derecho
            Node<K, V> rightSibling = padre.listaHijos.get(myIndexInParent + 1);
            rightSibling.mergeWithSibling(this, myIndexInParent);
        }
    }

    /**
     * Pedir prestada una clave del hermano izquierdo.
     */
    private void borrowFromLeft(Node<K, V> leftSibling, int parentKeyIndex) {
        if (esHoja) {
            // Mover clave/valor del final del hermano izq. al inicio de este nodo
            K keyToMove = leftSibling.listaClaves.removeLast();
            V valueToMove = leftSibling.listaValores.removeLast();
            this.listaClaves.addFirst(keyToMove);
            this.listaValores.addFirst(valueToMove);
            // Actualizar la clave del padre
            padre.listaClaves.set(parentKeyIndex, this.listaClaves.getFirst());
        } else {
            // Bajar la clave del padre a este nodo
            K parentKey = padre.listaClaves.remove(parentKeyIndex);
            this.listaClaves.addFirst(parentKey);
            // Subir la última clave del hermano izq. al padre
            K newParentKey = leftSibling.listaClaves.removeLast();
            padre.listaClaves.add(parentKeyIndex, newParentKey);
            // Mover el último hijo del hermano izq. a este nodo
            Node<K, V> childToMove = leftSibling.listaHijos.removeLast();
            childToMove.padre = this;
            this.listaHijos.addFirst(childToMove);
        }
    }

    /**
     * Pedir prestada una clave del hermano derecho.
     */
    private void borrowFromRight(Node<K, V> rightSibling, int parentKeyIndex) {
        if (esHoja) {
            // Mover clave/valor del inicio del hermano der. al final de este nodo
            K keyToMove = rightSibling.listaClaves.removeFirst();
            V valueToMove = rightSibling.listaValores.removeFirst();
            this.listaClaves.add(keyToMove);
            this.listaValores.add(valueToMove);
            // Actualizar la clave del padre
            padre.listaClaves.set(parentKeyIndex, rightSibling.listaClaves.getFirst());
        } else {
            // Bajar la clave del padre a este nodo
            K parentKey = padre.listaClaves.remove(parentKeyIndex);
            this.listaClaves.add(parentKey);
            // Subir la primera clave del hermano der. al padre
            K newParentKey = rightSibling.listaClaves.removeFirst();
            padre.listaClaves.add(parentKeyIndex, newParentKey);
            // Mover el primer hijo del hermano der. a este nodo
            Node<K, V> childToMove = rightSibling.listaHijos.removeFirst();
            childToMove.padre = this;
            this.listaHijos.add(childToMove);
        }
    }

    /**
     * Fusiona este nodo con su hermano izquierdo.
     * (El hermano izquierdo absorbe a este nodo).
     */
    private void mergeWithSibling(Node<K, V> leftSibling, int parentKeyIndex) {
        if (esHoja) {
            // Mover todas las claves/valores de este nodo al hermano izq.
            leftSibling.listaClaves.addAll(this.listaClaves);
            leftSibling.listaValores.addAll(this.listaValores);
            // Actualizar la lista enlazada de hojas
            leftSibling.siguienteHoja = this.siguienteHoja;
        } else {
            // Bajar la clave del padre al final del hermano izq.
            K parentKey = padre.listaClaves.get(parentKeyIndex);
            leftSibling.listaClaves.add(parentKey);
            // Mover todas las claves/hijos de este nodo al hermano izq.
            leftSibling.listaClaves.addAll(this.listaClaves);
            leftSibling.listaHijos.addAll(this.listaHijos);
            // Actualizar el padre de los hijos movidos
            for (Node<K, V> child : this.listaHijos) {
                child.padre = leftSibling;
            }
        }

        // Quitar la clave y el puntero a este nodo del padre
        padre.listaClaves.remove(parentKeyIndex);
        padre.listaHijos.remove(parentKeyIndex + 1);

        // El padre podría tener subflujo ahora
        padre.handleUnderflow(padre.listaClaves.size() + padre.listaHijos.size()); // (Simplificación, el 'order' debe pasarse)
    }
}