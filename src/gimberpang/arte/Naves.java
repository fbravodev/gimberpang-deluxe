package gimberpang.arte;

import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.caja;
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
import gimberpang.comun.TipoNave;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/**
 * Las naves que cruzan el cielo. El cuerpo de cada una va en un sello (uno
 * por sentido) y encima se dibuja lo que se mueve: la hélice, la llama y la
 * estela, o las luces.
 */
final class Naves {

    /** Tamaño del sello: deja sitio alrededor de los 72 x 36 del dibujo. */
    private static final double ANCHO = 84;
    private static final double ALTO = 48;
    private static final double GROSOR = 2;
    private static final Color[] LUCES = {new Color(255, 232, 90), new Color(255, 110, 190), new Color(110, 240, 255)};

    private Naves() {
    }

    /**
     * Dibuja una nave.
     *
     * @param g       dónde se dibuja
     * @param tipo    tipo de nave
     * @param derecha true si vuela hacia la derecha
     * @param cx      centro en x
     * @param cy      centro en y
     * @param t       tiempo en segundos
     */
    static void dibujar(Graphics2D g, TipoNave tipo, boolean derecha, double cx, double cy, double t) {
        Graphics2D c = copia(g);
        int sentido = derecha ? 1 : -1;
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.NAVES, tipo.ordinal(), derecha ? 1 : 0, 0), ANCHO, ALTO, false,
                p -> {
                    p.scale(sentido, 1);
                    cuerpo(p, tipo);
                });
        double vaiven = tipo == TipoNave.OVNI ? sentido * 0.08 + Math.sin(t * 4) * 0.06 : Math.sin(t * 3) * 0.03;
        c.translate(cx, cy);
        c.rotate(vaiven);
        Graphics2D vivo = (Graphics2D) c.create();
        vivo.scale(sentido, 1);
        switch (tipo) {
            case AVIONETA -> {
                Lienzos.estampar(c, s, 0, 0, 0, 1, 1);
                helice(vivo, t);
            }
            case JET -> {
                estela(vivo, t);
                Lienzos.estampar(c, s, 0, 0, 0, 1, 1);
            }
            case OVNI -> {
                Interfaz.destello(c, 0, 13, 20 + 3 * Math.sin(t * 7), new Color(130, 255, 150), 0.55);
                Lienzos.estampar(c, s, 0, 0, 0, 1, 1);
                luces(vivo, t);
            }
        }
        vivo.dispose();
        c.dispose();
    }

    private static void cuerpo(Graphics2D g, TipoNave tipo) {
        switch (tipo) {
            case AVIONETA -> avioneta(g);
            case JET -> jet(g);
            case OVNI -> ovni(g);
        }
    }

    // ------------------------------------------------------------ avioneta

    private static void avioneta(Graphics2D g) {
        Color rojo = new Color(244, 78, 64);
        Color granate = new Color(190, 30, 52);
        Color crema = new Color(255, 244, 206);
        Color tostado = new Color(240, 196, 130);
        trazo(g, linea(4, 6, 6, 13), TINTA, 2.6);
        pieza(g, circulo(6.5, 13.5, 3.8), new Color(90, 90, 116), new Color(40, 38, 60), GROSOR * 0.8);
        plano(g, circulo(6.5, 13.5, 1.3), new Color(220, 224, 236));
        pieza(g, poligono(-29, -3, -35, -16, -26, -16, -18, -4), rojo, granate, GROSOR);
        pieza(g, caja(-37, -6.5, 15, 4.6, 2.3), crema, tostado, GROSOR);
        pieza(g, mancha(-35, -2, -20, -8.5, 4, -9.5, 22, -8, 31, 0, 22, 8, 0, 8.5, -22, 3.5), rojo, granate, GROSOR);
        trazo(g, curva(-27, 0.5, -6, 4.2, 22, 3.6), crema, 2.4);
        plano(g, circulo(11, -11, 3), new Color(255, 206, 160));
        plano(g, new Arc2D.Double(8, -14.4, 6, 6, 0, 180, Arc2D.PIE), new Color(110, 70, 40));
        pieza(g, mancha(2, -9, 7, -15.5, 16, -15, 21, -8), new Color(196, 240, 255, 200), new Color(96, 176, 244, 200),
                GROSOR * 0.9);
        trazo(g, linea(7.5, -13, 10, -10), new Color(255, 255, 255, 220), 1.2);
        trazo(g, linea(-1, -14.5, 1, -8.5), TINTA, 1.8);
        trazo(g, linea(15, -14.5, 15, -8.5), TINTA, 1.8);
        pieza(g, caja(-11, -20, 35, 5.8, 2.9), crema, tostado, GROSOR);
        pieza(g, ovalo(31, 0, 3.4, 4.4), new Color(226, 230, 242), new Color(140, 146, 174), GROSOR * 0.9);
    }

    private static void helice(Graphics2D g, double t) {
        plano(g, ovalo(35, 0, 2.6, 15), new Color(226, 234, 250, 90));
        double pala = 15 * Math.abs(Math.cos(t * 31));
        plano(g, ovalo(35, 0, 1.5, Math.max(2, pala)), new Color(60, 56, 84, 200));
        plano(g, circulo(35, 0, 1.6), new Color(250, 214, 80));
    }

    // ------------------------------------------------------------ jet

    private static void jet(Graphics2D g) {
        Color acero = new Color(238, 242, 250);
        Color sombra = new Color(150, 164, 200);
        Color azul = new Color(70, 124, 246);
        Color marino = new Color(34, 60, 170);
        pieza(g, poligono(-27, -4, -34, -16, -25, -16, -14, -4), azul, marino, GROSOR);
        pieza(g, poligono(-31, 1, -37, 7, -27, 7, -21, 1), azul, marino, GROSOR);
        pieza(g, caja(-37, -3.6, 6, 7.4, 1.5), new Color(110, 112, 140), new Color(56, 54, 80), GROSOR * 0.9);
        Path2D fuselaje = new Path2D.Double();
        fuselaje.moveTo(36, 1.5);
        fuselaje.quadTo(22, -7.5, 0, -7.5);
        fuselaje.lineTo(-31, -5.5);
        fuselaje.lineTo(-33, 0);
        fuselaje.lineTo(-31, 5.5);
        fuselaje.lineTo(0, 6.5);
        fuselaje.quadTo(24, 6.5, 36, 1.5);
        fuselaje.closePath();
        pieza(g, fuselaje, acero, sombra, GROSOR);
        trazo(g, linea(-29, 2.2, 22, 2.8), new Color(255, 196, 50), 2.2);
        pieza(g, mancha(3, -7, 9, -12.5, 19, -10, 25, -5.5, 6, -5), new Color(120, 226, 255), new Color(30, 104, 206),
                GROSOR * 0.9);
        trazo(g, linea(9, -10.5, 13, -8.5), new Color(255, 255, 255, 220), 1.2);
        pieza(g, poligono(9, 1, -12, 14, -21, 14, -8, 1), azul, marino, GROSOR);
        pieza(g, estrella(-17, -10, 3.4, 1.5, 5, 0), new Color(255, 244, 150), new Color(255, 190, 40), 0);
    }

    private static void estela(Graphics2D g, double t) {
        double largo = 30 + 5 * Math.sin(t * 27);
        plano(g, poligono(-36, -3, -36 - largo, -0.6, -36 - largo, 0.6, -36, 3), new Color(255, 255, 255, 110));
        plano(g, mancha(-36, -3.6, -36 - largo * 0.55, 0, -36, 3.6, -33, 0), new Color(255, 150, 40));
        plano(g, mancha(-36, -2, -36 - largo * 0.3, 0, -36, 2, -34, 0), new Color(255, 246, 170));
    }

    // ------------------------------------------------------------ ovni

    private static void ovni(Graphics2D g) {
        pieza(g, ovalo(0, 8.5, 15, 5.5), new Color(116, 120, 170), new Color(60, 58, 104), GROSOR * 0.9);
        pieza(g, circulo(0, -5.5, 6.2), new Color(150, 250, 90), new Color(40, 180, 70), GROSOR * 0.8);
        plano(g, ovalo(-2.3, -5.5, 1.5, 2.3), TINTA);
        plano(g, ovalo(2.3, -5.5, 1.5, 2.3), TINTA);
        pieza(g, new Arc2D.Double(-14.5, -17, 29, 30, 0, 180, Arc2D.CHORD), new Color(214, 250, 255, 60),
                new Color(120, 200, 250, 90), GROSOR);
        trazo(g, new Arc2D.Double(-10.5, -13.5, 21, 22, 115, 45, Arc2D.OPEN), new Color(255, 255, 255, 220), 1.6);
        pieza(g, ovalo(0, 3, 31, 9.5), new Color(230, 236, 250), new Color(120, 128, 180), GROSOR);
        plano(g, ovalo(0, 0.4, 21, 4.4), new Color(255, 255, 255, 110));
    }

    private static void luces(Graphics2D g, double t) {
        int paso = (int) Math.floor(t * 6);
        for (int i = 0; i < 5; i++) {
            double x = (i - 2) * 11.5;
            double y = 6.6 - Math.abs(i - 2) * 1.1;
            boolean encendida = Math.floorMod(i - paso, 3) == 0;
            Color color = LUCES[Math.floorMod(i + paso / 3, 3)];
            if (encendida) {
                Interfaz.destello(g, x, y, 6.5, color, 0.9);
            }
            plano(g, circulo(x, y, 2.7), TINTA);
            plano(g, circulo(x, y, 1.8), encendida ? Pincel.claro(color, 0.45) : Pincel.oscuro(color, 0.45));
        }
    }
}
