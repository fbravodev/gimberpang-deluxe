package gimberpang.juego;

import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

/** Hace aparecer cosas con el tiempo: naves, fruta, manzanas, la esfera dorada y las oleadas. */
final class Generador {

    /** Orden en que se desbloquean los tipos de esfera con las oleadas. */
    private static final TipoEsfera[] ORDEN = {TipoEsfera.NORMAL, TipoEsfera.GOMA, TipoEsfera.HIDRA,
        TipoEsfera.ACERO, TipoEsfera.BOMBA, TipoEsfera.COMETA, TipoEsfera.HIELO, TipoEsfera.FANTASMA};
    private static final double TIEMPO_EXTRA = 20;
    /** Segundos que una esfera recién llegada se queda quieta arriba, para que dé tiempo a verla. */
    private static final double LLEGADA = 1.2;

    private final Partida p;
    private double nave;
    private double fruta;
    private double manzana;
    private double dorada;
    private double extra = TIEMPO_EXTRA;

    Generador(Partida p) {
        this.p = p;
        nave = entre(12, 22);
        fruta = entre(4, 7);
        manzana = p.eleccion.dificultad().manzana;
        dorada = entre(35, 60);
    }

    /** Descuenta los relojes y crea lo que toque. */
    void actualizar(double dt) {
        nave -= dt;
        if (nave <= 0) {
            nave = entre(18, 30);
            crearNave();
        }
        fruta -= dt;
        if (fruta <= 0) {
            fruta = entre(4, 7);
            crearObjeto(fruta(p.azar.nextInt(100)));
        }
        manzana -= dt;
        if (manzana <= 0) {
            manzana = p.eleccion.dificultad().manzana;
            crearObjeto(TipoObjeto.MANZANA);
        }
        dorada -= dt;
        if (dorada <= 0) {
            dorada = entre(40, 70);
            p.nueva(TipoEsfera.DORADA, 1, xAlAzar(), Medidas.TECHO + 30, sentidoAlAzar());
        }
        extra -= dt;
        if (extra <= 0 && p.porOleadas()) {
            extra = TIEMPO_EXTRA;
            TipoEsfera[] tipos = disponibles(p.nivel);
            p.nueva(tipos[p.azar.nextInt(tipos.length)], 1 + p.azar.nextInt(2), xAlAzar(), Medidas.TECHO + 40,
                    sentidoAlAzar()).congelada = LLEGADA;
        }
    }

    /** Crea la oleada número {@code n}: más esferas y más tipos cuanto más alta. Llegan paradas un momento. */
    void oleada(int n) {
        TipoEsfera[] tipos = disponibles(n);
        int cantidad = Math.min(1 + n / 2, 6);
        for (int i = 0; i < cantidad; i++) {
            TipoEsfera tipo = tipos[p.azar.nextInt(tipos.length)];
            int tamano = n == 1 || tipo == TipoEsfera.HIDRA ? 2 : 2 + p.azar.nextInt(2);
            double x = Medidas.ANCHO * (i + 1.0) / (cantidad + 1);
            p.nueva(tipo, tamano, x, Medidas.TECHO + 60 + p.azar.nextInt(50), i % 2 == 0 ? 1 : -1).congelada = LLEGADA;
        }
    }

    private TipoEsfera[] disponibles(int n) {
        TipoEsfera[] tipos = new TipoEsfera[Math.min(n, ORDEN.length)];
        System.arraycopy(ORDEN, 0, tipos, 0, tipos.length);
        return tipos;
    }

    private void crearNave() {
        int suerte = p.azar.nextInt(100);
        TipoNave tipo = suerte < 50 ? TipoNave.AVIONETA : suerte < 80 ? TipoNave.JET : TipoNave.OVNI;
        int direccion = sentidoAlAzar();
        p.naves.add(new Nave(tipo, direccion, direccion > 0 ? -60 : Medidas.ANCHO + 60, 70 + p.azar.nextInt(81)));
        Sonido.efecto(Efecto.NAVE_PASA);
    }

    private void crearObjeto(TipoObjeto tipo) {
        p.objetos.add(new Objeto(tipo, xAlAzar(), Medidas.TECHO + 10));
    }

    /** Fruta según un número del 0 al 99: cereza 40 %, plátano 25 %, uva 18 %, sandía 12 % y gema 5 %. */
    private TipoObjeto fruta(int suerte) {
        return suerte < 40 ? TipoObjeto.CEREZA : suerte < 65 ? TipoObjeto.PLATANO : suerte < 83 ? TipoObjeto.UVA
                : suerte < 95 ? TipoObjeto.SANDIA : TipoObjeto.GEMA;
    }

    private double entre(double minimo, double maximo) {
        return minimo + p.azar.nextDouble() * (maximo - minimo);
    }

    private double xAlAzar() {
        return 60 + p.azar.nextInt(Medidas.ANCHO - 120);
    }

    private int sentidoAlAzar() {
        return p.azar.nextBoolean() ? 1 : -1;
    }
}
