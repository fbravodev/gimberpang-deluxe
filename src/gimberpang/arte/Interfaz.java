package gimberpang.arte;

import static gimberpang.arte.Pincel.BLANCO;
import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.ciclo;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.opacidad;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.redondo;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.TipoEsfera;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Rectangle2D;

/**
 * La interfaz: logotipo, paneles, botones, corazones, la burbuja del escudo
 * y los destellos.
 */
final class Interfaz {

    /** La palabra grande del logotipo. */
    private static final String PALABRA = "GimberPang";
    /** Posición de la «i», que lleva una esfera botando en lugar de punto. */
    private static final int LETRA_I = 1;
    /** Letras que forman «Gimber»; las demás forman «Pang». */
    private static final int LETRAS_GIMBER = 6;
    /** Ancho de la palabra del logotipo a escala 1. */
    private static final double ANCHO_LOGO = 500;
    /** Radio lógico del sello de los destellos. */
    private static final double RADIO_DESTELLO = 16;
    /** Radio lógico del sello de la burbuja del escudo. */
    private static final double RADIO_ESCUDO = 40;

    private static final Shape[] LETRAS = new Shape[PALABRA.length()];
    private static double anchoPalabra;

    private Interfaz() {
    }

    // ------------------------------------------------------------ logotipo

    /**
     * Dibuja el logotipo «GimberPang Deluxe»: las letras se mecen en ola,
     * una esfera bota sobre la «i» y un reflejo las recorre.
     *
     * @param g      dónde se dibuja
     * @param cx     centro en x
     * @param cy     centro en y
     * @param escala 1.0 son unos 520 px de ancho
     * @param t      tiempo en segundos
     */
    static void logo(Graphics2D g, double cx, double cy, double escala, double t) {
        prepararLogo();
        Graphics2D c = copia(g);
        c.translate(cx, cy);
        c.scale(escala, escala);
        double k = ANCHO_LOGO / anchoPalabra;
        Shape[] letras = new Shape[LETRAS.length];
        for (int i = 0; i < LETRAS.length; i++) {
            Rectangle2D caja = LETRAS[i].getBounds2D();
            AffineTransform a = new AffineTransform();
            a.translate(-ANCHO_LOGO / 2, 14 + Math.sin(t * 2.4 - i * 0.6) * 4);
            a.scale(k, k);
            a.rotate(Math.sin(t * 2.4 - i * 0.6 + 1.2) * 0.035, caja.getCenterX(), caja.getCenterY());
            letras[i] = a.createTransformedShape(LETRAS[i]);
        }
        cinta(c, t);
        for (Shape letra : letras) {
            c.translate(0, 4);
            trazo(c, letra, BLANCO, 23);
            c.translate(0, 4);
            trazo(c, letra, TINTA, 15);
            c.translate(0, -8);
        }
        for (Shape letra : letras) {
            trazo(c, letra, TINTA, 15);
        }
        double reflejo = -ANCHO_LOGO + ciclo(t / 4.5) * ANCHO_LOGO * 4;
        for (int i = 0; i < letras.length; i++) {
            Rectangle2D caja = letras[i].getBounds2D();
            boolean gimber = i < LETRAS_GIMBER;
            c.setPaint(new GradientPaint(0f, (float) caja.getMinY(),
                    gimber ? new Color(255, 238, 96) : new Color(130, 240, 255), 0f, (float) caja.getMaxY(),
                    gimber ? new Color(255, 126, 24) : new Color(30, 140, 250)));
            c.fill(letras[i]);
            c.setPaint(new GradientPaint(0f, (float) caja.getMinY(), new Color(255, 255, 255, 110), 0f,
                    (float) (caja.getMinY() + caja.getHeight() * 0.5), new Color(255, 255, 255, 0)));
            c.fill(letras[i]);
            c.setPaint(new LinearGradientPaint((float) reflejo, 0f, (float) reflejo + 70f, 30f,
                    new float[] {0f, 0.5f, 1f},
                    new Color[] {new Color(255, 255, 255, 0), new Color(255, 255, 255, 190), new Color(255, 255, 255, 0)}));
            c.fill(letras[i]);
            trazo(c, letras[i], alfa(TINTA, 0.55), 1.6);
        }
        Rectangle2D palo = letras[LETRA_I].getBounds2D();
        double bote = Math.abs(Math.sin(t * 3.4));
        Esferas.dibujar(c, TipoEsfera.NORMAL, palo.getCenterX(), palo.getMinY() - 17 - bote * 20, 14, t * 5, 0, 1);
        for (int i = 0; i < 6; i++) {
            double fase = ciclo(t * 0.6 + i * 0.37);
            double tam = Math.sin(fase * Math.PI) * (7 + 5 * Pincel.azar(i));
            double x = (Pincel.azar(i * 3 + 1) - 0.5) * (ANCHO_LOGO + 30);
            double y = -62 + Pincel.azar(i * 3 + 2) * 96;
            plano(c, estrella(x, y, tam, tam * 0.24, 4, 0), BLANCO);
        }
        c.dispose();
    }

