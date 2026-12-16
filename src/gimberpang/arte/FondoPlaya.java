package gimberpang.arte;

import static gimberpang.arte.Fondos.ANCHO;
import static gimberpang.arte.Fondos.SUELO;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.curva;
import static gimberpang.arte.Pincel.estrella;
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
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** Fondo de la playa: sol, mar con olas, velero, gaviotas y una palmera. */
final class FondoPlaya {

    private static final int YO = Mundo.PLAYA.ordinal();
    private static final Color BLANCO = Color.WHITE;
    private static final double SOL_X = 772;
    private static final double SOL_Y = 150;
    private static final double MAR = 352;
    private static final double COPA_X = 78;
    private static final double COPA_Y = 262;
    private static final Path2D ORILLA = curva(-10, 446, 150, 440, 330, 449, 520, 442, 720, 448, 860, 441, 970, 446);

    private FondoPlaya() {
    }

    /**
     * Pinta lo que no se mueve.
     *
     * @param g lienzo
     */
    static void fijo(Graphics2D g) {
        Fondos.franja(g, 0, MAR, new float[] {0f, 0.6f, 1f},
                new Color[] {new Color(64, 156, 232), new Color(134, 206, 242), new Color(255, 238, 200)});
        Fondos.halo(g, SOL_X, SOL_Y, 200, new Color(255, 250, 204, 130));
        plano(g, circulo(SOL_X, SOL_Y, 54), new Color(255, 240, 160));
        plano(g, circulo(SOL_X, SOL_Y, 45), new Color(255, 250, 216));
        plano(g, Fondos.montes(3, MAR + 2, 30, 210, false), new Color(150, 198, 226));
        islote(g, 250, 0.9);
        islote(g, 610, 0.6);

        Fondos.franja(g, MAR, SUELO, new float[] {0f, 1f},
                new Color[] {new Color(84, 204, 218), new Color(30, 134, 196)});
        plano(g, new Rectangle2D.Double(0, MAR, ANCHO, 2), alfa(BLANCO, 0.55));
        for (int i = 0; i < 9; i++) {
            double ancho = 44 - i * 3.6;
            plano(g, ovalo(SOL_X + (azar(40 + i) - 0.5) * 22, MAR + 8 + i * 9, ancho, 1.7),
                    alfa(new Color(255, 250, 210), 0.5 - i * 0.04));
        }

        Path2D arena = new Path2D.Double(ORILLA);
        arena.lineTo(970, SUELO);
        arena.lineTo(-10, SUELO);
        arena.closePath();
        pieza(g, arena, new Color(255, 236, 176), new Color(240, 206, 140), 0);
        trazo(g, ORILLA, new Color(226, 196, 140), 5);
        sombrilla(g, 842, 463);
        tronco(g);

        Fondos.suelo(g, new Color(246, 216, 146), new Color(212, 166, 104), new Color(255, 242, 196));
        for (int i = 0; i < 26; i++) {
            double x = azar(90 + i) * ANCHO;
            double y = SUELO + 14 + azar(140 + i) * 40;
            trazo(g, curva(x - 9, y, x, y - 2.5, x + 9, y), new Color(196, 150, 92, 110), 1.4);
        }
        plano(g, estrella(150, 512, 10, 4.4, 5, 0.3), new Color(255, 130, 96));
        plano(g, circulo(150, 512, 2.2), new Color(255, 190, 150));
        plano(g, mancha(690, 518, 698, 504, 712, 504, 720, 518, 705, 523), new Color(255, 214, 220));
        trazo(g, linea(705, 522, 700, 508, 705, 522, 705, 506, 705, 522, 711, 508), new Color(226, 150, 170), 1.2);
    }

    /**
     * Pinta lo que se mueve.
     *
     * @param g lienzo
     * @param t tiempo en segundos
     */
    static void vivo(Graphics2D g, double t) {
        Lienzos.estampar(g, rayos(), SOL_X, SOL_Y, t * 0.07, 1, 1);
        Lienzos.estampar(g, nube(1, 190, 60), Fondos.cruce(t * 7 + 300, 190), 96);
        Lienzos.estampar(g, nube(2, 130, 42), Fondos.cruce(t * 12 + 820, 130), 150);
        Lienzos.estampar(g, nube(3, 240, 74), Fondos.cruce(t * 4 + 40, 240), 214);

        velero(g, Fondos.cruce(t * 9 + 500, 60), MAR + 3 + Math.sin(t * 1.4) * 1.2, Math.sin(t * 1.4) * 0.05);
        for (int i = 0; i < 4; i++) {
            double sentido = i % 2 == 0 ? 1 : -1;
            Fondos.onda(g, MAR + 18 + i * 21, 1.4 + i * 0.5, 110 + i * 46, sentido * t * (0.9 + i * 0.2),
                    alfa(BLANCO, 0.30 + i * 0.07), 1.4 + i * 0.5);
        }
        for (int i = 0; i < 12; i++) {
            Fondos.titilar(g, azar(200 + i) * ANCHO, MAR + 8 + azar(230 + i) * 76, 4.5, t * 0.6 + azar(260 + i));
        }

        Graphics2D espuma = copia(g);
        espuma.translate(Math.sin(t * 0.8) * 5, Math.sin(t * 1.1) * 2.6 - 1);
        trazo(espuma, ORILLA, alfa(BLANCO, 0.85), 3.4);
        espuma.dispose();

        for (int i = 0; i < 3; i++) {
            double x = Fondos.cruce(t * (22 + i * 7) + i * 370, 30);
            double y = 104 + i * 34 + Math.sin(t * 0.9 + i * 2) * 9;
            double ala = 3.2 + Math.sin(t * 7 + i * 2.1) * 2.6;
            trazo(g, linea(x - 7.5, y - ala, x - 2.5, y - 1, x, y + 0.8, x + 2.5, y - 1, x + 7.5, y - ala),
                    new Color(70, 96, 136), 1.7);
        }
        Lienzos.estampar(g, copa(), COPA_X, COPA_Y, Math.sin(t * 1.1) * 0.045, 1, 1);
    }

