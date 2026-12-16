package gimberpang.juego;

import gimberpang.comun.TipoNave;

/** Una nave que cruza el cielo. */
final class Nave {
    static final double MEDIO_ANCHO = 36;
    static final double MEDIO_ALTO = 16;

    final TipoNave tipo;
    final int direccion;
    final double yBase;
    double x;
    double y;
    double edad;
    /** Segundos hasta que el ovni suelta otra esfera. */
    double tiempoEsfera = 2;
    boolean viva = true;

    Nave(TipoNave tipo, int direccion, double x, double y) {
        this.tipo = tipo;
        this.direccion = direccion;
        this.x = x;
        this.y = y;
        this.yBase = y;
    }

    double velocidad() {
        return switch (tipo) {
            case AVIONETA -> 120;
            case JET -> 300;
            case OVNI -> 160;
        };
    }

    int puntos() {
        return switch (tipo) {
            case AVIONETA -> 500;
            case JET -> 1000;
            case OVNI -> 1500;
        };
    }
}
