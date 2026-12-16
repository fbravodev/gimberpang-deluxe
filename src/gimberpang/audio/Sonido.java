package gimberpang.audio;

import gimberpang.comun.Efecto;
import gimberpang.comun.Musica;

/**
 * Fachada del sonido: lo único que el resto del juego conoce del audio.
 * Todos los sonidos se generan por código (sin archivos).
 *
 * <p>CONTRATO: las firmas públicas de esta clase no se cambian. Ningún método
 * lanza excepciones ni bloquea, y todos se pueden llamar desde cualquier
 * hilo: si no hay tarjeta de sonido, el juego sigue en silencio.</p>
 *
 * <p>El trabajo lo hace un {@link Mezclador} en su propio hilo; los efectos
 * están en {@link Efectos} y las músicas en {@link Partituras}.</p>
 */
public final class Sonido {

    /** El único mezclador del juego. */
    static final Mezclador MEZCLADOR = new Mezclador();

    private Sonido() {
    }

    /** Prepara el audio. Se llama una vez al arrancar el juego. */
    public static void iniciar() {
        MEZCLADOR.arrancar();
    }

    /**
     * Para todo y libera el audio. Se llama al salir del juego. Espera como
     * mucho medio segundo a que el sonido se apague.
     */
    public static void cerrar() {
        MEZCLADOR.parar();
    }

    /**
     * Reproduce un efecto.
     *
     * @param efecto el efecto
     */
    public static void efecto(Efecto efecto) {
        efecto(efecto, 1.0);
    }

    /**
     * Reproduce un efecto cambiando su tono (para que el combo suene cada vez
     * más agudo).
     *
     * @param efecto el efecto
     * @param tono   1.0 es el tono normal; 2.0, una octava más agudo
     */
    public static void efecto(Efecto efecto, double tono) {
        if (efecto != null) {
            MEZCLADOR.efecto(efecto, tono);
        }
    }

    /**
     * Cambia la música de fondo. Si ya suena esa misma, no la reinicia.
     *
     * @param musica la música, o {@link Musica#NINGUNA} para callarla
     */
    public static void musica(Musica musica) {
        if (musica != null) {
            MEZCLADOR.musica(musica);
        }
    }

    /**
     * Pone o quita la pausa de la música (los efectos siguen sonando).
     *
     * @param enPausa true para pausarla
     */
    public static void pausarMusica(boolean enPausa) {
        MEZCLADOR.pausarMusica(enPausa);
    }

    /**
     * Volumen de los efectos.
     *
     * @param volumen de 0.0 (mudo) a 1.0
     */
    public static void volumenEfectos(double volumen) {
        MEZCLADOR.volumenEfectos(volumen);
    }

    /**
     * Volumen de la música.
     *
     * @param volumen de 0.0 (mudo) a 1.0
     */
    public static void volumenMusica(double volumen) {
        MEZCLADOR.volumenMusica(volumen);
    }
}
