package gimberpang.arte;

import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;

/** Fondo de la ciudad al anochecer: rascacielos, ventanas que se encienden, neones y tráfico. */
final class FondoCiudad {

    private static final int YO = Mundo.CIUDAD.ordinal();
    private static final Color LUZ = new Color(255, 222, 140);
    private static final double PUENTE = 418;
    /** Lado izquierdo de cada torre cercana y su altura. */
    private static final double[] TORRE_X = {-6, 888};
    private static final double[] TORRE_ALTO = {318, 276};
    private static final double TORRE_ANCHO = 78;

    private FondoCiudad() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, SUELO, new float[] {0f, 0.45f, 0.82f, 1f}, new Color[] {new Color(44, 40, 118),
                new Color(112, 72, 168), new Color(236, 122, 156), new Color(255, 180, 136)});
        Fondos.estrellas(g, 21, 70, 190);
        Fondos.halo(g, 180, 128, 130, new Color(255, 236, 224, 90));
        plano(g, circulo(180, 128, 36), new Color(255, 244, 226));
        plano(g, circulo(168, 118, 7), new Color(236, 216, 214));
        plano(g, circulo(192, 140, 5), new Color(236, 216, 214));
        plano(g, circulo(194, 116, 3), new Color(236, 216, 214));

        edificios(g, 1, 130, 250, new Color(132, 92, 178), alfa(LUZ, 0.28));
        edificios(g, 2, 70, 170, new Color(96, 70, 152), alfa(LUZ, 0.6));
        Fondos.franja(g, 380, SUELO, new float[] {0f, 1f},
                new Color[] {new Color(255, 170, 150, 0), new Color(255, 170, 150, 70)});

        Color hormigon = new Color(70, 54, 124);
        plano(g, new Rectangle2D.Double(0, PUENTE, ANCHO, 9), hormigon);
        plano(g, new Rectangle2D.Double(0, PUENTE - 3, ANCHO, 3), new Color(110, 88, 166));
        for (double x = 60; x < ANCHO; x += 140) {
            plano(g, new Rectangle2D.Double(x, PUENTE + 9, 12, SUELO - PUENTE), hormigon);
            plano(g, new Rectangle2D.Double(x - 6, PUENTE + 9, 24, 6), hormigon);
        }

        for (int i = 0; i < 2; i++) {
            double x = TORRE_X[i];
            double arriba = SUELO - TORRE_ALTO[i];
            plano(g, new Rectangle2D.Double(x, arriba, TORRE_ANCHO, TORRE_ALTO[i]), new Color(48, 38, 98));
            plano(g, new Rectangle2D.Double(x, arriba, TORRE_ANCHO, 6), new Color(86, 70, 150));
            plano(g, new Rectangle2D.Double(x + 14, arriba - 16, 30, 16), new Color(48, 38, 98));
            trazo(g, linea(x + 29, arriba - 16, x + 29, arriba - 46), new Color(48, 38, 98), 2.4);
            for (int k = 0; k < celdas(i); k++) {
                plano(g, ventana(i, k), new Color(34, 28, 76));
            }
        }

        Fondos.suelo(g, new Color(76, 70, 122), new Color(36, 32, 70), new Color(158, 148, 214));
        for (double x = 0; x < ANCHO; x += 48) {
            plano(g, new Rectangle2D.Double(x, SUELO + 4, 1.5, 10), new Color(40, 36, 80));
        }
        plano(g, new Rectangle2D.Double(0, SUELO + 14, ANCHO, 2), new Color(40, 36, 80));
        for (double x = 20; x < ANCHO; x += 96) {
            plano(g, caja(x, SUELO + 36, 46, 5, 2), new Color(255, 226, 150, 170));
        }
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        Lienzos.estampar(g, nube(), Fondos.cruce(t * 5 + 200, 300), 96);
        Lienzos.estampar(g, nube(), Fondos.cruce(t * 8 + 760, 300), 176);

        for (int i = 0; i < 10; i++) {
            boolean ida = i % 2 == 0;
            double x = Fondos.cruce((ida ? 1 : -1) * t * (70 + azar(800 + i) * 50) + azar(820 + i) * 1000, 12);
            Color faro = ida ? new Color(255, 250, 220) : new Color(255, 90, 90);
            Fondos.mota(g, x, PUENTE - 5, 4.5, alfa(faro, 0.28));
            Fondos.mota(g, x, PUENTE - 5, 1.8, faro);
        }

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < celdas(i); k++) {
                int cual = i * 500 + k;
                double cambio = Math.floor(t * 0.35 + azar(cual) * 9);
                if (azar(cual * 7 + (int) cambio) < 0.55) {
                    plano(g, ventana(i, k), azar(cual + 77) < 0.2 ? new Color(150, 236, 255) : LUZ);
                }
            }
            double punta = SUELO - TORRE_ALTO[i] - 46;
            double parpadeo = Math.sin(t * 3 + i * 2) > 0.3 ? 1 : 0.15;
            Fondos.mota(g, TORRE_X[i] + 29, punta, 7, alfa(new Color(255, 70, 80), 0.3 * parpadeo));
            Fondos.mota(g, TORRE_X[i] + 29, punta, 2.4, alfa(new Color(255, 110, 110), parpadeo));
        }

        double fallo = azar((int) (t * 9)) < 0.07 ? 0.35 : 1;
        Fondos.velado(g, neon(0), TORRE_X[0] + 96, 236, 1, (0.8 + 0.2 * Math.sin(t * 3.1)) * fallo);
        Fondos.velado(g, neon(1), TORRE_X[1] - 18, 270, 1, 0.78 + 0.22 * Math.sin(t * 2.3 + 2));
    }

    // ------------------------------------------------------------ piezas

    private static void edificios(Graphics2D g, int semilla, double altoMin, double altoMax, Color color, Color luz) {
        double x = -14;
        for (int n = semilla * 1000; x < ANCHO; n++) {
            double ancho = 44 + azar(n) * 46;
            double alto = altoMin + azar(n + 400) * (altoMax - altoMin);
            double arriba = SUELO - alto;
            plano(g, new Rectangle2D.Double(x, arriba, ancho, alto), color);
            if (azar(n + 800) < 0.5) {
                plano(g, new Rectangle2D.Double(x + ancho * 0.2, arriba - 12, ancho * 0.5, 12), color);
                trazo(g, linea(x + ancho * 0.45, arriba - 12, x + ancho * 0.45, arriba - 34), color, 1.8);
            }
            for (double vy = arriba + 10; vy < SUELO - 12; vy += 15) {
                for (double vx = x + 7; vx < x + ancho - 9; vx += 12) {
                    if (azar((int) (vx * 13 + vy * 7) + n) < 0.42) {
                        plano(g, new Rectangle2D.Double(vx, vy, 5.5, 8), luz);
                    }
                }
            }
            x += ancho + azar(n + 1200) * 8;
        }
    }

    /** Número de ventanas de una torre cercana. */
    private static int celdas(int torre) {
        return 4 * (int) ((TORRE_ALTO[torre] - 30) / 22);
    }

    private static Shape ventana(int torre, int cual) {
        return new Rectangle2D.Double(TORRE_X[torre] + 10 + (cual % 4) * 16, SUELO - TORRE_ALTO[torre] + 18
                + (cual / 4) * 22, 10, 13);
    }

    private static Sello nube() {
        return Fondos.suelto(YO, 1, 300, 46, g -> Fondos.nube(g, 290, 44, new Color(255, 190, 200, 70)));
    }

    private static Sello neon(int numero) {
        Color tubo = numero == 0 ? new Color(255, 96, 200) : new Color(90, 236, 255);
        return Fondos.suelto(YO, 2 + numero, 64, 150, g -> {
            plano(g, caja(-7, -66, 14, 132, 3), new Color(40, 30, 86));
            for (int pasada = 0; pasada < 2; pasada++) {
                Color color = pasada == 0 ? alfa(tubo, 0.3) : claro(tubo, 0.35);
                double grosor = pasada == 0 ? 8 : 2.4;
                trazo(g, caja(-20, -58, 40, 116, 9), color, grosor);
                trazo(g, estrella(0, -34, 12, 5, 5, 0), color, grosor);
                trazo(g, circulo(0, 0, 9), color, grosor);
                trazo(g, linea(0, 22, 0, 44, -8, 36, 0, 44, 8, 36), color, grosor);
            }
        });
    }
}