    // ------------------------------------------------------------ piezas

    private static void islote(Graphics2D g, double x, double tam) {
        plano(g, ovalo(x, MAR + 2, 58 * tam, 10 * tam), new Color(118, 180, 196));
        for (int i = 0; i < 2; i++) {
            double px = x - 14 * tam + i * 26 * tam;
            double alto = (26 - i * 7) * tam;
            trazo(g, curva(px, MAR - 6 * tam, px + 3 * tam, MAR - 6 * tam - alto), new Color(104, 160, 170), 2.2 * tam);
            for (int k = 0; k < 5; k++) {
                double a = -1.3 + k * 0.65;
                trazo(g, curva(px + 3 * tam, MAR - 6 * tam - alto, px + 3 * tam + Math.sin(a) * 9 * tam,
                                MAR - 9 * tam - alto - Math.cos(a) * 3 * tam, px + 3 * tam + Math.sin(a) * 15 * tam,
                                MAR - 3 * tam - alto - Math.cos(a) * 2 * tam),
                        new Color(96, 168, 160), 2 * tam);
            }
        }
    }

    private static void sombrilla(Graphics2D g, double x, double y) {
        plano(g, ovalo(x + 4, y + 1, 20, 3), new Color(214, 182, 122));
        trazo(g, linea(x, y, x + 5, y - 30), new Color(150, 120, 100), 2);
        Path2D tela = mancha(x - 17, y - 24, x - 12, y - 38, x + 6, y - 42, x + 24, y - 34, x + 26, y - 20, x + 5, y - 30);
        plano(g, tela, new Color(255, 110, 110));
        Graphics2D c = copia(g);
        c.clip(tela);
        trazo(c, linea(x - 7, y - 24, x + 2, y - 44), BLANCO, 5);
        trazo(c, linea(x + 13, y - 22, x + 12, y - 46), BLANCO, 5);
        c.dispose();
        plano(g, mancha(x - 24, y + 1, x - 24, y - 3, x - 6, y - 4, x - 5, y + 1), new Color(110, 200, 236));
    }

    private static void tronco(Graphics2D g) {
        Path2D eje = curva(22, SUELO + 2, 30, 400, 52, 320, COPA_X, COPA_Y);
        trazo(g, eje, new Color(150, 104, 76), 17);
        trazo(g, eje, new Color(188, 138, 96), 11);
        for (int i = 0; i < 11; i++) {
            double f = i / 11.0;
            double x = 24 + f * f * 52;
            double y = SUELO - 8 - f * 196;
            trazo(g, linea(x - 7, y + 2, x + 7, y - 2), new Color(140, 96, 70), 1.8);
        }
        plano(g, ovalo(24, SUELO - 1, 26, 5), new Color(232, 200, 138));
    }

    private static Sello copa() {
        return Fondos.suelto(YO, 1, 190, 150, g -> {
            for (int i = 0; i < 7; i++) {
                double a = -1.9 + i * 0.63;
                double largo = 78 - Math.abs(i - 3) * 5;
                double px = Math.sin(a) * largo;
                double py = -Math.cos(a) * largo * 0.42 + 26;
                Path2D hoja = new Path2D.Double();
                hoja.moveTo(0, 0);
                hoja.quadTo(px * 0.45, py - 46, px, py);
                hoja.quadTo(px * 0.5, py - 22, 0, 6);
                hoja.closePath();
                plano(g, hoja, i % 2 == 0 ? new Color(52, 158, 110) : new Color(74, 184, 118));
                trazo(g, curva(0, 2, px * 0.47, py - 33, px * 0.96, py - 1), new Color(36, 128, 98), 1.3);
            }
            plano(g, circulo(-5, 6, 6), new Color(150, 100, 70));
            plano(g, circulo(6, 8, 6), new Color(170, 118, 80));
        });
    }

    private static Sello rayos() {
        return Fondos.suelto(YO, 2, 300, 300, g -> {
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                double largo = i % 2 == 0 ? 148 : 112;
                plano(g, poligono(Math.sin(a - 0.07) * 62, -Math.cos(a - 0.07) * 62, Math.sin(a) * largo,
                        -Math.cos(a) * largo, Math.sin(a + 0.07) * 62, -Math.cos(a + 0.07) * 62),
                        new Color(255, 252, 214, 70));
            }
        });
    }

    private static Sello nube(int numero, double ancho, double alto) {
        return Fondos.suelto(YO, 2 + numero, ancho, alto, g -> {
            g.translate(0, alto * 0.06);
            Fondos.nube(g, ancho * 0.96, alto * 0.9, new Color(214, 236, 250, 200));
            g.translate(0, -alto * 0.08);
            Fondos.nube(g, ancho * 0.92, alto * 0.84, new Color(255, 255, 255, 235));
        });
    }

    private static void velero(Graphics2D g, double x, double y, double giro) {
        Graphics2D c = copia(g);
        c.translate(x, y);
        c.rotate(giro);
        plano(c, poligono(-11, -3, 11, -3, 7, 2.5, -8, 2.5), new Color(204, 96, 84));
        plano(c, poligono(-0.5, -24, -0.5, -4.5, -10, -4.5), BLANCO);
        plano(c, poligono(1.5, -20, 1.5, -4.5, 9.5, -4.5), new Color(255, 226, 150));
        c.dispose();
    }
}
