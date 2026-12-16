package gimberpang.juego;

import gimberpang.comun.TipoBloque;
import gimberpang.comun.TipoEsfera;

import java.util.ArrayList;
import java.util.List;

/** Disposición fija de un nivel de la aventura: tiempo, esferas iniciales y bloques. */
final class Nivel {
    static final double ALTO_BLOQUE = 20;

    /** Una esfera con la que empieza el nivel. */
    record EsferaInicial(TipoEsfera tipo, int tamano, double x, double y, int direccion) {
    }

    /** Un bloque del nivel. */
    record BloqueInicial(TipoBloque tipo, double x, double y, double ancho) {
    }

    final int tiempo;
    final List<EsferaInicial> esferas = new ArrayList<>();
    final List<BloqueInicial> bloques = new ArrayList<>();

    Nivel(int tiempo) {
        this.tiempo = tiempo;
    }

    Nivel esfera(TipoEsfera tipo, int tamano, double x, double y, int direccion) {
        esferas.add(new EsferaInicial(tipo, tamano, x, y, direccion));
        return this;
    }

    Nivel solido(double x, double y, double ancho) {
        bloques.add(new BloqueInicial(TipoBloque.SOLIDO, x, y, ancho));
        return this;
    }

    Nivel fragil(double x, double y, double ancho) {
        bloques.add(new BloqueInicial(TipoBloque.FRAGIL, x, y, ancho));
        return this;
    }
}
