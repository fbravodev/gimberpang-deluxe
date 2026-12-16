package gimberpang.comun;

/**
 * Medidas fijas del juego, en píxeles lógicos. La ventana escala esta
 * superficie al tamaño real, así que todo el código trabaja con estos números.
 */
public final class Medidas {
    /** Ancho de la superficie de juego. */
    public static final int ANCHO = 960;
    /** Alto de la superficie de juego. */
    public static final int ALTO = 540;
    /** Coordenada y del techo de la zona de juego (debajo del marcador). */
    public static final int TECHO = 48;
    /** Coordenada y del suelo: donde pisan el héroe y botan las esferas. */
    public static final int SUELO = 476;
    /** Radio de las esferas según su tamaño (0 la más pequeña, 3 la más grande). */
    public static final double[] RADIOS = {12, 20, 32, 48};
    /** Radio de la esfera jefe. */
    public static final double RADIO_REINA = 80;
    /** Ancho del dibujo del héroe. */
    public static final int HEROE_ANCHO = 48;
    /** Alto del dibujo del héroe. */
    public static final int HEROE_ALTO = 64;

    private Medidas() {
    }
}
