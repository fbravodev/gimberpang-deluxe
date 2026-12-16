package gimberpang.datos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lectura y escritura de los archivos de datos, en texto plano. Nunca lanza
 * excepciones: si un archivo falta o está roto, se lee como vacío.
 */
public final class Archivo {

    private static Path carpeta = Path.of(System.getProperty("user.home"), ".gimberpang-deluxe");

    private Archivo() {
    }

    /**
     * Cambia la carpeta de los datos (las pruebas usan una temporal).
     *
     * @param nueva la carpeta
     */
    public static void usarCarpeta(Path nueva) {
        carpeta = nueva;
    }

    /**
     * Lee las líneas de un archivo.
     *
     * @param nombre nombre del archivo
     * @return sus líneas, o una lista vacía si falta o no se puede leer
     */
    public static List<String> leer(String nombre) {
        try {
            return Files.readAllLines(carpeta.resolve(nombre), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    /**
     * Escribe un archivo entero.
     *
     * @param nombre nombre del archivo
     * @param lineas las líneas
     */
    public static void escribir(String nombre, List<String> lineas) {
        try {
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("No se ha podido guardar " + nombre + ": " + e.getMessage());
        }
    }

    /**
     * Borra un archivo si existe.
     *
     * @param nombre nombre del archivo
     */
    public static void borrar(String nombre) {
        try {
            Files.deleteIfExists(carpeta.resolve(nombre));
        } catch (IOException e) {
            System.err.println("No se ha podido borrar " + nombre + ": " + e.getMessage());
        }
    }

    /**
     * Busca una línea «clave=valor».
     *
     * @param lineas     las líneas del archivo
     * @param clave      la clave
     * @param porDefecto qué devolver si no está
     * @return el valor
     */
    public static String valor(List<String> lineas, String clave, String porDefecto) {
        for (String linea : lineas) {
            if (linea.startsWith(clave + "=")) {
                return linea.substring(clave.length() + 1);
            }
        }
        return porDefecto;
    }

    /**
     * Convierte un texto en número entero.
     *
     * @param texto      el texto
     * @param porDefecto qué devolver si no es un número
     * @return el número
     */
    public static int entero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    /**
     * Convierte un texto en número con decimales.
     *
     * @param texto      el texto
     * @param porDefecto qué devolver si no es un número
     * @return el número
     */
    public static double decimal(String texto, double porDefecto) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
