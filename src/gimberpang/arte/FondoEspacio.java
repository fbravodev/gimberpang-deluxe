package gimberpang.arte;

import static gimberpang.arte.Fondos.ALTO;
import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.ciclo;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.redondo;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Rectangle2D;

/** Fondo del espacio: nebulosas, planeta con anillos, base lunar, estrellas fugaces y un satélite. */
final class FondoEspacio {

    private static final int YO = Mundo.ESPACIO.ordinal();
    private static final Color BLANCO = Color.WHITE;
    private static final double PLANETA_X = 176;
    private static final double PLANETA_Y = 158;
    private static final double PLANETA_R = 58;
    private static final double INCLINADO = -0.32;
    private static final Color CIAN = new Color(120, 240, 255);

    private FondoEspacio() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, ALTO, new float[] {0f, 0.55f, 1f},
                new Color[] {new Color(16, 14, 52), new Color(40, 28, 96), new Color(84, 46, 132)});
        Fondos.halo(g, 300, 230, 300, new Color(130, 70, 220, 90));
        Fondos.halo(g, 700, 300, 320, new Color(40, 160, 210, 80));
        Fondos.halo(g, 560, 110, 200, new Color(236, 90, 170, 70));
        Fondos.estrellas(g, 51, 230, SUELO);

        Graphics2D c = copia(g);
        c.translate(PLANETA_X, PLANETA_Y);
        c.rotate(INCLINADO);
        Shape anillo = new Arc2D.Double(-104, -24, 208, 48, 0, 180, Arc2D.OPEN);
        trazo(c, anillo, new Color(255, 214, 170, 170), 9);
        trazo(c, anillo, new Color(236, 150, 150, 200), 3);
        Shape disco = circulo(0, 0, PLANETA_R);
        redondo(c, disco, -22, -24, PLANETA_R * 1.7, new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(255, 206, 140), new Color(226, 112, 110), new Color(96, 44, 110)});
        Graphics2D bandas = copia(c);
        bandas.clip(disco);
        plano(bandas, ovalo(0, -20, 70, 7), new Color(255, 232, 190, 90));
        plano(bandas, ovalo(0, 6, 70, 5), new Color(150, 60, 100, 90));
        plano(bandas, ovalo(0, 28, 70, 8), new Color(255, 190, 150, 70));
        bandas.dispose();
        anillo = new Arc2D.Double(-104, -24, 208, 48, 180, 180, Arc2D.OPEN);
        trazo(c, anillo, new Color(255, 224, 186, 220), 9);
        trazo(c, anillo, new Color(240, 160, 156), 3);
        c.dispose();

        redondo(g, circulo(806, 122, 25), 798, 114, 42, new float[] {0f, 1f},
                new Color[] {new Color(214, 226, 250), new Color(110, 120, 190)});
        plano(g, circulo(798, 116, 5), new Color(150, 162, 214));
        plano(g, circulo(814, 130, 7), new Color(150, 162, 214));
        plano(g, circulo(812, 110, 3), new Color(150, 162, 214));

        Shape luna = ovalo(ANCHO / 2, SUELO + 250, 980, 322);
        pieza(g, luna, new Color(126, 112, 190), new Color(60, 48, 120), 0);
        trazo(g, new Arc2D.Double(ANCHO / 2 - 980, SUELO - 72, 1960, 644, 40, 100, Arc2D.OPEN),
                new Color(176, 164, 232), 2.4);
        for (int i = 0; i < 9; i++) {
            double x = 60 + i * 104 + azar(1400 + i) * 40;
            double y = 428 + azar(1420 + i) * 34 + Math.abs(x - ANCHO / 2) * 0.05;
            double ancho = 14 + azar(1440 + i) * 22;
            plano(g, ovalo(x, y, ancho, ancho * 0.28), new Color(70, 58, 136));
            plano(g, ovalo(x, y + 1.5, ancho * 0.8, ancho * 0.2), new Color(98, 86, 166));
        }
        base(g, 690, 420);

        Fondos.suelo(g, new Color(98, 106, 158), new Color(40, 42, 86), new Color(178, 196, 255));
        for (double x = 0; x < ANCHO; x += 80) {
            plano(g, new Rectangle2D.Double(x, SUELO + 4, 2, ALTO - SUELO), new Color(52, 56, 104));
            plano(g, circulo(x + 10, SUELO + 26, 2), new Color(140, 150, 204));
            plano(g, circulo(x + 70, SUELO + 26, 2), new Color(140, 150, 204));
            plano(g, luz(x), new Color(40, 70, 110));
        }
        plano(g, new Rectangle2D.Double(0, SUELO + 38, ANCHO, 2), new Color(52, 56, 104));
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        for (int i = 0; i < 26; i++) {
            double x = Fondos.cruce(azar(1500 + i) * ANCHO - t * (3 + azar(1520 + i) * 8), 4);
            Fondos.mota(g, x, 52 + azar(1540 + i) * 360, 0.7 + azar(1560 + i), alfa(BLANCO, 0.5 + azar(1580 + i) * 0.4));
        }
        for (int i = 0; i < 14; i++) {
            Fondos.titilar(g, azar(1600 + i) * ANCHO, 56 + azar(1620 + i) * 330, 6, t * 0.5 + azar(1640 + i));
        }

        double vuelta = t / 3.5;
        double p = ciclo(vuelta) / 0.2;
        if (p < 1) {
            int cual = (int) Math.floor(vuelta);
            double x = 120 + azar(1660 + cual) * 600 + p * 260;
            double y = 60 + azar(1680 + cual) * 120 + p * 110;
            trazo(g, linea(x - 60, y - 25.4, x, y), alfa(BLANCO, (1 - p) * 0.45), 1.6);
            trazo(g, linea(x - 22, y - 9.3, x, y), alfa(BLANCO, 1 - p), 2.4);
        }

        double a = t * 0.5;
        double dx = Math.cos(a) * 104;
        double dy = Math.sin(a) * 24;
        if (dy > 0 || Math.abs(dx) > PLANETA_R) {
            double x = PLANETA_X + dx * Math.cos(INCLINADO) - dy * Math.sin(INCLINADO);
            double y = PLANETA_Y + dx * Math.sin(INCLINADO) + dy * Math.cos(INCLINADO);
            Fondos.mota(g, x, y, 5, new Color(224, 232, 255));
            Fondos.mota(g, x + 1.4, y + 1.2, 3.4, new Color(170, 180, 230));
        }

        double sx = Fondos.cruce(t * 16 + 400, 60);
        Lienzos.estampar(g, satelite(), sx, 84 + Math.sin(t * 0.3) * 10, Math.sin(t * 0.5) * 0.12 - 0.2, 1, 1);

        int encendida = (int) (t * 6) % 12;
        for (int i = 0; i < 12; i++) {
            if (i == encendida || i == (encendida + 11) % 12) {
                plano(g, luz(i * 80), i == encendida ? CIAN : alfa(CIAN, 0.5));
            }
        }
        if (Math.sin(t * 2.6) > 0) {
            Fondos.mota(g, 716, 371, 5, alfa(new Color(255, 80, 90), 0.35));
            Fondos.mota(g, 716, 371, 2, new Color(255, 120, 120));
        }
    }

    // ------------------------------------------------------------ piezas

    /** Luz del suelo de la plataforma que empieza en x. */
    private static Shape luz(double x) {
        return caja(x + 28, SUELO + 9, 24, 5, 2.5);
    }

    private static void base(Graphics2D g, double x, double y) {
        Color casco = new Color(86, 78, 156);
        plano(g, mancha(x - 30, y + 8, x - 28, y - 20, x + 28, y - 20, x + 30, y + 8), casco);
        plano(g, caja(x + 24, y - 8, 46, 16, 6), casco);
        plano(g, caja(x - 56, y - 2, 30, 10, 4), casco);
        trazo(g, linea(x + 26, y - 14, x + 26, y - 48), casco, 2.2);
        trazo(g, new Arc2D.Double(x - 62, y - 26, 22, 22, 200, 180, Arc2D.CHORD), casco, 2.2);
        trazo(g, linea(x - 51, y - 15, x - 46, y - 2), casco, 2.2);
        for (int i = 0; i < 4; i++) {
            plano(g, caja(x - 18 + i * 10, y - 10, 6, 6, 2), i == 2 ? new Color(60, 54, 120) : new Color(255, 228, 150));
        }
        plano(g, caja(x + 34, y - 4, 8, 5, 2), CIAN);
        plano(g, caja(x + 48, y - 4, 8, 5, 2), CIAN);
    }

    private static Sello satelite() {
        return Fondos.suelto(YO, 1, 60, 26, g -> {
            plano(g, caja(-26, -6, 18, 12, 1.5), new Color(70, 120, 220));
            plano(g, caja(8, -6, 18, 12, 1.5), new Color(70, 120, 220));
            trazo(g, linea(-17, -6, -17, 6, 17, 6, 17, -6), new Color(150, 190, 255), 0.8);
            plano(g, caja(-8, -5, 16, 10, 3), new Color(214, 220, 240));
            plano(g, circulo(0, 0, 2.6), new Color(255, 214, 110));
            trazo(g, linea(0, -5, 0, -11), new Color(214, 220, 240), 1.2);
        });
    }
}
