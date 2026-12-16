package gimberpang.comun;

/** Qué está haciendo el héroe; decide qué animación se dibuja. */
public enum EstadoHeroe {
    /** Parado. */
    QUIETO,
    /** Corriendo. */
    CORRIENDO,
    /** Acaba de disparar. */
    DISPARANDO,
    /** Acaba de recibir un golpe. */
    GOLPEADO,
    /** Ha perdido la última vida. */
    CAIDO,
    /** Ha superado el nivel. */
    VICTORIA
}
