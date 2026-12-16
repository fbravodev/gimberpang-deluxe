package gimberpang.arte;

import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** Fondo del glaciar: picos helados, aurora, estrellas, cristales de hielo y nieve que cae. */
final class FondoGlaciar {

    private static final int YO = Mundo.GLACIAR.ordinal();
    private static final Color BLANCO = Color.WHITE;
    private static final Color[] AURORA = {new Color(110, 255, 180), new Color(150, 140, 255),
        new Color(255, 130, 210)};

    private FondoGlaciar() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, SUELO, new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(26, 40, 104), new Color(52, 116, 176), new Color(184, 230, 244)});
        Fondos.estrellas(g, 41, 100, 230);
        sierra(g, 41, 372, 150, 250, new Color(226, 240, 252), new Color(118, 170, 220));
        sierra(g, 42, 424, 92, 170, new Color(244, 250, 255), new Color(140, 192, 232));
        Fondos.franja(g, 400, SUELO, new float[] {0f, 1f},
                new Color[] {new Color(220, 244, 255, 0), new Color(220, 244, 255, 150)});
        plano(g, Fondos.montes(43, 462, 16, 200, false), new Color(232, 246, 255));
        iglu(g, 742, 462);

        cristal(g, 34, 150, 1);
        cristal(g, 76, 84, 0.62);
        cristal(g, 928, 128, -1);
        cristal(g, 884, 70, -0.6);

        Fondos.suelo(g, new Color(238, 249, 255), new Color(146, 198, 234), BLANCO);
        for (int i = 0; i < 22; i++) {
            double x = i * 45 + azar(1200 + i) * 20;
            double largo = 8 + azar(1220 + i) * 16;
            plano(g, poligono(x - 4, SUELO + 4, x + 4, SUELO + 4, x, SUELO + 4 + largo), new Color(206, 234, 250));
        }
        for (int i = 0; i < 9; i++) {
            double x = 40 + i * 104 + azar(1240 + i) * 30;
            trazo(g, linea(x, SUELO + 30, x + 22, SUELO + 40, x + 16, SUELO + 52, x + 38, SUELO + 60),
                    new Color(120, 176, 220, 150), 1.4);
        }
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        for (int i = 0; i < 3; i++) {
            double x = 190 + i * 290 + Math.sin(t * 0.21 + i * 2.2) * 70;
            double fuerza = 0.62 + 0.3 * Math.sin(t * 0.6 + i * 1.9);
            Fondos.velado(g, cortina(i), x, 168 + i * 12, 1, fuerza);
            Fondos.velado(g, cortina((i + 1) % 3), x + 60 - Math.sin(t * 0.33 + i) * 90, 150, 1, 1 - fuerza);
        }
        for (int i = 0; i < 10; i++) {
            Fondos.titilar(g, azar(1260 + i) * ANCHO, 56 + azar(1280 + i) * 150, 5, t * 0.5 + azar(1300 + i));
        }
        for (int i = 0; i < 48; i++) {
            double cerca = i % 3 == 0 ? 1 : 0.55;
            double y = (t * (34 + azar(1320 + i) * 26) * cerca + azar(1340 + i) * SUELO) % SUELO;
            double x = Fondos.cruce(azar(1360 + i) * ANCHO + t * 9 * cerca + Math.sin(t * 1.1 + i) * 12, 8);
            Fondos.mota(g, x, y, (1.1 + azar(1380 + i) * 1.3) * cerca * 1.4, alfa(BLANCO, 0.55 + 0.4 * cerca));
        }
        Fondos.titilar(g, 40, 372, 8, t * 0.45);
        Fondos.titilar(g, 922, 392, 7, t * 0.45 + 0.5);
        Fondos.titilar(g, 78, 416, 5, t * 0.6 + 0.3);
    }

    // ------------------------------------------------------------ piezas

    /** Sierra nevada: cada pico tiene una cara en sombra. */
    private static void sierra(Graphics2D g, int semilla, double base, double alto, double paso, Color nieve,
                               Color roca) {
        Path2D perfil = Fondos.montes(semilla, base, alto, paso, true);
        pieza(g, perfil, nieve, roca, 0);
        Graphics2D c = copia(g);
        c.clip(perfil);
        c.translate(paso * 0.16, alto * 0.1);
        plano(c, perfil, new Color(70, 120, 190, 70));
        c.dispose();
    }

    private static void cristal(Graphics2D g, double x, double alto, double lado) {
        double ancho = alto * 0.2;
        Path2D cuerpo = poligono(x - ancho, SUELO + 2, x - ancho * 0.8, SUELO - alto * 0.7, x + lado * ancho * 0.2,
                SUELO - alto, x + ancho * 0.9, SUELO - alto * 0.74, x + ancho, SUELO + 2);
        pieza(g, cuerpo, new Color(214, 244, 255), new Color(120, 190, 236), 0);
        plano(g, poligono(x + lado * ancho * 0.2, SUELO - alto, x + lado * ancho * 0.9, SUELO - alto * 0.74,
                x + lado * ancho, SUELO + 2, x + lado * ancho * 0.15, SUELO + 2), new Color(96, 160, 220, 120));
        trazo(g, linea(x + lado * ancho * 0.2, SUELO - alto, x + lado * ancho * 0.15, SUELO), alfa(BLANCO, 0.7), 1.2);
    }

    private static void iglu(Graphics2D g, double x, double base) {
        Path2D cupula = mancha(x - 26, base, x - 24, base - 26, x + 24, base - 26, x + 26, base);
        pieza(g, cupula, BLANCO, new Color(176, 216, 240), 0);
        Graphics2D c = copia(g);
        c.clip(cupula);
        for (int i = 1; i < 4; i++) {
            trazo(c, linea(x - 30, base - i * 6.5, x + 30, base - i * 6.5), new Color(150, 198, 230), 1);
            for (int k = 0; k < 6; k++) {
                double vx = x - 28 + k * 11 + (i % 2) * 5.5;
                trazo(c, linea(vx, base - i * 6.5, vx, base - i * 6.5 + 6.5), new Color(150, 198, 230), 1);
            }
        }
        c.dispose();
        plano(g, mancha(x - 7, base, x - 6, base - 11, x + 6, base - 11, x + 7, base), new Color(60, 100, 160));
        plano(g, ovalo(x, base + 1, 34, 3), new Color(206, 232, 248));
    }

    private static Sello cortina(int numero) {
        return Fondos.suelto(YO, 1 + numero, 360, 220, g -> {
            Color tono = AURORA[numero];
            for (int i = 0; i < 60; i++) {
                double x = -180 + i * 6;
                double onda = Math.sin(i * 0.33 + numero) * 0.5 + Math.sin(i * 0.11 + numero * 2) * 0.5;
                double fuerza = (0.35 + 0.65 * Math.abs(onda)) * Math.sin(Math.PI * i / 59.0);
                double arriba = -96 + onda * 26;
                g.setPaint(new LinearGradientPaint(0f, (float) arriba, 0f, (float) arriba + 190,
                        new float[] {0f, 0.28f, 1f},
                        new Color[] {alfa(tono, 0), alfa(tono, 0.95 * fuerza), alfa(tono, 0)}));
                g.fill(new Rectangle2D.Double(x, arriba, 6.4, 190));
            }
        });
    }
}
