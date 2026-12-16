package gimberpang.comun;

/** Tipos de esfera. Cada uno se comporta y se dibuja de forma distinta. */
public enum TipoEsfera {
    /** Bota y se divide en dos. */
    NORMAL,
    /** De goma: bota más alto y más rápido. */
    GOMA,
    /** De acero: necesita dos impactos; el primero la agrieta. */
    ACERO,
    /** Se divide en tres. */
    HIDRA,
    /** Al romperse explota y rompe las esferas cercanas. */
    BOMBA,
    /** Al romperse congela un momento a las demás. */
    HIELO,
    /** A ratos se vuelve intangible. */
    FANTASMA,
    /** Sin gravedad: rebota en diagonal por toda la zona. */
    COMETA,
    /** Esfera de premio: no hace daño y da muchos puntos. */
    DORADA,
    /** Jefe de final de mundo. */
    REINA
}
