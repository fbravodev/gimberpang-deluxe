package gimberpang.juego;

import gimberpang.comun.TipoObjeto;

/** Los poderes activos y el tiempo que les queda. */
final class Poderes {
    private final double[] restante = new double[TipoObjeto.values().length];

    /** Segundos que dura un poder; el escudo dura hasta el golpe y la dinamita es instantánea. */
    static double duracion(TipoObjeto tipo) {
        return switch (tipo) {
            case DISPARO_RAPIDO, IMAN -> 12;
            case DOBLE_ARPON, ARPON_ANCLA, PUNTOS_X2 -> 15;
            case RELOJ -> 4;
            case CAMARA_LENTA, ESTRELLA -> 8;
            case ESCUDO -> 1;
            default -> 0;
        };
    }

    void activar(TipoObjeto tipo) {
        restante[tipo.ordinal()] = duracion(tipo);
    }

    void quitar(TipoObjeto tipo) {
        restante[tipo.ordinal()] = 0;
    }

    boolean activo(TipoObjeto tipo) {
        return restante[tipo.ordinal()] > 0;
    }

    /** Parte del tiempo que le queda, de 0 a 1. */
    double fraccion(TipoObjeto tipo) {
        return restante[tipo.ordinal()] / duracion(tipo);
    }

    void actualizar(double dt) {
        for (TipoObjeto tipo : TipoObjeto.values()) {
            if (tipo != TipoObjeto.ESCUDO) {
                restante[tipo.ordinal()] = Math.max(0, restante[tipo.ordinal()] - dt);
            }
        }
    }
}
