import java.io.*;
import java.util.*;

public class OrdenacionHashArchivos {

    public static void main(String[] args) {

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        try {
            File directorio = new File("C:/Archivos/");

            if (!directorio.exists() || !directorio.isDirectory()) {
                System.out.println("El directorio no existe.");
                return;
            }

            File[] archivos = directorio.listFiles();
            if (archivos == null || archivos.length == 0) {
                System.out.println("No hay archivos disponibles.");
                return;
            }

            System.out.println("ARCHIVOS DISPONIBLES:");
            for (int i = 0; i < archivos.length; i++) {
                if (archivos[i].isFile()) {
                    System.out.println((i + 1) + ". " + archivos[i].getName());
                }
            }

            System.out.print("Selecciona el número del archivo a ordenar: ");
            int seleccion = Integer.parseInt(reader.readLine());

            if (seleccion < 1 || seleccion > archivos.length) {
                System.out.println("Selección inválida.");
                return;
            }

            File archivoEntrada = archivos[seleccion - 1];
            System.out.println("Archivo seleccionado: " + archivoEntrada.getName());

            System.out.print("Ingresa el nombre del archivo de salida (sin extensión): ");
            String nombreSalida = reader.readLine().trim();

            if (nombreSalida.isEmpty()) {
                nombreSalida = "hash_ordenado_" + archivoEntrada.getName();
            } else {
                nombreSalida += ".txt";
            }

            File archivoSalida = new File(directorio, nombreSalida);

            System.out.println("Iniciando ordenación con Falsa Hash...");
            ordenarArchivoHash(archivoEntrada.getAbsolutePath(), archivoSalida.getAbsolutePath());

            System.out.println("Proceso completado.");
            System.out.println("Archivo ordenado guardado en: " + archivoSalida.getAbsolutePath());

        } catch (NumberFormatException e) {
            System.out.println("Error: debes ingresar un número válido.");
        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar el lector.");
            }
        }
    }

    public static void ordenarArchivoHash(String rutaEntrada, String rutaSalida) {

        try {
            List<String> nombres = leerArchivo(rutaEntrada);

            if (nombres.isEmpty()) {
                System.out.println("El archivo está vacío o no contiene datos válidos.");
                return;
            }

            System.out.println("Cantidad de nombres leídos: " + nombres.size());

            System.out.println("DATOS ORIGINALES:");
            imprimirLista(nombres);

            List<String> nombresOrdenados = ordenacionFalsaHash(nombres);

            guardarArchivo(nombresOrdenados, rutaSalida);

            System.out.println("DATOS ORDENADOS:");
            imprimirLista(nombresOrdenados);

        } catch (IOException e) {
            System.out.println("Error al procesar los archivos: " + e.getMessage());
        }
    }

    private static List<String> ordenacionFalsaHash(List<String> nombres) {

        System.out.println("Iniciando agrupación por letra inicial...");

        Map<Character, List<String>> buckets = new TreeMap<>();

        for (String nombre : nombres) {
            if (nombre == null || nombre.isEmpty()) continue;

            char letra = Character.toUpperCase(nombre.charAt(0));

            buckets.putIfAbsent(letra, new ArrayList<>());
            buckets.get(letra).add(nombre);
        }

        System.out.println("Distribución de buckets:");
        for (Map.Entry<Character, List<String>> entry : buckets.entrySet()) {
            System.out.println("Bucket '" + entry.getKey() + "': " + entry.getValue().size() + " elementos");
        }

        System.out.println("Ordenando cada bucket...");

        // Ordena cada bucket
        for (List<String> bucket : buckets.values()) {
            Collections.sort(bucket);
        }

        System.out.println("Combinando buckets ordenados...");

        List<String> resultado = new ArrayList<>();
        for (List<String> bucket : buckets.values()) {
            resultado.addAll(bucket);
        }

        System.out.println("Total final de elementos: " + resultado.size());
        return resultado;
    }

    private static void imprimirLista(List<String> lista) {
        for (int i = 0; i < lista.size(); i++) {
            System.out.print(lista.get(i));
            if (i < lista.size() - 1) System.out.print(" | ");
            if ((i + 1) % 5 == 0) System.out.println();
        }
        System.out.println();
    }

    private static List<String> leerArchivo(String ruta) throws IOException {

        List<String> nombres = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(ruta));

        String linea;
        int vacias = 0;

        while ((linea = reader.readLine()) != null) {
            linea = linea.trim();
            if (!linea.isEmpty()) {
                nombres.add(linea);
            } else {
                vacias++;
            }
        }

        reader.close();

        if (vacias > 0) {
            System.out.println("Se ignoraron " + vacias + " líneas vacías.");
        }

        return nombres;
    }

    private static void guardarArchivo(List<String> datos, String ruta) throws IOException {

        BufferedWriter writer = new BufferedWriter(new FileWriter(ruta));

        for (String dato : datos) {
            writer.write(dato);
            writer.newLine();
        }

        writer.close();
    }
}
