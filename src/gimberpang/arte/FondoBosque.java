package gimberpang.arte;

import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.curva;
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

/** Fondo del bosque: abetos en la niebla, rayos de sol, hojas, luciérnagas y mariposas. */
final class FondoBosque {

    private static final int YO = Mundo.BOSQUE.ordinal();

    private FondoBosque() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, SUELO, new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(42, 100, 112), new Color(112, 176, 150), new Color(206, 234, 178)});
        Fondos.halo(g, 540, 230, 300, new Color(255, 252, 204, 120));
        plano(g, Fondos.montes(11, 330, 70, 230, false), new Color(128, 186, 160));
        abetos(g, 1, 398, 90, 60, new Color(104, 166, 146));
        plano(g, Fondos.montes(12, 402, 22, 170, false), new Color(96, 158, 136));
        abetos(g, 2, 440, 150, 96, new Color(74, 136, 116));
        Fondos.franja(g, 360, SUELO, new float[] {0f, 1f},
                new Color[] {new Color(220, 244, 200, 0), new Color(220, 244, 200, 130)});
        abetos(g, 3, SUELO + 6, 60, 132, new Color(58, 116, 98));

        plano(g, poligono(400, 0, 500, 0, 330, SUELO, 180, SUELO), new Color(255, 252, 210, 22));
        plano(g, poligono(560, 0, 620, 0, 520, SUELO, 430, SUELO), new Color(255, 252, 210, 18));
        plano(g, poligono(690, 0, 800, 0, 760, SUELO, 610, SUELO), new Color(255, 252, 210, 20));

        tronco(g, 14, 1);
        tronco(g, ANCHO - 14, -1);
        for (int i = 0; i < 16; i++) {
            double lado = i % 2 == 0 ? 1 : 0;
            double x = lado * ANCHO + (lado == 0 ? 1 : -1) * azar(300 + i) * 250;
            double y = 44 + azar(320 + i) * 56 - Math.abs(x - lado * ANCHO) * 0.14;
            plano(g, circulo(x, y, 34 + azar(340 + i) * 26),
                    i % 3 == 0 ? new Color(56, 124, 92) : new Color(40, 100, 82));
        }

        Fondos.suelo(g, new Color(104, 168, 88), new Color(50, 92, 62), new Color(176, 228, 124));
        for (int i = 0; i < 64; i++) {
            double x = i * 15.2 + azar(400 + i) * 8;
            double alto = 4 + azar(420 + i) * 6;
            plano(g, poligono(x - 3, SUELO + 1, x + azar(440 + i) * 4 - 2, SUELO - alto, x + 3, SUELO + 1),
                    new Color(124, 192, 100));
        }
        for (int i = 0; i < 14; i++) {
            double x = azar(460 + i) * ANCHO;
            double y = SUELO + 18 + azar(480 + i) * 34;
            plano(g, ovalo(x, y, 14 + azar(500 + i) * 12, 3), new Color(64, 116, 70, 150));
            plano(g, circulo(x + 6, y - 5, 2.2), i % 2 == 0 ? new Color(255, 236, 130) : new Color(255, 170, 200));
        }
        seta(g, 66, SUELO, 1);
        seta(g, 84, SUELO, 0.6);
        seta(g, 890, SUELO, 0.8);
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        for (int i = 0; i < 14; i++) {
            double caida = 26 + azar(600 + i) * 22;
            double y = (t * caida + azar(620 + i) * 560) % 560 - 40;
            double x = azar(640 + i) * ANCHO + Math.sin(t * 0.9 + i * 1.7) * 44;
            Lienzos.estampar(g, hoja(i % 3), x, y, Math.sin(t * 1.8 + i) * 1.3 + i, 1, 1);
        }
        for (int i = 0; i < 18; i++) {
            double x = azar(700 + i) * ANCHO + Math.sin(t * 0.5 + i * 2.3) * 34;
            double y = 110 + azar(720 + i) * 350 + Math.sin(t * 0.7 + i * 1.1) * 20;
            double brillo = Math.abs(Math.sin(t * 1.2 + i * 1.9));
            Fondos.velado(g, luz(), x, y, 0.55 + azar(740 + i) * 0.6, 0.25 + 0.75 * brillo);
        }
        for (int i = 0; i < 2; i++) {
            double x = 220 + i * 480 + Math.sin(t * 0.33 + i * 4) * 150 + Math.sin(t * 1.9 + i) * 10;
            double y = 250 + i * 60 + Math.sin(t * 0.47 + i * 2) * 70 + Math.sin(t * 2.3) * 7;
            Lienzos.estampar(g, mariposa(i), x, y, Math.sin(t * 0.33 + i * 4) * 0.4,
                    0.25 + 0.75 * Math.abs(Math.sin(t * 11 + i)), 1);
        }
    }

    // ------------------------------------------------------------ piezas

    private static void abetos(Graphics2D g, int semilla, double base, double alto, double paso, Color color) {
        for (double x = -paso / 2; x < ANCHO + paso; x += paso) {
            int n = semilla * 100 + (int) Math.round(x / paso);
            double cx = x + azar(n) * paso * 0.5;
            double h = alto * (0.7 + azar(n + 31) * 0.6);
            plano(g, poligono(cx - h * 0.035, base, cx - h * 0.035, base - h * 0.3, cx + h * 0.035, base - h * 0.3,
                    cx + h * 0.035, base), color);
            for (int k = 0; k < 3; k++) {
                double cima = base - h + k * h * 0.2;
                double ancho = h * (0.15 + k * 0.065);
                plano(g, poligono(cx, cima, cx + ancho, cima + h * 0.42, cx - ancho, cima + h * 0.42), color);
            }
        }
    }

    private static void tronco(Graphics2D g, double x, double lado) {
        pieza(g, poligono(x - lado * 40, -4, x + lado * 18, -4, x + lado * 30, SUELO + 4, x - lado * 40, SUELO + 4),
                new Color(44, 86, 80), new Color(58, 82, 70), 0);
        trazo(g, curva(x + lado * 10, 60, x + lado * 14, 200, x + lado * 12, 330, x + lado * 22, SUELO),
                new Color(84, 128, 100), 3);
        trazo(g, curva(x - lado * 4, 120, x, 240, x - lado * 2, 380), new Color(34, 70, 68), 2.4);
        plano(g, ovalo(x + lado * 4, 300, 6, 10), new Color(28, 58, 60));
        trazo(g, curva(x + lado * 20, 0, x + lado * 38, 70, x + lado * 30, 150), new Color(66, 140, 96), 2.6);
        for (int i = 0; i < 5; i++) {
            plano(g, ovalo(x + lado * (30 + (i % 2) * 8), 34 + i * 26, 6, 3.4), new Color(88, 164, 104));
        }
        plano(g, mancha(x + lado * 22, SUELO + 2, x + lado * 34, SUELO - 22, x + lado * 50, SUELO - 8,
                x + lado * 60, SUELO - 20, x + lado * 66, SUELO + 2), new Color(66, 132, 88));
    }

    private static void seta(Graphics2D g, double x, double base, double tam) {
        plano(g, mancha(x - 3 * tam, base, x - 2.4 * tam, base - 9 * tam, x + 2.4 * tam, base - 9 * tam, x + 3 * tam,
                base), new Color(246, 236, 214));
        plano(g, mancha(x - 10 * tam, base - 8 * tam, x - 8 * tam, base - 18 * tam, x + 8 * tam, base - 18 * tam,
                x + 10 * tam, base - 8 * tam), new Color(226, 86, 86));
        plano(g, circulo(x - 3.5 * tam, base - 13 * tam, 1.7 * tam), Color.WHITE);
        plano(g, circulo(x + 3 * tam, base - 11.5 * tam, 1.3 * tam), Color.WHITE);
    }

    private static Sello hoja(int numero) {
        Color[] tonos = {new Color(255, 176, 70), new Color(214, 226, 96), new Color(240, 120, 80)};
        return Fondos.suelto(YO, 1 + numero, 18, 12, g -> {
            plano(g, mancha(-8, 0, 0, -5, 8, 0, 0, 5), tonos[numero]);
            trazo(g, linea(-7, 0, 7, 0), new Color(120, 80, 40, 150), 0.8);
        });
    }

    private static Sello luz() {
        return Fondos.suelto(YO, 4, 28, 28, g -> {
            Fondos.halo(g, 0, 0, 14, new Color(236, 255, 140, 200));
            plano(g, circulo(0, 0, 2.2), new Color(255, 255, 220));
        });
    }

    private static Sello mariposa(int numero) {
        Color ala = numero == 0 ? new Color(255, 150, 210) : new Color(150, 220, 255);
        return Fondos.suelto(YO, 5 + numero, 22, 18, g -> {
            plano(g, mancha(0, 0, -9, -8, -10, 1, -5, 2), ala);
            plano(g, mancha(0, 0, 9, -8, 10, 1, 5, 2), ala);
            plano(g, mancha(0, 1, -6, 7, -2, 6), Color.WHITE);
            plano(g, mancha(0, 1, 6, 7, 2, 6), Color.WHITE);
            trazo(g, linea(0, -4, 0, 5), new Color(60, 50, 80), 1.6);
        });
    }
}
