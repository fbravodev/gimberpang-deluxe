package gimberpang.juego;

import gimberpang.comun.TipoArpon;

/** Un arpón con su cuerda, del suelo a la punta. */
final class Arpon {
    static final double VELOCIDAD = 720;
    static final double VELOCIDAD_RAPIDA = 1300;
    static final double TIEMPO_CLAVADO = 3;

    final double x;
    final TipoArpon tipo;
    final double velocidad;
    final boolean ancla;
    double yPunta;
    /** Segundos que le quedan clavado en el techo; negativo si aún sube. */
    double clavado = -1;
    boolean vivo = true;

    Arpon(double x, double yPunta, boolean rapido, boolean ancla) {
        this.x = x;
        this.yPunta = yPunta;
        this.ancla = ancla;
        this.velocidad = rapido ? VELOCIDAD_RAPIDA : VELOCIDAD;
        this.tipo = ancla ? TipoArpon.ANCLA : rapido ? TipoArpon.RAPIDO : TipoArpon.NORMAL;
    }
}
