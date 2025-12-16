import java.util.Random;
import java.util.Scanner;

public class App {
    /**
     * Scanner para la entrada de datos por teclado.
     */
    private static Scanner sc = new Scanner(System.in);

    /**
     * Tamaño del tablero de juego.
     */
    private static int TAM = 10;

    /**
     * Tablero del jugador 1. 
     * Cada posición contiene:
     * 0 = agua, 1-5 = barco sin tocar, 6 = barco tocado, 7 = disparo a agua.
     */
    private static int barcosJ1[][] = new int[TAM][TAM];

    /**
     * Tablero del jugador 2.
     * Igual que {@link #barcosJ1}.
     */
    private static int barcosJ2[][] = new int[TAM][TAM];

    /**
     * Número de casillas de barco que quedan por hundir del jugador 1.
     */
    private static int nBarcos1;

    /**
     * Número de casillas de barco que quedan por hundir del jugador 2.
     */
    private static int nBarcos2;

    /**
     * Matriz auxiliar para colocar barcos temporalmente al generar el tablero.
     */
    private static int matrizAux[][] = new int[TAM][TAM];

    /**
     * Cantidad de barcos por tipo (índice 0 = tamaño 1, índice 4 = tamaño 5).
     */
    private static final int cantidad[] = { 5, 4, 3, 2, 1 };

    /**
     * Tamaño de los barcos (1 a 5 casillas).
     */
    private static final int tamanios[] = { 1, 2, 3, 4, 5 };

    /**
     * Nombres de los barcos según su tamaño.
     */
    private static final String[] nombres = { "Lancha", "Crucero", "Submarino", "Buque", "Portaaviones" };

    /**
     * Direcciones posibles para colocar los barcos: arriba, derecha, abajo, izquierda.
     */
    private static final int direcciones[][] = { { -1, 0 }, { 0, 1 }, { 1, 0 }, { 0, -1 } };

    // Colores ANSI para imprimir el tablero en consola
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_CYAN = "\u001B[36m";
    private static final String ANSI_PURPLE = "\u001B[35m";
    private static final String ANSI_GREY = "\u001B[90m";

    /**
     * Método principal que inicia el juego.
     */
    public static void main(String[] args) throws Exception {
        prepararJuego();
        sc.close();
    }

    /**
     * Muestra un menú de selección de modo de juego y devuelve la opción elegida.
     */
    public static int menuJuego() {
        int opcion = -1;
        
        System.out.println("=== MENU PRINCIPAL ===");
        System.out.println("1. Jugador vs Jugador");
        System.out.println("2. Jugador vs Maquina");
        System.out.println("0. Salir");
        
        while (opcion < 0 || opcion > 2) {
            System.out.print("Elige una opcion (0-2): ");
            if (sc.hasNextInt()) {
                opcion = sc.nextInt();
                sc.nextLine(); // Limpiar buffer
            } else {
                sc.nextLine(); // Limpiar entrada incorrecta
                System.out.println("Error: Debes introducir un numero");
            }
        }
        
        return opcion;
    }

    /**
     * Inicializa los tableros de ambos jugadores, calcula los barcos y solicita el modo de juego.
     */
    public static void prepararJuego() {
        System.out.println("=== PREPARANDO JUEGO ===");
        
        // Generar tableros
        System.out.println("Generando tablero del Jugador 1...");
        barcosJ1 = generarTablero();
        System.out.println("Generando tablero del Jugador 2...");
        barcosJ2 = generarTablero();
        
        // Calcular barcos
        nBarcos1 = calcularNBarcos(cantidad, tamanios);
        nBarcos2 = nBarcos1;
        
        // Mostrar tableros iniciales
        System.out.println("\n=== TABLERO JUGADOR 1 (solo para prueba) ===");
        mostrarTablero(barcosJ1);
        
        // Preguntar modo de juego
        int opcion = menuJuego();
        
        switch (opcion) {
            case 0:
                System.out.println("Saliendo del juego...");
                break;
            case 1:
                System.out.println("\n=== MODO: JUGADOR vs JUGADOR ===");
                jugarPVP();
                break;
            case 2:
                System.out.println("\n=== MODO: JUGADOR vs MAQUINA ===");
                jugarPVE();
                break;
        }
    }

