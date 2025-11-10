import domain.BPlusTree;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Punto de entrada principal de la aplicación.
 * Contiene la interfaz de usuario de consola (menú).
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BPlusTree<Integer, String> arbol = null;

        // 1. Solicitar el orden del árbol al inicio
        while (arbol == null) {
            try {
                System.out.println("--- Implementación de Árbol B+ ---");
                System.out.print("Por favor, ingrese el orden (m) del árbol (m >= 3): ");
                int orden = scanner.nextInt();
                if (orden < 3) {
                    System.out.println("Error: El orden debe ser 3 o mayor.");
                } else {
                    arbol = new BPlusTree<>(orden);
                    System.out.println("Árbol B+ de orden " + orden + " creado.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Por favor, ingrese un número entero.");
                scanner.next(); // Limpiar el buffer de entrada
            }
        }

        // 2. Iniciar el menú principal
        menu(arbol, scanner);

        scanner.close();
    }

    /**
     * Muestra el menú de consola e interactúa con el usuario.
     * @param arbol La instancia del Árbol B+
     * @param scanner El scanner para la entrada del usuario
     */
    private static void menu(BPlusTree<Integer, String> arbol, Scanner scanner) {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n--- Menú Principal Árbol B+ ---");
            System.out.println("1. Insertar elemento (Clave: Entero, Valor: Texto)");
            System.out.println("2. Buscar elemento (por Clave)");
            System.out.println("3. Eliminar elemento (por Clave)");
            System.out.println("4. Recorrer (búsqueda de rango)");
            System.out.println("5. Imprimir estructura del árbol (Debug)");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");

            try {
                int opcion = scanner.nextInt();
                scanner.nextLine(); // Consumir el salto de línea

                switch (opcion) {
                    case 1:
                        insertarElemento(arbol, scanner);
                        break;
                    case 2:
                        buscarElemento(arbol, scanner);
                        break;
                    case 3:
                        eliminarElemento(arbol, scanner);
                        break;
                    case 4:
                        recorrerElementos(arbol, scanner);
                        break;
                    case 5:
                        arbol.imprimirArbol();
                        break;
                    case 6:
                        salir = true;
                        System.out.println("Saliendo del programa...");
                        break;
                    default:
                        System.out.println("Opción no válida. Por favor, intente de nuevo.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Entrada no válida. Por favor, ingrese un número.");
                scanner.next(); // Limpiar el buffer
            }
        }
    }

    private static void insertarElemento(BPlusTree<Integer, String> arbol, Scanner scanner) {
        try {
            System.out.print("Ingrese la clave (entero): ");
            int clave = scanner.nextInt();
            scanner.nextLine(); // Consumir salto de línea
            System.out.print("Ingrese el valor (texto): ");
            String valor = scanner.nextLine();

            arbol.insertar(clave, valor);
            System.out.println("Elemento (" + clave + ", \"" + valor + "\") insertado correctamente.");
        } catch (InputMismatchException e) {
            System.out.println("Error: La clave debe ser un número entero.");
            scanner.next(); // Limpiar buffer
        }
    }

    private static void buscarElemento(BPlusTree<Integer, String> arbol, Scanner scanner) {
        try {
            System.out.print("Ingrese la clave (entero) a buscar: ");
            int clave = scanner.nextInt();

            String valor = arbol.buscar(clave);

            if (valor != null) {
                System.out.println("¡Encontrado! Clave: " + clave + ", Valor: \"" + valor + "\"");
            } else {
                System.out.println("La clave " + clave + " no se encontró en el árbol.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Error: La clave debe ser un número entero.");
            scanner.next(); // Limpiar buffer
        }
    }

    private static void eliminarElemento(BPlusTree<Integer, String> arbol, Scanner scanner) {
        try {
            System.out.print("Ingrese la clave (entero) a eliminar: ");
            int clave = scanner.nextInt();

            // (La eliminación en B+ es compleja; esta es una implementación simplificada)
            // Para verificar si existía, podríamos 'buscar' primero.
            if (arbol.buscar(clave) == null) {
                System.out.println("La clave " + clave + " no existe, no se puede eliminar.");
            } else {
                arbol.eliminar(clave);
                System.out.println("Elemento con clave " + clave + " eliminado (si existía).");
                System.out.println("(El árbol se ha rebalanceado si fue necesario).");
            }
        } catch (InputMismatchException e) {
            System.out.println("Error: La clave debe ser un número entero.");
            scanner.next(); // Limpiar buffer
        }
    }

    private static void recorrerElementos(BPlusTree<Integer, String> arbol, Scanner scanner) {
        try {
            System.out.print("Ingrese la clave (entero) desde donde comenzar a recorrer: ");
            int claveInicio = scanner.nextInt();
            System.out.print("Ingrese la cantidad (n) de elementos a mostrar: ");
            int n = scanner.nextInt();

            if (n <= 0) {
                System.out.println("N debe ser un número positivo.");
                return;
            }

            arbol.recorrer(claveInicio, n);

        } catch (InputMismatchException e) {
            System.out.println("Error: Entrada no válida. Se requieren números enteros.");
            scanner.next(); // Limpiar buffer
        }
    }
}