    /** Guarda la silueta de cada letra de la palabra, colocada en su sitio. */
    private static void prepararLogo() {
        if (LETRAS[0] != null) {
            return;
        }
        boolean sinPunto = Letras.fuente(100).canDisplay('ı');
        String palabra = sinPunto ? PALABRA.replace('i', 'ı') : PALABRA;
        Font fuente = Letras.fuentePara(palabra, 100);
        GlyphVector vector = fuente.createGlyphVector(new FontRenderContext(null, true, true), palabra);
        for (int i = 0; i < LETRAS.length; i++) {
            LETRAS[i] = vector.getGlyphOutline(i);
        }
        anchoPalabra = vector.getLogicalBounds().getWidth();
    }

    /** La cinta con la palabra «DELUXE» y sus dos estrellas. */
    private static void cinta(Graphics2D g, double t) {
        Graphics2D c = (Graphics2D) g.create();
        c.translate(96, 66);
        c.rotate(-0.06);
        for (int lado = -1; lado <= 1; lado += 2) {
            pieza(c, poligono(lado * 78, -10, lado * 112, -10, lado * 100, 5, lado * 112, 20, lado * 78, 20),
                    new Color(196, 30, 110), new Color(140, 16, 84), 3);
        }
        pieza(c, caja(-92, -19, 184, 36, 9), new Color(255, 104, 176), new Color(222, 36, 124), 3);
        plano(c, caja(-86, -15, 172, 12, 6), new Color(255, 255, 255, 70));
        Letras.texto(c, "DELUXE", 0, 9, 27, BLANCO, Arte.CENTRO);
        for (int lado = -1; lado <= 1; lado += 2) {
            double tam = 9 + Math.sin(t * 5 + lado) * 1.5;
            pieza(c, estrella(lado * 68, -1, tam, tam * 0.45, 5, t * lado), new Color(255, 244, 150),
                    new Color(255, 180, 30), 2);
        }
        c.dispose();
    }

    // ------------------------------------------------------------ paneles y botones

    /**
     * Dibuja un panel de interfaz.
     *
     * @param g     dónde se dibuja
     * @param x     esquina izquierda
     * @param y     esquina superior
     * @param ancho ancho
     * @param alto  alto
     */
    static void panel(Graphics2D g, double x, double y, double ancho, double alto) {
        Graphics2D c = copia(g);
        double radio = Math.min(14, Math.min(ancho, alto) / 2);
        plano(c, caja(x, y + 3, ancho, alto, radio), new Color(8, 4, 24, 90));
        plano(c, caja(x, y, ancho, alto, radio), new Color(24, 18, 58, 216));
        plano(c, caja(x + 3, y + 3, ancho - 6, Math.min(alto - 6, 14), Math.max(0, radio - 3)),
                new Color(150, 140, 255, 34));
        trazo(c, caja(x + 1, y + 1, ancho - 2, alto - 2, Math.max(0, radio - 1)), new Color(132, 120, 232, 220), 2);
        c.dispose();
    }

    /**
     * Dibuja un botón de menú con su texto.
     *
     * @param g       dónde se dibuja
     * @param texto   texto del botón
     * @param x       esquina izquierda
     * @param y       esquina superior
     * @param ancho   ancho
     * @param alto    alto
     * @param elegido true si es la opción seleccionada
     * @param t       tiempo en segundos
     */
    static void boton(Graphics2D g, String texto, double x, double y, double ancho, double alto, boolean elegido,
                      double t) {
        Graphics2D c = copia(g);
        double latido = elegido ? 0.5 + 0.5 * Math.sin(t * 6) : 0;
        c.translate(x + ancho / 2, y + alto / 2);
        c.scale(1 + 0.03 * latido, 1 + 0.03 * latido);
        Shape forma = caja(-ancho / 2, -alto / 2, ancho, alto, alto / 2);
        plano(c, caja(-ancho / 2, -alto / 2 + 3, ancho, alto, alto / 2), new Color(8, 4, 24, 110));
        if (elegido) {
            trazo(c, forma, new Color(255, 244, 170, (int) (90 + 110 * latido)), 7);
            pieza(c, forma, new Color(255, 222, 84), new Color(255, 120, 34), 2.6);
            plano(c, caja(-ancho / 2 + 5, -alto / 2 + 4, ancho - 10, alto * 0.36, alto * 0.18),
                    new Color(255, 255, 255, 90));
            double punta = alto * 0.2;
            double vaiven = Math.sin(t * 6) * 2.5;
            for (int lado = -1; lado <= 1; lado += 2) {
                double px = lado * (ancho / 2 - alto * 0.5 - vaiven);
                pieza(c, poligono(px - lado * punta, 0, px + lado * punta * 0.7, -punta, px + lado * punta * 0.7, punta),
                        BLANCO, new Color(255, 240, 200), 1.6);
            }
        } else {
            pieza(c, forma, new Color(66, 58, 128, 236), new Color(36, 28, 84, 236), 0);
            trazo(c, forma, new Color(126, 116, 208), 1.8);
        }
        Letras.texto(c, texto, 0, alto * 0.18, (float) (alto * 0.5), elegido ? BLANCO : new Color(222, 218, 255),
                Arte.CENTRO);
        c.dispose();
    }

