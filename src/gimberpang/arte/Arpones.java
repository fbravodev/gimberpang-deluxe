package gimberpang.arte;

import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.TipoArpon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/**
 * Los arpones. Cada uno es un sello alto con la punta arriba y la cuerda
 * debajo; al dibujarlo se estampa solo el tramo que hace falta, así la
 * cuerda parece subir con la punta.
 */
final class Arpones {

    /** Tamaño del sello: cabe la cuerda más larga del juego. */
    private static final double ANCHO = 20;
    private static final double ALTO = 500;
    /** Coordenada y de la punta dentro del sello (su origen está en el centro). */
    private static final double PUNTA = -ALTO / 2;
    /** Cuánto sobresale el dibujo de la punta por encima de la coordenada pedida. */
    private static final double HOLGURA = 2;

    private Arpones() {
    }

    /**
     * Dibuja un arpón con su cuerda.
     *
     * @param g      dónde se dibuja
     * @param tipo   aspecto del arpón
     * @param x      coordenada x
     * @param yPunta coordenada y de la punta
     * @param yBase  coordenada y de donde sale la cuerda
     * @param t      tiempo en segundos
     */
    static void dibujar(Graphics2D g, TipoArpon tipo, double x, double yPunta, double yBase, double t) {
        Graphics2D c = copia(g);
        int fase = tipo == TipoArpon.RAPIDO ? (int) Math.floor(t * 18) & 1 : 0;
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.ARPONES, tipo.ordinal(), fase, 0), ANCHO, ALTO, false,
                p -> pintar(p, tipo, fase));
        Lienzos.estamparTramo(c, s, x, yPunta - HOLGURA, yBase - yPunta + HOLGURA);
        c.dispose();
    }

    private static void pintar(Graphics2D g, TipoArpon tipo, int fase) {
        g.translate(0, PUNTA + HOLGURA);
        switch (tipo) {
            case NORMAL -> normal(g);
            case RAPIDO -> rapido(g, fase);
            case ANCLA -> ancla(g);
        }
    }

    /** Cuerda trenzada con punta de acero. */
    private static void normal(Graphics2D g) {
        trazo(g, linea(0, 14, 0, ALTO), TINTA, 5.2);
        trazo(g, linea(0, 14, 0, ALTO), new Color(238, 204, 136), 3);
        for (double y = 16; y < ALTO; y += 5) {
            trazo(g, linea(-1.5, y + 2.6, 1.5, y), new Color(160, 108, 58), 1.2);
        }
        pieza(g, poligono(0, 0, 7, 16, 2.2, 12.5, 2.2, 19, -2.2, 19, -2.2, 12.5, -7, 16), new Color(246, 250, 255),
                new Color(150, 162, 190), 1.8);
    }

    /** Rayo de energía que chisporrotea, con punta de doble flecha. */
    private static void rapido(Graphics2D g, int fase) {
        trazo(g, linea(0, 10, 0, ALTO), new Color(90, 226, 255, 80), 9);
        trazo(g, linea(0, 10, 0, ALTO), new Color(20, 76, 190), 5.4);
        trazo(g, linea(0, 10, 0, ALTO), new Color(120, 236, 255), 3.4);
        Path2D rayo = new Path2D.Double();
        rayo.moveTo(0, 10);
        for (int i = 0; 10 + i * 8 < ALTO; i++) {
            rayo.lineTo((i + fase) % 2 == 0 ? 1.7 : -1.7, 14 + i * 8);
        }
        trazo(g, rayo, Color.WHITE, 1.3);
        for (int i = 1; i >= 0; i--) {
            double y = i * 8;
            pieza(g, poligono(0, y, 8, y + 10, 8, y + 15, 0, y + 6, -8, y + 15, -8, y + 10), new Color(255, 255, 220),
                    new Color(255, 214, 60), 1.7);
        }
    }

    /** Cadena de eslabones con un garfio dorado que se clava. */
    private static void ancla(Graphics2D g) {
        for (double y = 16; y < ALTO; y += 13) {
            trazo(g, linea(0, y + 7, 0, y + 14), TINTA, 4.6);
            trazo(g, linea(0, y + 7, 0, y + 14), new Color(150, 160, 190), 2.4);
            trazo(g, ovalo(0, y + 3.5, 2.7, 4.2), TINTA, 4.4);
            trazo(g, ovalo(0, y + 3.5, 2.7, 4.2), new Color(214, 222, 240), 2.2);
        }
        Path2D garfio = linea(0, 3, 0, 17);
        garfio.append(new Arc2D.Double(-7, -6, 14, 22, 200, 140, Arc2D.OPEN), false);
        trazo(g, garfio, TINTA, 5.6);
        trazo(g, garfio, new Color(255, 214, 80), 3.2);
        pieza(g, poligono(0, 0, 4, 7, -4, 7), new Color(255, 244, 150), new Color(250, 180, 40), 1.6);
        pieza(g, poligono(-8.5, 2, -4.6, 9, -9, 9.6), new Color(255, 244, 150), new Color(250, 180, 40), 1.5);
        pieza(g, poligono(8.5, 2, 4.6, 9, 9, 9.6), new Color(255, 244, 150), new Color(250, 180, 40), 1.5);
    }
}
