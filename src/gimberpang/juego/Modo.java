package gimberpang.juego;

/** Modos de juego. */
public enum Modo {
    /** Seis mundos de cinco niveles, con un jefe al final de cada uno. */
    AVENTURA("Aventura", "Seis mundos de cinco niveles hechos a mano, con un jefe al final de cada uno."),
    /** Oleadas sin fin. */
    SUPERVIVENCIA("Supervivencia", "Oleadas sin fin, cada vez con más esferas. Aguanta todo lo que puedas."),
    /** Noventa segundos para hacer puntos. */
    CONTRARRELOJ("Contrarreloj", "Noventa segundos. Cada esfera rota suma tiempo y cada golpe quita cinco segundos."),
    /** Supervivencia con la misma partida para todos ese día. */
    RETO_DEL_DIA("Reto del día", "Una supervivencia distinta cada día, igual para todo el mundo. Dificultad normal.");

    /** Nombre para mostrar. */
    public final String nombre;
    /** Explicación corta para el menú. */
    public final String descripcion;

    Modo(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}
