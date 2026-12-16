package gimberpang.datos;

import gimberpang.juego.Dificultad;
import gimberpang.juego.Modo;
import gimberpang.juego.Resumen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Las últimas 50 partidas y los totales de todas las jugadas. */
public final class Historial {

    /** Partidas que se guardan. */
    public static final int MAXIMO = 50;

    private static final String ARCHIVO = "historial.txt";
    private static final String ARCHIVO_TOTALES = "totales.txt";

    private final List<PartidaJugada> partidas = new ArrayList<>();
    /** Partidas jugadas en total. */
    public int totalPartidas;
    /** Segundos jugados en total. */
    public int totalSegundos;
    /** Esferas rotas en total. */
    public int totalEsferas;
    /** Naves derribadas en total. */
    public int totalNaves;
    /** Mejor combo de todas las partidas. */
    public int mejorCombo;

    /** Crea un historial vacío; se rellena con {@link #cargar()}. */
    public Historial() {
    }

    /** Lee el historial guardado; las líneas rotas se saltan. */
    public void cargar() {
        for (String linea : Archivo.leer(ARCHIVO)) {
            String[] campos = linea.split(";");
            if (campos.length != 6 || partidas.size() >= MAXIMO) {
                continue;
            }
            try {
                partidas.add(new PartidaJugada(campos[0], Modo.valueOf(campos[1]), Dificultad.valueOf(campos[2]),
                        Integer.parseInt(campos[3]), Integer.parseInt(campos[4]), Integer.parseInt(campos[5])));
            } catch (IllegalArgumentException e) {
                continue;
            }
        }
        List<String> totales = Archivo.leer(ARCHIVO_TOTALES);
        totalPartidas = Math.max(0, Archivo.entero(Archivo.valor(totales, "partidas", ""), 0));
        totalSegundos = Math.max(0, Archivo.entero(Archivo.valor(totales, "segundos", ""), 0));
        totalEsferas = Math.max(0, Archivo.entero(Archivo.valor(totales, "esferas", ""), 0));
        totalNaves = Math.max(0, Archivo.entero(Archivo.valor(totales, "naves", ""), 0));
        mejorCombo = Math.max(0, Archivo.entero(Archivo.valor(totales, "mejorCombo", ""), 0));
    }

    /** Guarda el historial y los totales. */
    public void guardar() {
        List<String> lineas = new ArrayList<>();
        for (PartidaJugada p : partidas) {
            lineas.add(p.fecha() + ";" + p.modo() + ";" + p.dificultad() + ";" + p.puntos() + ";" + p.nivel() + ";"
                    + p.segundos());
        }
        Archivo.escribir(ARCHIVO, lineas);
        Archivo.escribir(ARCHIVO_TOTALES, List.of("partidas=" + totalPartidas, "segundos=" + totalSegundos,
                "esferas=" + totalEsferas, "naves=" + totalNaves, "mejorCombo=" + mejorCombo));
    }

    /** Borra el historial y los totales. */
    public void borrar() {
        Archivo.borrar(ARCHIVO);
        Archivo.borrar(ARCHIVO_TOTALES);
        partidas.clear();
        totalPartidas = 0;
        totalSegundos = 0;
        totalEsferas = 0;
        totalNaves = 0;
        mejorCombo = 0;
    }

    /**
     * Devuelve las partidas guardadas, de la más reciente a la más antigua.
     *
     * @return hasta 50 partidas
     */
    public List<PartidaJugada> lista() {
        return partidas;
    }

    /**
     * Apunta una partida terminada: la pone la primera y suma a los totales.
     *
     * @param resumen el resultado de la partida
     */
    public void agregar(Resumen resumen) {
        partidas.add(0, new PartidaJugada(LocalDate.now().toString(), resumen.modo(), resumen.dificultad(),
                resumen.puntos(), resumen.nivel(), resumen.segundos()));
        while (partidas.size() > MAXIMO) {
            partidas.remove(partidas.size() - 1);
        }
        totalPartidas++;
        totalSegundos += resumen.segundos();
        totalEsferas += resumen.esferas();
        totalNaves += resumen.naves();
        mejorCombo = Math.max(mejorCombo, resumen.mejorCombo());
    }
}