    /**
     * Calcula el número total de casillas de barco.
     */
    public static int calcularNBarcos(int[] cantidades, int[] tamanios) {
        int total = 0;
        for (int i = 0; i < tamanios.length; i++) {
            total += cantidades[i] * tamanios[i];
        }
        return total;
    }

    /**
     * Ejecuta el modo Jugador vs Jugador.
     */
    public static void jugarPVP() {
        boolean turnoJ1 = true;
        boolean juegoTerminado = false;
        
        System.out.println("¡Que comience el juego!");
        System.out.println("Instrucciones: Introduce coordenadas (fila columna) del 0 al 9");
        
        while (!juegoTerminado) {
            if (turnoJ1) {
                System.out.println("\n--- TURNO DEL JUGADOR 1 ---");
                System.out.println("Tienes " + nBarcos1 + " casillas de barco restantes");
                mostrarJugador1();
                
                System.out.print("Jugador 1, dispara (fila columna): ");
                int fila = sc.nextInt();
                int columna = sc.nextInt();
                
                if (fila >= 0 && fila < TAM && columna >= 0 && columna < TAM) {
                    if (disparar(barcosJ2, fila, columna)) {
                        System.out.println("¡TOCADO!");
                        nBarcos2--;
                        if (nBarcos2 == 0) {
                            System.out.println("¡¡¡JUGADOR 1 GANA!!!");
                            juegoTerminado = true;
                        }
                    } else {
                        System.out.println("AGUA");
                    }
                } else {
                    System.out.println("Coordenadas invalidas. Pierdes turno.");
                }
                
                turnoJ1 = false;
                
            } else {
                System.out.println("\n--- TURNO DEL JUGADOR 2 ---");
                System.out.println("Tienes " + nBarcos2 + " casillas de barco restantes");
                mostrarJugador2();
                
                System.out.print("Jugador 2, dispara (fila columna): ");
                int fila = sc.nextInt();
                int columna = sc.nextInt();
                
                if (fila >= 0 && fila < TAM && columna >= 0 && columna < TAM) {
                    if (disparar(barcosJ1, fila, columna)) {
                        System.out.println("¡TOCADO!");
                        nBarcos1--;
                        if (nBarcos1 == 0) {
                            System.out.println("¡¡¡JUGADOR 2 GANA!!!");
                            juegoTerminado = true;
                        }
                    } else {
                        System.out.println("AGUA");
                    }
                } else {
                    System.out.println("Coordenadas invalidas. Pierdes turno.");
                }
                
                turnoJ1 = true;
            }
        }
        
        // Mostrar tableros finales
        System.out.println("\n=== TABLERO FINAL JUGADOR 1 ===");
        mostrarTablero(barcosJ1);
        System.out.println("\n=== TABLERO FINAL JUGADOR 2 ===");
        mostrarTablero(barcosJ2);
    }

    /**
     * Ejecuta el modo Jugador vs Máquina.
     */
    public static void jugarPVE() {
        Random random = new Random();
        boolean turnoJugador = true;
        boolean juegoTerminado = false;
        
        System.out.println("¡Comienza la batalla contra la maquina!");
        System.out.println("Instrucciones: Introduce coordenadas (fila columna) del 0 al 9");
        
        while (!juegoTerminado) {
            if (turnoJugador) {
                System.out.println("\n--- TU TURNO ---");
                System.out.println("Te quedan " + nBarcos1 + " casillas de barco");
                mostrarJugador1();
                
                System.out.print("Dispara (fila columna): ");
                int fila = sc.nextInt();
                int columna = sc.nextInt();
                
                if (fila >= 0 && fila < TAM && columna >= 0 && columna < TAM) {
                    if (disparar(barcosJ2, fila, columna)) {
                        System.out.println("¡TOCADO!");
                        nBarcos2--;
                        if (nBarcos2 == 0) {
                            System.out.println("¡¡¡HAS GANADO!!!");
                            juegoTerminado = true;
                        }
                    } else {
                        System.out.println("AGUA");
                    }
                } else {
                    System.out.println("Coordenadas invalidas. Pierdes turno.");
                }
                
                turnoJugador = false;
                
            } else {
                System.out.println("\n--- TURNO DE LA MAQUINA ---");
                
                // La maquina dispara aleatoriamente
                int fila, columna;
                boolean disparoValido = false;
                
                do {
                    fila = random.nextInt(TAM);
                    columna = random.nextInt(TAM);
                    
                    // Verificar si ya se disparó aquí
                    if (barcosJ1[fila][columna] != 6 && barcosJ1[fila][columna] != 7) {
                        disparoValido = true;
                    }
                } while (!disparoValido);
                
                System.out.println("La maquina dispara en: " + fila + " " + columna);
                
                if (disparar(barcosJ1, fila, columna)) {
                    System.out.println("¡La maquina te ha TOCADO!");
                    nBarcos1--;
                    if (nBarcos1 == 0) {
                        System.out.println("¡¡¡LA MAQUINA GANA!!!");
                        juegoTerminado = true;
                    }
                } else {
                    System.out.println("La maquina ha fallado.");
                }
                
                turnoJugador = true;
            }
        }
        
        // Mostrar tableros finales
        System.out.println("\n=== TU TABLERO FINAL ===");
        mostrarTablero(barcosJ1);
        System.out.println("\n=== TABLERO DE LA MAQUINA ===");
        mostrarTablero(barcosJ2);
    }

