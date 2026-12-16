package gimberpang.arte;

import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.ciclo;
import static gimberpang.arte.Pincel.curva;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mezcla;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Fondo del volcán: cráter que escupe lava, coladas, humo, brasas y ceniza. */
final class FondoVolcan {

    private static final int YO = Mundo.VOLCAN.ordinal();
    private static final double CRATER_X = 612;
    private static final double CRATER_Y = 198;
    private static final double LAGO = 428;
    private static final Color LAVA = new Color(255, 132, 44);
    private static final Color FUEGO = new Color(255, 226, 120);

    private FondoVolcan() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, SUELO, new float[] {0f, 0.45f, 0.8f, 1f}, new Color[] {new Color(52, 30, 60),
                new Color(124, 52, 70), new Color(228, 110, 66), new Color(255, 186, 96)});
        Fondos.halo(g, CRATER_X, CRATER_Y - 20, 260, new Color(255, 150, 70, 110));
        plano(g, Fondos.montes(31, 372, 96, 190, true), new Color(140, 66, 78));

        Path2D cono = poligono(318, SUELO, 430, 330, 540, CRATER_Y, 566, CRATER_Y + 9, 598, CRATER_Y + 2, 634,
                CRATER_Y + 10, 662, CRATER_Y + 3, 686, CRATER_Y, 790, 320, 912, SUELO);
        pieza(g, cono, new Color(112, 56, 72), new Color(70, 38, 58), 0);
        plano(g, poligono(540, CRATER_Y, 566, CRATER_Y + 9, 598, CRATER_Y + 2, 560, 300, 470, 420, 400, SUELO, 318,
                SUELO, 430, 330), new Color(132, 68, 80, 150));
        colada(g, curva(600, CRATER_Y + 4, 590, 250, 610, 300, 580, 360, 596, LAGO + 6), 7);
        colada(g, curva(640, CRATER_Y + 8, 664, 250, 650, 300, 690, 350, 700, LAGO + 6), 5.5);
        colada(g, curva(574, CRATER_Y + 8, 540, 260, 520, 310, 500, 330), 4);
        trazo(g, linea(566, CRATER_Y + 9, 598, CRATER_Y + 2, 634, CRATER_Y + 10, 662, CRATER_Y + 3), FUEGO, 3);

        Fondos.franja(g, LAGO, SUELO, new float[] {0f, 1f}, new Color[] {new Color(255, 196, 90), LAVA});
        plano(g, Fondos.montes(32, 456, 34, 110, true), new Color(64, 36, 54));
        plano(g, Fondos.montes(33, 470, 22, 74, true), new Color(48, 28, 44));

        Fondos.suelo(g, new Color(80, 48, 62), new Color(34, 20, 34), new Color(170, 96, 84));
        for (int i = 0; i < 18; i++) {
            double x = azar(900 + i) * ANCHO;
            double y = SUELO + 20 + azar(920 + i) * 36;
            plano(g, poligono(x - 12, y, x - 4, y - 5, x + 9, y - 3, x + 13, y + 2, x, y + 4),
                    new Color(54, 32, 46));
        }
        trazo(g, grietas(), new Color(160, 60, 40), 2.2);
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        for (int i = 0; i < 4; i++) {
            double p = ciclo(t * 0.045 + i / 4.0);
            double x = CRATER_X + p * 110 + Math.sin(t * 0.4 + i * 2) * 14;
            Fondos.velado(g, humo(), x, CRATER_Y - 14 - p * 170, 0.45 + p * 1.2, Math.min(1, p * 7) * (1 - p) * 0.8);
        }
        Fondos.velado(g, brillo(), CRATER_X, CRATER_Y, 1, 0.55 + 0.35 * Math.sin(t * 2.2));
        for (int i = 0; i < 7; i++) {
            double p = ciclo(t * 0.55 + azar(940 + i));
            double lado = (azar(950 + i + (int) Math.floor(t * 0.55 + azar(940 + i)) * 31) - 0.5) * 2;
            Fondos.mota(g, CRATER_X + lado * p * 74, CRATER_Y - 150 * p + 170 * p * p, 2.6 - p * 1.4,
                    mezcla(FUEGO, LAVA, p));
        }

        Fondos.onda(g, LAGO + 7, 1.5, 150, t * 0.7, alfa(FUEGO, 0.8), 2);
        Fondos.onda(g, LAGO + 17, 2, 210, -t * 0.5, alfa(FUEGO, 0.6), 2.4);

        for (int i = 0; i < 26; i++) {
            double p = ciclo(t * (0.07 + azar(960 + i) * 0.07) + azar(980 + i));
            double x = azar(1000 + i) * ANCHO + Math.sin(t * 1.3 + i) * 22;
            Fondos.mota(g, x, SUELO - p * 440, 1 + azar(1020 + i) * 1.7, alfa(mezcla(FUEGO, LAVA, p), 1 - p));
        }
        for (int i = 0; i < 14; i++) {
            double y = (t * (16 + azar(1040 + i) * 14) + azar(1060 + i) * SUELO) % SUELO;
            double x = Fondos.cruce(azar(1080 + i) * ANCHO - t * 12 + Math.sin(t + i) * 12, 6);
            Fondos.mota(g, x, y, 1.2 + azar(1100 + i) * 1.4, new Color(212, 196, 204, 120));
        }
        Fondos.velado(g, ascuas(), ANCHO / 2, SUELO + 32, 1, 0.45 + 0.4 * Math.sin(t * 1.7));
    }

    // ------------------------------------------------------------ piezas

    private static void colada(Graphics2D g, Path2D camino, double grosor) {
        trazo(g, camino, alfa(LAVA, 0.35), grosor + 6);
        trazo(g, camino, LAVA, grosor);
        trazo(g, camino, FUEGO, grosor * 0.4);
    }

    /** Grietas del suelo, por donde asoma la lava. */
    private static Path2D grietas() {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 9; i++) {
            double x = 40 + i * 108 + azar(1120 + i) * 50;
            double y = SUELO + 12 + azar(1140 + i) * 12;
            double tam = 0.6 + azar(1160 + i) * 0.6;
            double lado = (i % 2 == 0 ? 1 : -1) * tam;
            p.moveTo(x, y);
            p.lineTo(x + 16 * lado, y + 10 * tam);
            p.lineTo(x + 10 * lado, y + 22 * tam);
            p.lineTo(x + 30 * lado, y + 36 * tam);
            p.moveTo(x + 16 * lado, y + 10 * tam);
            p.lineTo(x + 36 * lado, y + 8 * tam);
            p.lineTo(x + 50 * lado, y + 18 * tam);
        }
        return p;
    }

    private static Sello ascuas() {
        return Fondos.suelto(YO, 1, ANCHO, 60, g -> {
            g.translate(-ANCHO / 2, -SUELO - 32);
            trazo(g, grietas(), alfa(LAVA, 0.4), 6);
            trazo(g, grietas(), LAVA, 2.4);
            trazo(g, grietas(), FUEGO, 1);
        });
    }

    private static Sello brillo() {
        return Fondos.suelto(YO, 2, 150, 150, g -> Fondos.halo(g, 0, 0, 74, new Color(255, 214, 120, 210)));
    }

    private static Sello humo() {
        return Fondos.suelto(YO, 3, 150, 90, g -> {
            Fondos.nube(g, 144, 84, new Color(70, 44, 66, 170));
            g.translate(-4, -5);
            Fondos.nube(g, 120, 66, new Color(110, 70, 86, 120));
        });
    }
}
