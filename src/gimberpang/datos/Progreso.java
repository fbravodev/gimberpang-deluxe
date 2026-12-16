package gimberpang.datos;

import gimberpang.comun.Mundo;

import java.util.List;

/** Progreso de la aventura: el mundo más alto alcanzado. */
public final class Progreso {

    private static final String ARCHIVO = "progreso.txt";

    /** Número (desde 0) del mundo más alto alcanzado. */
    public int mundo;

    /** Crea un progreso con solo el primer mundo abierto. */
    public Progreso() {
    }

    /** Lee el progreso guardado; si falta o está mal, se empieza por el primer mundo. */
    public void cargar() {
        int leido = Archivo.entero(Archivo.valor(Archivo.leer(ARCHIVO), "mundo", ""), 0);
        mundo = Math.max(0, Math.min(Mundo.values().length - 1, leido));
    }

    /** Guarda el progreso. */
    public void guardar() {
        Archivo.escribir(ARCHIVO, List.of("mundo=" + mundo));
    }

    /** Borra el progreso. */
    public void borrar() {
        Archivo.borrar(ARCHIVO);
        mundo = 0;
    }

    /**
     * Apunta que se ha llegado a un mundo y lo guarda si es más alto que el anterior.
     *
     * @param alcanzado el mundo al que se ha llegado
     */
    public void alcanzar(Mundo alcanzado) {
        if (alcanzado.ordinal() > mundo) {
            mundo = alcanzado.ordinal();
            guardar();
        }
    }
}
