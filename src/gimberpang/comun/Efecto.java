package gimberpang.comun;

/** Efectos de sonido del juego. */
public enum Efecto {
    /** Sale el arpón. */
    DISPARO,
    /** El arpón toca el techo o un bloque. */
    ARPON_TECHO,
    /** Se rompe una esfera grande (tamaños 2 y 3). */
    POP_GRANDE,
    /** Se rompe una esfera mediana (tamaño 1). */
    POP_MEDIANA,
    /** Se rompe una esfera pequeña (tamaño 0). */
    POP_PEQUENA,
    /** Impacto en acero o en el jefe sin romperlo. */
    GOLPE_ACERO,
    /** Explota una esfera bomba. */
    BOMBA,
    /** Se rompe una esfera de hielo y congela a las demás. */
    HIELO,
    /** Se rompe un bloque frágil. */
    BLOQUE_ROTO,
    /** Se recoge fruta, gema o moneda. */
    RECOGER_FRUTA,
    /** Se recoge un poder. */
    RECOGER_PODER,
    /** Vida extra. */
    VIDA_EXTRA,
    /** El escudo absorbe un golpe. */
    ESCUDO_ROTO,
    /** El héroe pierde una vida. */
    DANO,
    /** El héroe pierde la última vida. */
    MUERTE,
    /** Entra una nave. */
    NAVE_PASA,
    /** Se derriba una nave. */
    NAVE_DERRIBADA,
    /** Sube el combo. */
    COMBO,
    /** Explota la dinamita. */
    DINAMITA,
    /** Se paran o se frenan las esferas. */
    RELOJ,
    /** Mover el cursor del menú. */
    MENU_MOVER,
    /** Aceptar en el menú. */
    MENU_ELEGIR,
    /** Volver atrás en el menú. */
    MENU_ATRAS,
    /** Pausa. */
    PAUSA,
    /** Cada número de la cuenta atrás. */
    CUENTA_ATRAS,
    /** El «¡YA!» de la cuenta atrás. */
    YA,
    /** Quedan pocos segundos. */
    TIEMPO_BAJO,
    /** Nivel superado. */
    NIVEL_SUPERADO,
    /** Jefe derrotado. */
    JEFE_DERROTADO,
    /** Fin de la partida. */
    FIN_PARTIDA,
    /** Nuevo récord. */
    RECORD
}
