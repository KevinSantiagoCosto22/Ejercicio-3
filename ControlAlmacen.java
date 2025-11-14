import java.util.*;

public class ControlAlmacen {

    static final int N = 6;

    public static void main(String[] args) {
        int[][] matriz = new int[N][N];
        Random rand = new Random();

        // 1. Llenado automático del inventario
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                matriz[i][j] = rand.nextInt(4); // valores 0-3
            }
        }

        // 2. Mostrar mapa visual
        System.out.println("=== ALMACÉN 6x6 ===");
        System.out.println("Mapa visual:");
        imprimirMapa(matriz);

        // 3. Estadísticas
        System.out.println("=== Estadísticas ===");
        calcularEstadisticas(matriz);

        // 4. Búsqueda de producto
        System.out.println("=== Búsqueda de producto ===");
        buscarProducto(matriz);

        System.out.println("=== FIN DEL INFORME ===");
    }

    // -----------------------------------------------
    //  Imprimir mapa visual
    // -----------------------------------------------
    public static void imprimirMapa(int[][] m) {
        for (int i = 0; i < N; i++) {
            System.out.print("P" + (i + 1) + " -> ");
            for (int j = 0; j < N; j++) {
                char simb = switch (m[i][j]) {
                    case 1 -> 'E';
                    case 2 -> 'F';
                    case 3 -> 'I';
                    default -> '.';
                };
                System.out.print(simb + " ");
            }
            System.out.println();
        }
    }

    // -----------------------------------------------
    //  Estadísticas
    // -----------------------------------------------
    public static void calcularEstadisticas(int[][] m) {
        int libres = 0, est = 0, frag = 0, inf = 0;

        int[] libresPorFila = new int[N];

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                switch (m[i][j]) {
                    case 0 -> libres++;
                    case 1 -> est++;
                    case 2 -> frag++;
                    case 3 -> inf++;
                }
                if (m[i][j] == 0) libresPorFila[i]++;
            }
        }

        int totalCeldas = N * N;
        int ocupadas = totalCeldas - libres;
        double porcentaje = (ocupadas * 100.0) / totalCeldas;

        System.out.println("Libres: " + libres);
        System.out.println("Estándar (E): " + est);
        System.out.println("Frágil (F): " + frag);
        System.out.println("Inflamable (I): " + inf);
        System.out.printf("Ocupación: %.2f %%\n", porcentaje);

        // Pasillo con más libres
        int maxLibres = -1;
        int pasilloMax = -1;

        for (int i = 0; i < N; i++) {
            if (libresPorFila[i] > maxLibres) {
                maxLibres = libresPorFila[i];
                pasilloMax = i;
            }
        }

        System.out.println("Pasillo con más espacios libres: Pasillo " + (pasilloMax + 1));
        System.out.println("=== Riesgos detectados ===");

        detectarRiesgos(m);
    }

    // -----------------------------------------------
    //  Detección de riesgos
    // -----------------------------------------------
    public static void detectarRiesgos(int[][] m) {
        boolean medio = false, alto = false, mixto = false;

        // Riesgo medio: inflamables adyacentes
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (m[i][j] == 3) {
                    // Derecha
                    if (j + 1 < N && m[i][j + 1] == 3) {
                        System.out.println("Riesgo medio: inflamables adyacentes en (" + i + "," + j + ")-(" + i + "," + (j + 1) + ")");
                        medio = true;
                    }
                    // Abajo
                    if (i + 1 < N && m[i + 1][j] == 3) {
                        System.out.println("Riesgo medio: inflamables adyacentes en (" + i + "," + j + ")-(" + (i + 1) + "," + j + ")");
                        medio = true;
                    }
                }
            }
        }

        // Riesgo alto: tres inflamables consecutivos
        // Filas
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N - 2; j++) {
                if (m[i][j] == 3 && m[i][j + 1] == 3 && m[i][j + 2] == 3) {
                    System.out.println("Riesgo alto: tres inflamables consecutivos en fila " + i);
                    alto = true;
                }
            }
        }

        // Columnas
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N - 2; i++) {
                if (m[i][j] == 3 && m[i + 1][j] == 3 && m[i + 2][j] == 3) {
                    System.out.println("Riesgo alto: tres inflamables consecutivos en columna " + j);
                    alto = true;
                }
            }
        }

        // Riesgo mixto: inflamable junto a frágil
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (m[i][j] == 3) {
                    if (i > 0 && m[i - 1][j] == 2 ||
                        i < N - 1 && m[i + 1][j] == 2 ||
                        j > 0 && m[i][j - 1] == 2 ||
                        j < N - 1 && m[i][j + 1] == 2) {

                        System.out.println("Riesgo mixto: inflamable (" + i + "," + j + ") junto a frágil");
                        mixto = true;
                    }
                }
            }
        }

        if (!medio) System.out.println("No se detectó riesgo medio.");
        if (!alto) System.out.println("No se detectó riesgo alto.");
        if (!mixto) System.out.println("No se detectó riesgo mixto.");
    }

    // -----------------------------------------------
    //  Búsqueda de producto
    // -----------------------------------------------
    public static void buscarProducto(int[][] m) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Ingrese tipo (1=E,2=F,3=I): ");
        int tipo = sc.nextInt();

        int count = 0;
        List<String> posiciones = new ArrayList<>();
        int[] porFila = new int[N];

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (m[i][j] == tipo) {
                    count++;
                    porFila[i]++;
                    if (posiciones.size() < 10)
                        posiciones.add("(" + i + "," + j + ")");
                }
            }
        }

        String nombre = switch (tipo) {
            case 1 -> "estándar";
            case 2 -> "frágiles";
            case 3 -> "inflamables";
            default -> "desconocido";
        };

        System.out.println("Se encontraron " + count + " " + nombre + ".");
        System.out.println("Posiciones: " + posiciones);

        // Pasillo con más productos de ese tipo
        int max = -1, pas = -1;
        for (int i = 0; i < N; i++) {
            if (porFila[i] > max) {
                max = porFila[i];
                pas = i;
            }
        }

        System.out.println("Pasillo con más " + nombre + ": Pasillo " + (pas + 1) + " (tiene " + max + ")");
        sc.close();
    }
}
