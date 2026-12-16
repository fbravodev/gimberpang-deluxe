package gimberpang.juego;

/** Niveles de dificultad y lo que cambia en cada uno. */
public enum Dificultad {
    /** Para empezar. */
    FACIL("Fácil", 5, 0.85, 35, 0.14, 0.75),
    /** La de referencia. */
    NORMAL("Normal", 3, 1.0, 45, 0.10, 1.0),
    /** Esferas más rápidas. */
    DIFICIL("Difícil", 3, 1.2, 60, 0.08, 1.5),
    /** Una sola vida. */
    EXTREMO("Extremo", 1, 1.35, 75, 0.06, 2.0);

    /** Nombre para mostrar. */
    public final String nombre;
    /** Vidas al empezar. */
    public final int vidas;
    /** Factor de la velocidad de las esferas. */
    public final double velocidad;
    /** Segundos entre manzanas. */
    public final double manzana;
    /** Probabilidad de que una esfera suelte un poder al romperse. */
    public final double poder;
    /** Factor de los puntos. */
    public final double puntos;

    Dificultad(String nombre, int vidas, double velocidad, double manzana, double poder, double puntos) {
        this.nombre = nombre;
        this.vidas = vidas;
        this.velocidad = velocidad;
        this.manzana = manzana;
        this.poder = poder;
        this.puntos = puntos;
    }
}
