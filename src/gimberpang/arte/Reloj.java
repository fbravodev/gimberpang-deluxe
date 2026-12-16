package gimberpang.arte;

/**
 * Último instante que el juego ha dado al arte. Lo usan los dibujos que no
 * reciben el tiempo (las esferas) para tener detalles vivos: la chispa de la
 * mecha, los destellos del oro o las llamas del cometa.
 */
final class Reloj {

    /** Tiempo en segundos del último dibujo animado. */
    static double t;

    private Reloj() {
    }
}
