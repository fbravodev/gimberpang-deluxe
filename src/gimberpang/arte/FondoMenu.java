package gimberpang.arte;

import static gimberpang.arte.Fondos.ALTO;
import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.redondo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.TipoEsfera;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/** Fondo de los menús: cielo con rayos, lomas, nubes y pompas de colores que suben. */
final class FondoMenu {

    private static final double CENTRO_X = ANCHO / 2;
    private static final double CENTRO_Y = 210;
    private static final TipoEsfera[] POMPAS = {TipoEsfera.NORMAL, TipoEsfera.DORADA, TipoEsfera.HIDRA,
        TipoEsfera.HIELO, TipoEsfera.GOMA, TipoEsfera.COMETA};

    private FondoMenu() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        redondo(g, new Rectangle2D.Double(0, 0, ANCHO, ALTO), CENTRO_X, CENTRO_Y, 640, new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(126, 214, 255), new Color(76, 124, 238), new Color(66, 52, 168)});
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            plano(g, poligono(CENTRO_X, CENTRO_Y, CENTRO_X + Math.sin(a - 0.1) * 900, CENTRO_Y - Math.cos(a - 0.1) * 900,
                    CENTRO_X + Math.sin(a + 0.1) * 900, CENTRO_Y - Math.cos(a + 0.1) * 900),
                    new Color(255, 255, 255, 16));
        }
        Fondos.halo(g, CENTRO_X, CENTRO_Y, 300, new Color(255, 255, 255, 70));
        Fondos.estrellas(g, 61, 60, ALTO);
        plano(g, Fondos.montes(61, 470, 46, 280, false), new Color(88, 110, 226));
        plano(g, Fondos.montes(62, 500, 34, 210, false), new Color(68, 78, 196));
        plano(g, Fondos.montes(63, 526, 22, 150, false), new Color(54, 52, 158));
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        Lienzos.estampar(g, nube(), Fondos.cruce(t * 10 + 200, 260), 404);
        Lienzos.estampar(g, nube(), Fondos.cruce(t * 6 + 700, 260), 452);
        for (int i = 0; i < 18; i++) {
            double tam = 0.4 + azar(1700 + i) * 0.9;
            double sube = (t * (14 + tam * 22) + azar(1720 + i) * 640) % 640;
            double x = azar(1740 + i) * ANCHO + Math.sin(t * 0.6 + i * 1.3) * 26;
            Fondos.velado(g, pompa(i % POMPAS.length), x, ALTO + 50 - sube, tam, 0.35 + tam * 0.3);
        }
        for (int i = 0; i < 14; i++) {
            Fondos.titilar(g, azar(1760 + i) * ANCHO, azar(1780 + i) * 420, 7, t * 0.45 + azar(1800 + i));
        }
    }

    // ------------------------------------------------------------ piezas

    private static Sello nube() {
        return Fondos.suelto(Fondos.MENU, 1, 260, 80, g -> Fondos.nube(g, 250, 76, new Color(255, 255, 255, 70)));
    }

    private static Sello pompa(int numero) {
        Color color = Esferas.color(POMPAS[numero]);
        return Fondos.suelto(Fondos.MENU, 2 + numero, 84, 84, g -> {
            redondo(g, circulo(0, 0, 40), -12, -14, 62, new float[] {0f, 0.6f, 1f},
                    new Color[] {claro(color, 0.5), color, oscuro(color, 0.35)});
            plano(g, ovalo(-14, -18, 11, 6.5), new Color(255, 255, 255, 170));
            plano(g, circulo(-24, -6, 3), new Color(255, 255, 255, 150));
        });
    }
}
