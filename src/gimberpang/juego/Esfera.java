package gimberpang.juego;

import gimberpang.comun.Medidas;
import gimberpang.comun.TipoEsfera;

/** Una esfera del campo. */
final class Esfera {
    static final double[] ALTURAS_BOTE = {110, 170, 230, 290};
    static final double ALTURA_BOTE_REINA = 200;
    static final double CICLO_FANTASMA = 4.5;
    static final double FANTASMA_SOLIDA = 3;

    final TipoEsfera tipo;
    final int tamano;
    final double radio;
    double x;
    double y;
    double vx;
    double vy;
    /** Impactos que le quedan. */
    int vida = 1;
    int vidaInicial = 1;
    double edad;
    double giro;
    /** Segundos que le quedan aplastada tras botar. */
    double aplastada;
    /** Segundos que le quedan congelada. */
    double congelada;
    /** Segundos que le quedan para explotar en cadena; negativo si no está encendida. */
    double mecha = -1;
    /** Segundos en los que ni la estrella ni las bombas la tocan. */
    double gracia = 0.3;
    boolean rota;

    Esfera(TipoEsfera tipo, int tamano, double x, double y) {
        this.tipo = tipo;
        this.tamano = tamano;
        this.radio = tipo == TipoEsfera.REINA ? Medidas.RADIO_REINA : Medidas.RADIOS[tamano];
        this.x = x;
        this.y = y;
    }

    /** Dice si se puede tocar: el fantasma a ratos no. */
    boolean tangible() {
        return tipo != TipoEsfera.FANTASMA || edad % CICLO_FANTASMA < FANTASMA_SOLIDA;
    }

    /** Dice si al fantasma le queda menos de medio segundo para volverse sólido (se avisa parpadeando). */
    boolean aPuntoDeVolver() {
        return !tangible() && edad % CICLO_FANTASMA > CICLO_FANTASMA - 0.5;
    }

    /** Altura a la que bota sobre el suelo. */
    double alturaBote() {
        return switch (tipo) {
            case REINA -> ALTURA_BOTE_REINA;
            case GOMA -> ALTURAS_BOTE[tamano] * 1.35;
            case ACERO -> ALTURAS_BOTE[tamano] * 0.75;
            default -> ALTURAS_BOTE[tamano];
        };
    }

    /** Daño para el dibujo: 0 intacta, casi 1 a punto de romperse. */
    double dano() {
        return 1.0 - (double) vida / vidaInicial;
    }
}
