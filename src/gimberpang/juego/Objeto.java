package gimberpang.juego;

import gimberpang.comun.TipoObjeto;

/** Un objeto que cae y se recoge: fruta, manzana o poder. */
final class Objeto {
    static final double LADO = 32;
    static final double VELOCIDAD = 110;
    static final double TIEMPO_EN_SUELO = 5;
    static final double TIEMPO_PARPADEO = 1.5;

    final TipoObjeto tipo;
    double x;
    double y;
    double edad;
    /** Segundos que lleva en el suelo; negativo si aún cae. */
    double enSuelo = -1;
    boolean vivo = true;

    Objeto(TipoObjeto tipo, double x, double y) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
    }

    /** Dice si es un poder (ni fruta ni manzana). */
    boolean esPoder() {
        return tipo.ordinal() > TipoObjeto.MANZANA.ordinal();
    }

    /** Puntos que da al recogerlo; 0 si no es fruta. */
    int puntos() {
        return switch (tipo) {
            case CEREZA -> 100;
            case PLATANO -> 200;
            case UVA -> 300;
            case SANDIA -> 500;
            case GEMA -> 1000;
            case MONEDA -> 50;
            default -> 0;
        };
    }
}
