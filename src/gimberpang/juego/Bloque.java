package gimberpang.juego;

import gimberpang.comun.TipoBloque;

/** Un bloque de un nivel. */
final class Bloque {
    final TipoBloque tipo;
    final double x;
    final double y;
    final double ancho;
    final double alto;
    boolean vivo = true;

    Bloque(TipoBloque tipo, double x, double y, double ancho, double alto) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }
}
