package gimberpang.juego;

import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;

/** El héroe: siempre en el suelo. */
final class Heroe {
    static final double MEDIO_ANCHO = 13;
    static final double ALTO = 54;
    static final double VELOCIDAD = 300;

    double x = Medidas.ANCHO / 2.0;
    double vx;
    boolean derecha = true;
    EstadoHeroe estado = EstadoHeroe.QUIETO;
    /** Segundos que le quedan sin poder recibir daño. */
    double invulnerable;
    /** Segundos que le quedan de la animación de golpe. */
    double golpeado;
    /** Segundos que le quedan de la animación de disparo. */
    double disparando;
}
