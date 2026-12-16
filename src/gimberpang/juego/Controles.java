package gimberpang.juego;

/** Lo que el jugador quiere hacer en un paso. Lo rellena el teclado o el jugador automático. */
public final class Controles {
    /** Mover a la izquierda. */
    public boolean izquierda;
    /** Mover a la derecha. */
    public boolean derecha;
    /** Disparar (solo el paso en que se pulsa). */
    public boolean disparar;

    /** Crea unos controles sin nada pulsado. */
    public Controles() {
    }
}
