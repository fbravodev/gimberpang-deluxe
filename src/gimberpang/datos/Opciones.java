package gimberpang.datos;

import java.util.List;

/** Opciones del jugador: volúmenes, pantalla completa y nombre. */
public final class Opciones {

    /** Letras que caben en un nombre. */
    public static final int LARGO_NOMBRE = 12;

    private static final String ARCHIVO = "opciones.txt";
    private static final String NOMBRE_POR_DEFECTO = "JUGADOR";

    /** Volumen de la música, de 0 a 1. */
    public double volumenMusica = 0.6;
    /** Volumen de los efectos, de 0 a 1. */
    public double volumenEfectos = 0.8;
    /** true si se juega a pantalla completa. */
    public boolean pantallaCompleta;
    /** Nombre que se propone al entrar en los récords. */
    public String nombre = NOMBRE_POR_DEFECTO;

    /** Crea las opciones con sus valores por defecto. */
    public Opciones() {
    }

    /** Lee las opciones guardadas; lo que falte o esté mal se queda como estaba. */
    public void cargar() {
        List<String> lineas = Archivo.leer(ARCHIVO);
        volumenMusica = volumen(Archivo.valor(lineas, "musica", ""), volumenMusica);
        volumenEfectos = volumen(Archivo.valor(lineas, "efectos", ""), volumenEfectos);
        pantallaCompleta = Archivo.valor(lineas, "pantallaCompleta", "false").equals("true");
        nombre = limpiarNombre(Archivo.valor(lineas, "nombre", nombre));
    }

    /** Guarda las opciones. */
    public void guardar() {
        Archivo.escribir(ARCHIVO, List.of("musica=" + volumenMusica, "efectos=" + volumenEfectos,
                "pantallaCompleta=" + pantallaCompleta, "nombre=" + nombre));
    }

    /** Borra las opciones guardadas y vuelve a los valores por defecto. */
    public void borrar() {
        Archivo.borrar(ARCHIVO);
        Opciones nuevas = new Opciones();
        volumenMusica = nuevas.volumenMusica;
        volumenEfectos = nuevas.volumenEfectos;
        pantallaCompleta = nuevas.pantallaCompleta;
        nombre = nuevas.nombre;
    }

    /**
     * Deja un nombre solo con letras, números y espacios, en mayúsculas y sin
     * pasar del largo máximo.
     *
     * @param texto lo que ha escrito el jugador
     * @return el nombre limpio; el nombre por defecto si no queda nada
     */
    public static String limpiarNombre(String texto) {
        StringBuilder limpio = new StringBuilder();
        for (char c : texto.toUpperCase().toCharArray()) {
            if ((Character.isLetterOrDigit(c) || c == ' ') && limpio.length() < LARGO_NOMBRE) {
                limpio.append(c);
            }
        }
        return limpio.toString().isBlank() ? NOMBRE_POR_DEFECTO : limpio.toString();
    }

    private double volumen(String texto, double porDefecto) {
        double leido = Archivo.decimal(texto, porDefecto);
        return leido >= 0 && leido <= 1 ? leido : porDefecto;
    }
}