    /**
     * Realiza un disparo sobre el tablero especificado.
     */
    public static boolean disparar(int[][] matriz, int x, int y) {
        // Verificar si ya se disparó aquí
        if (matriz[x][y] == 6 || matriz[x][y] == 7) {
            return false; // Ya se disparó aquí antes
        }
        
        // Verificar si hay un barco
        if (matriz[x][y] >= 1 && matriz[x][y] <= 5) {
            matriz[x][y] = 6; // Barco tocado
            return true;
        } else {
            matriz[x][y] = 7; // Agua
            return false;
        }
    }

    /**
     * Comprueba si una posición (x,y) está libre para colocar un barco.
     */
    public static boolean comprobarPosicion(int x, int y) {
        // Primero verificar que esté dentro del tablero
        if (x < 0 || x >= TAM || y < 0 || y >= TAM) {
            return false;
        }
        
        // Verificar la casilla y las adyacentes (sin diagonales para que sea más fácil)
        int[][] alrededor = {
            {x, y},         // La propia casilla
            {x-1, y},       // Arriba
            {x+1, y},       // Abajo
            {x, y-1},       // Izquierda
            {x, y+1}        // Derecha
        };
        
        for (int[] pos : alrededor) {
            int nx = pos[0];
            int ny = pos[1];
            
            // Solo verificar si está dentro del tablero
            if (nx >= 0 && nx < TAM && ny >= 0 && ny < TAM) {
                if (matrizAux[nx][ny] != 0) {
                    return false; // Hay un barco cerca
                }
            }
        }
        
        return true;
    }