    // ------------------------------------------------------------ marcador y efectos

    /**
     * Dibuja un corazón de vida.
     *
     * @param g     dónde se dibuja
     * @param cx    centro en x
     * @param cy    centro en y
     * @param lado  tamaño
     * @param lleno true si la vida está; false para el hueco vacío
     */
    static void corazon(Graphics2D g, double cx, double cy, double lado, boolean lleno) {
        Graphics2D c = copia(g);
        int talla = Lienzos.talla(lado);
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.INTERFAZ, 2, talla, lleno ? 1 : 0), talla + 4, talla + 4, false,
                p -> pintarCorazon(p, talla, lleno));
        Lienzos.estampar(c, s, cx, cy, lado / talla);
        c.dispose();
    }

    private static void pintarCorazon(Graphics2D g, double lado, boolean lleno) {
        Shape forma = Pincel.corazon(0, 0, lado * 0.9);
        double grosor = Math.max(1.4, lado * 0.075);
        if (lleno) {
            pieza(g, forma, new Color(255, 112, 128), new Color(222, 24, 68), grosor);
            Graphics2D brillo = (Graphics2D) g.create();
            brillo.rotate(-0.5, -lado * 0.2, -lado * 0.18);
            plano(brillo, ovalo(-lado * 0.2, -lado * 0.18, lado * 0.13, lado * 0.075), new Color(255, 255, 255, 220));
            brillo.dispose();
        } else {
            plano(g, forma, new Color(40, 30, 70, 190));
            trazo(g, forma, new Color(128, 116, 170), grosor * 0.8);
        }
    }

    /**
     * Dibuja la burbuja del escudo alrededor del héroe.
     *
     * @param g     dónde se dibuja
     * @param cx    centro en x
     * @param cy    centro en y
     * @param radio radio de la burbuja
     * @param t     tiempo en segundos
     */
    static void escudo(Graphics2D g, double cx, double cy, double radio, double t) {
        Graphics2D c = copia(g);
        double lado = RADIO_ESCUDO * 2 + 8;
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.INTERFAZ, 3, 0, 0), lado, lado, false, Interfaz::pintarEscudo);
        double k = radio / RADIO_ESCUDO * (1 + 0.025 * Math.sin(t * 5));
        Lienzos.estampar(c, s, cx, cy, 0, k, k);
        for (int i = 0; i < 2; i++) {
            double a = Math.toDegrees(t * 2.2) + i * 180;
            trazo(c, new Arc2D.Double(cx - radio * 0.86, cy - radio * 0.86, radio * 1.72, radio * 1.72, a, 38,
                    Arc2D.OPEN), new Color(255, 255, 255, 170), radio * 0.06);
        }
        c.dispose();
    }

    private static void pintarEscudo(Graphics2D g) {
        double r = RADIO_ESCUDO;
        redondo(g, circulo(0, 0, r), 0, 0, r, new float[] {0f, 0.7f, 0.93f, 1f},
                new Color[] {new Color(120, 230, 255, 10), new Color(110, 220, 255, 34), new Color(130, 232, 255, 150),
                    new Color(226, 250, 255, 220)});
        trazo(g, circulo(0, 0, r), new Color(40, 120, 220, 210), 1.6);
        trazo(g, new Arc2D.Double(-r * 0.74, -r * 0.74, r * 1.48, r * 1.48, 110, 60, Arc2D.OPEN),
                new Color(255, 255, 255, 200), r * 0.09);
        plano(g, circulo(-r * 0.68, r * 0.1, r * 0.05), new Color(255, 255, 255, 200));
    }

    /**
     * Dibuja un destello redondo y difuminado.
     *
     * @param g     dónde se dibuja
     * @param cx    centro en x
     * @param cy    centro en y
     * @param radio radio
     * @param color color
     * @param alfa  opacidad de 0.0 a 1.0
     */
    static void destello(Graphics2D g, double cx, double cy, double radio, Color color, double alfa) {
        Graphics2D c = copia(g);
        opacidad(c, alfa * color.getAlpha() / 255.0);
        int tono = (color.getRed() >> 3) << 10 | (color.getGreen() >> 3) << 5 | color.getBlue() >> 3;
        double lado = RADIO_DESTELLO * 2 + 2;
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.INTERFAZ, 1, tono, 0), lado, lado, false,
                p -> pintarDestello(p, color));
        Lienzos.estampar(c, s, cx, cy, 0, radio / RADIO_DESTELLO, radio / RADIO_DESTELLO);
        c.dispose();
    }

    private static void pintarDestello(Graphics2D g, Color color) {
        Color puro = new Color(color.getRed(), color.getGreen(), color.getBlue());
        redondo(g, circulo(0, 0, RADIO_DESTELLO), 0, 0, RADIO_DESTELLO, new float[] {0f, 0.3f, 1f},
                new Color[] {claro(puro, 0.75), alfa(puro, 0.72), alfa(puro, 0)});
    }
}
