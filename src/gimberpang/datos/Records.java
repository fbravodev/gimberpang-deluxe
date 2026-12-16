package gimberpang.datos;

import gimberpang.juego.Dificultad;
import gimberpang.juego.Modo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Los diez mejores resultados de cada modo. El reto del día tiene una tabla
 * propia por día: al cargar, las entradas de otros días se descartan.
 */
public final class Records {

    /** Entradas que caben en cada tabla. */
    public static final int MAXIMO = 10;

    private static final String ARCHIVO = "records.txt";

    private final Map<Modo, List<Puntuacion>> tablas = new EnumMap<>(Modo.class);

    /** Crea las tablas vacías. */
    public Records() {
        for (Modo modo : Modo.values()) {
            tablas.put(modo, new ArrayList<>());
        }
    }

    /** Lee los récords guardados; las líneas rotas se saltan. */
    public void cargar() {
        String hoy = LocalDate.now().toString();
        for (String linea : Archivo.leer(ARCHIVO)) {
            String[] campos = linea.split(";");
            if (campos.length != 6) {
                continue;
            }
            try {
                Modo modo = Modo.valueOf(campos[0]);
                Puntuacion leida = new Puntuacion(Opciones.limpiarNombre(campos[1]), Integer.parseInt(campos[2]),
                        Integer.parseInt(campos[3]), Dificultad.valueOf(campos[4]), campos[5]);
                if (leida.puntos() > 0 && (modo != Modo.RETO_DEL_DIA || leida.fecha().equals(hoy))) {
                    agregar(modo, leida);
                }
            } catch (IllegalArgumentException e) {
                continue;
            }
        }
    }

    /** Guarda todas las tablas. */
    public void guardar() {
        List<String> lineas = new ArrayList<>();
        for (Modo modo : Modo.values()) {
            for (Puntuacion p : tablas.get(modo)) {
                lineas.add(modo + ";" + p.nombre() + ";" + p.puntos() + ";" + p.nivel() + ";" + p.dificultad() + ";"
                        + p.fecha());
            }
        }
        Archivo.escribir(ARCHIVO, lineas);
    }

    /** Borra todos los récords. */
    public void borrar() {
        Archivo.borrar(ARCHIVO);
        for (Modo modo : Modo.values()) {
            tablas.get(modo).clear();
        }
    }

    /**
     * Devuelve la tabla de un modo, del mejor al peor.
     *
     * @param modo el modo
     * @return hasta diez entradas
     */
    public List<Puntuacion> lista(Modo modo) {
        return tablas.get(modo);
    }

    /**
     * Devuelve la mejor puntuación de un modo.
     *
     * @param modo el modo
     * @return los puntos del primero, o 0 si la tabla está vacía
     */
    public int mejor(Modo modo) {
        return tablas.get(modo).isEmpty() ? 0 : tablas.get(modo).get(0).puntos();
    }

    /**
     * Calcula en qué puesto quedaría una puntuación.
     *
     * @param modo   el modo
     * @param puntos los puntos
     * @return el puesto, empezando en 1; mayor que {@link #MAXIMO} si no entra
     */
    public int puesto(Modo modo, int puntos) {
        int puesto = 1;
        for (Puntuacion p : tablas.get(modo)) {
            puesto += p.puntos() >= puntos ? 1 : 0;
        }
        return puesto;
    }

    /**
     * Mete una puntuación en su sitio de la tabla y descarta las que sobran.
     *
     * @param modo  el modo
     * @param nueva la puntuación
     */
    public void agregar(Modo modo, Puntuacion nueva) {
        List<Puntuacion> tabla = tablas.get(modo);
        tabla.add(nueva);
        tabla.sort(Comparator.comparingInt(Puntuacion::puntos).reversed());
        while (tabla.size() > MAXIMO) {
            tabla.remove(tabla.size() - 1);
        }
    }
}