    /**
     * Muestra por consola el tablero completo.
     */
    public static void mostrarTablero(int[][] matriz) {
        System.out.print("   ");
        for (int j = 0; j < TAM; j++) {
            System.out.print(" " + j + " ");
        }
        System.out.println();
        
        System.out.print("   ");
        for (int j = 0; j < TAM; j++) {
            System.out.print("---");
        }
        System.out.println();
        
        for (int i = 0; i < TAM; i++) {
            System.out.print(i + " |");
            for (int j = 0; j < TAM; j++) {
                switch (matriz[i][j]) {
                    case 0: // Agua sin disparar
                        System.out.print(ANSI_BLUE + " ~ " + ANSI_RESET);
                        break;
                    case 1: // Lancha
                    case 2: // Crucero
                    case 3: // Submarino
                    case 4: // Buque
                    case 5: // Portaaviones
                        System.out.print(ANSI_GREEN + " B " + ANSI_RESET);
                        break;
                    case 6: // Barco tocado
                        System.out.print(ANSI_RED + " X " + ANSI_RESET);
                        break;
                    case 7: // Disparo a agua
                        System.out.print(ANSI_CYAN + " O " + ANSI_RESET);
                        break;
                    default:
                        System.out.print(" ? ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * Muestra el tablero del jugador 1 y el tablero rival.
     */
    public static void mostrarJugador1() {
        System.out.println("\nTUS BARCOS:");
        mostrarTablero(barcosJ1);
        
        System.out.println("TABLERO DEL RIVAL (tus disparos):");
        // Crear una vista del tablero rival que solo muestra disparos
        int[][] vistaRival = new int[TAM][TAM];
        for (int i = 0; i < TAM; i++) {
            for (int j = 0; j < TAM; j++) {
                if (barcosJ2[i][j] == 6 || barcosJ2[i][j] == 7) {
                    vistaRival[i][j] = barcosJ2[i][j];
                } else {
                    vistaRival[i][j] = 0; // Mostrar como agua
                }
            }
        }
        mostrarTablero(vistaRival);
    }

    /**
     * Muestra el tablero del jugador 2 y el tablero rival.
     */
    public static void mostrarJugador2() {
        System.out.println("\nTUS BARCOS:");
        mostrarTablero(barcosJ2);
        
        System.out.println("TABLERO DEL RIVAL (tus disparos):");
        // Crear una vista del tablero rival que solo muestra disparos
        int[][] vistaRival = new int[TAM][TAM];
        for (int i = 0; i < TAM; i++) {
            for (int j = 0; j < TAM; j++) {
                if (barcosJ1[i][j] == 6 || barcosJ1[i][j] == 7) {
                    vistaRival[i][j] = barcosJ1[i][j];
                } else {
                    vistaRival[i][j] = 0; // Mostrar como agua
                }
            }
        }
        mostrarTablero(vistaRival);
    }

    /**
     * Genera un tablero aleatorio con los barcos colocados.
     */
    public static int[][] generarTablero() {
        Random r = new Random();
        int x, y, direccion;

        for (int i = cantidad.length - 1; i >= 0; i--) {
            for (int j = 0; j < cantidad[i]; j++) {
                int intentos = 0;
                do {
                    x = r.nextInt(TAM);
                    y = r.nextInt(TAM);
                    direccion = comprobarDirecciones(x, y, tamanios[i]);
                    intentos++;
                    
                    if (intentos > 100) {
                        // Si no encuentra posición, resetear y empezar de nuevo (error típico de principiante)
                        matrizAux = new int[TAM][TAM];
                        i = cantidad.length - 1;
                        j = 0;
                        break;
                    }
                } while (direccion == -1);

                copiarBarcoEn(x, y, direccion, tamanios[i]);
            }
        }

        int[][] matrizJuego = new int[TAM][TAM];
        for (int i = 0; i < TAM; i++) {
            matrizJuego[i] = matrizAux[i].clone();
        }
        matrizAux = new int[TAM][TAM];
        return matrizJuego;
    }

    /**
     * Determina una dirección viable para colocar un barco.
     */
    public static int comprobarDirecciones(int x, int y, int tamBarco) {
        Random r = new Random();
        int[] direccionesViables = new int[4];
        int nDireccionesViables = 0;
        
        if (!comprobarPosicion(x, y))
            return -1;

        if (tamBarco == 1)
            return 0; // Cualquier dirección vale para tamaño 1

        for (int i = 0; i < direcciones.length; i++) {
            boolean viable = true;
            
            // Verificar todas las casillas del barco en esta dirección
            for (int j = 0; j < tamBarco; j++) {
                int nx = x + direcciones[i][0] * j;
                int ny = y + direcciones[i][1] * j;
                
                if (!comprobarPosicion(nx, ny)) {
                    viable = false;
                    break;
                }
            }

            if (viable) {
                direccionesViables[nDireccionesViables] = i;
                nDireccionesViables++;
            }
        }

        if (nDireccionesViables == 0)
            return -1;
        else
            return direccionesViables[r.nextInt(nDireccionesViables)];
    }

    /**
     * Copia un barco en la posición (x,y) siguiendo la dirección indicada.
     */
    public static void copiarBarcoEn(int x, int y, int direccion, int tamanio) {
        for (int i = 0; i < tamanio; i++) {
            int nx = x + direcciones[direccion][0] * i;
            int ny = y + direcciones[direccion][1] * i;
            if (nx >= 0 && nx < TAM && ny >= 0 && ny < TAM) {
                matrizAux[nx][ny] = tamanio;
            }
        }
    }
}