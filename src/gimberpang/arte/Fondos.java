package gimberpang.arte;

import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.opacidad;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.redondo;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.function.Consumer;

/**
 * Los fondos. Cada mundo tiene su clase con dos métodos: {@code fijo}, que
 * pinta todo lo que no se mueve (se guarda en un sello del tamaño de la
 * pantalla), y {@code vivo}, que pinta encima lo que se mueve en cada
 * fotograma. Aquí están el reparto y las piezas que comparten los mundos.
 */
final class Fondos {

    /** Ancho de la superficie. */
    static final double ANCHO = Medidas.ANCHO;
    /** Alto de la superficie. */
    static final double ALTO = Medidas.ALTO;
    /** Coordenada y del suelo. */
    static final double SUELO = Medidas.SUELO;
    /** Número del fondo de los menús (los mundos usan su posición en {@link Mundo}). */
    static final int MENU = 100;

    private Fondos() {
    }

    /**
     * Dibuja el fondo de un mundo.
     *
     * @param g     dónde se dibuja
     * @param mundo el mundo
     * @param t     tiempo en segundos
     */
    static void mundo(Graphics2D g, Mundo mundo, double t) {
        Graphics2D c = empezar(g, mundo.ordinal(), p -> {
            switch (mundo) {
                case PLAYA -> FondoPlaya.fijo(p);
                case BOSQUE -> FondoBosque.fijo(p);
                case CIUDAD -> FondoCiudad.fijo(p);
                case VOLCAN -> FondoVolcan.fijo(p);
                case GLACIAR -> FondoGlaciar.fijo(p);
                case ESPACIO -> FondoEspacio.fijo(p);
            }
        });
        switch (mundo) {
            case PLAYA -> FondoPlaya.vivo(c, t);
            case BOSQUE -> FondoBosque.vivo(c, t);
            case CIUDAD -> FondoCiudad.vivo(c, t);
            case VOLCAN -> FondoVolcan.vivo(c, t);
            case GLACIAR -> FondoGlaciar.vivo(c, t);
            case ESPACIO -> FondoEspacio.vivo(c, t);
        }
        c.dispose();
    }

    /**
     * Dibuja el fondo de los menús.
     *
     * @param g dónde se dibuja
     * @param t tiempo en segundos
     */
    static void menu(Graphics2D g, double t) {
        Graphics2D c = empezar(g, MENU, FondoMenu::fijo);
        FondoMenu.vivo(c, t);
        c.dispose();
    }

    /** Estampa la capa fija (pintándola si hace falta) y devuelve el lienzo para la capa viva. */
    private static Graphics2D empezar(Graphics2D g, int numero, Consumer<Graphics2D> fijo) {
        Lienzos.mirar(g);
        Graphics2D c = copia(g);
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.FONDOS, numero, 0, 0), ANCHO, ALTO, true, p -> {
            p.translate(-ANCHO / 2, -ALTO / 2);
            fijo.accept(p);
        });
        Lienzos.estampar(c, s, ANCHO / 2, ALTO / 2);
        return c;
    }

    // ------------------------------------------------------------ piezas comunes

    /**
     * Rellena una franja horizontal de lado a lado con un degradado vertical.
     *
     * @param g     lienzo
     * @param desde borde superior
     * @param hasta borde inferior
     * @param pasos posiciones de 0.0 a 1.0, crecientes
     * @param tonos color de cada posición
     */
    static void franja(Graphics2D g, double desde, double hasta, float[] pasos, Color[] tonos) {
        g.setPaint(new LinearGradientPaint(0f, (float) desde, 0f, (float) hasta, pasos, tonos));
        g.fill(new Rectangle2D.Double(0, desde, ANCHO, hasta - desde));
    }

    /**
     * Silueta de montes de lado a lado, cerrada por abajo.
     *
     * @param semilla semilla del perfil
     * @param base    altura media del perfil (coordenada y)
     * @param alto    cuánto suben y bajan los montes
     * @param paso    distancia entre cimas
     * @param picuda  true para picos rectos; false para lomas suaves
     * @return la silueta
     */
    static Path2D montes(int semilla, double base, double alto, double paso, boolean picuda) {
        Path2D p = new Path2D.Double();
        p.moveTo(-20, ALTO);
        p.lineTo(-20, base);
        double anterior = base;
        for (double x = -20; x < ANCHO + paso; x += paso) {
            int n = (int) Math.round(x / paso);
            double cima = base - alto * (0.45 + 0.55 * azar(semilla * 131 + n));
            double valle = base - alto * 0.25 * azar(semilla * 57 + n);
            if (picuda) {
                p.lineTo(x + paso * (0.4 + 0.2 * azar(semilla + n)), cima);
                p.lineTo(x + paso, valle);
            } else {
                p.curveTo(x + paso * 0.25, anterior, x + paso * 0.25, cima, x + paso * 0.5, cima);
                p.curveTo(x + paso * 0.75, cima, x + paso * 0.75, valle, x + paso, valle);
            }
            anterior = valle;
        }
        p.lineTo(ANCHO + 20, ALTO);
        p.closePath();
        return p;
    }

    /**
     * Siembra estrellas fijas.
     *
     * @param g       lienzo
     * @param semilla semilla del reparto
     * @param cuantas número de estrellas
     * @param hasta   coordenada y más baja a la que llegan
     */
    static void estrellas(Graphics2D g, int semilla, int cuantas, double hasta) {
        for (int i = 0; i < cuantas; i++) {
            double x = azar(semilla * 91 + i * 3) * ANCHO;
            double y = azar(semilla * 91 + i * 3 + 1) * hasta;
            double brillo = azar(semilla * 91 + i * 3 + 2);
            plano(g, circulo(x, y, 0.5 + brillo * 1.1), new Color(255, 255, 255, (int) (70 + 150 * brillo)));
        }
    }

    /**
     * Pinta el bloque del suelo: de {@link #SUELO} hasta abajo, con una luz
     * en el canto y una línea de tinta que marca dónde se pisa.
     *
     * @param g      lienzo
     * @param arriba color de la parte alta
     * @param abajo  color de la parte baja
     * @param canto  color de la luz del canto
     */
    static void suelo(Graphics2D g, Color arriba, Color abajo, Color canto) {
        franja(g, SUELO, ALTO, new float[] {0f, 1f}, new Color[] {arriba, abajo});
        plano(g, new Rectangle2D.Double(0, SUELO, ANCHO, 4), canto);
        plano(g, new Rectangle2D.Double(0, SUELO - 1.5, ANCHO, 2), alfa(TINTA, 0.55));
    }

    /**
     * Pinta una nube de algodón dentro de un rectángulo centrado en el origen.
     *
     * @param g     lienzo
     * @param ancho ancho de la nube
     * @param alto  alto de la nube
     * @param color color (puede ser translúcido)
     */
    static void nube(Graphics2D g, double ancho, double alto, Color color) {
        plano(g, ovalo(0, alto * 0.2, ancho * 0.48, alto * 0.28), color);
        plano(g, ovalo(-ancho * 0.2, 0, ancho * 0.22, alto * 0.36), color);
        plano(g, ovalo(ancho * 0.08, -alto * 0.12, ancho * 0.24, alto * 0.38), color);
        plano(g, ovalo(ancho * 0.28, alto * 0.08, ancho * 0.17, alto * 0.26), color);
    }

    /**
     * Devuelve el sello de un dibujo suelto de un mundo (una nube, una cortina
     * de aurora...).
     *
     * @param fondo  número del fondo: la posición del mundo o {@link #MENU}
     * @param numero número del dibujo dentro del fondo (de 1 en adelante)
     * @param ancho  ancho lógico
     * @param alto   alto lógico
     * @param pintor quien lo pinta, con el origen en el centro
     * @return el sello
     */
    static Sello suelto(int fondo, int numero, double ancho, double alto, Consumer<Graphics2D> pintor) {
        return Lienzos.sello(Lienzos.clave(Lienzos.FONDOS, fondo, numero, 0), ancho, alto, false, pintor);
    }

    /**
     * Estampa un sello translúcido.
     *
     * @param g      lienzo
     * @param s      sello
     * @param x      centro en x
     * @param y      centro en y
     * @param factor tamaño (1 es el suyo)
     * @param opaco  opacidad de 0.0 a 1.0
     */
    static void velado(Graphics2D g, Sello s, double x, double y, double factor, double opaco) {
        Graphics2D c = (Graphics2D) g.create();
        opacidad(c, opaco);
        Lienzos.estampar(c, s, x, y, factor);
        c.dispose();
    }

    /**
     * Pinta un resplandor redondo que se apaga hacia fuera.
     *
     * @param g     lienzo
     * @param x     centro en x
     * @param y     centro en y
     * @param radio radio
     * @param color color en el centro (puede ser translúcido)
     */
    static void halo(Graphics2D g, double x, double y, double radio, Color color) {
        redondo(g, circulo(x, y, radio), x, y, radio, new float[] {0f, 1f}, new Color[] {color, alfa(color, 0)});
    }

    /**
     * Posición de algo que cruza la pantalla sin parar y vuelve a entrar por
     * el otro lado.
     *
     * @param x     posición sin límite
     * @param ancho ancho de lo que cruza
     * @return centro en x, desde fuera por la izquierda hasta fuera por la derecha
     */
    static double cruce(double x, double ancho) {
        double largo = ANCHO + ancho;
        return x - Math.floor(x / largo) * largo - ancho / 2;
    }

    /**
     * Dibuja una estrella de cuatro puntas que titila.
     *
     * @param g     lienzo
     * @param x     centro en x
     * @param y     centro en y
     * @param radio tamaño máximo
     * @param fase  momento del titileo (cualquier número; se repite cada 1.0)
     */
    static void titilar(Graphics2D g, double x, double y, double radio, double fase) {
        double tam = radio * Math.abs(Math.sin(fase * Math.PI));
        plano(g, estrella(x, y, tam, tam * 0.22, 4, 0), Color.WHITE);
    }

    /**
     * Dibuja una mota redonda (nieve, ceniza, brasa).
     *
     * @param g     lienzo
     * @param x     centro en x
     * @param y     centro en y
     * @param radio radio
     * @param color color
     */
    static void mota(Graphics2D g, double x, double y, double radio, Color color) {
        plano(g, circulo(x, y, radio), color);
    }

    /**
     * Dibuja una línea ondulada de lado a lado (olas, reflejos).
     *
     * @param g      lienzo
     * @param y      altura media
     * @param alto   altura de la onda
     * @param largo  longitud de la onda
     * @param fase   desplazamiento de la onda
     * @param color  color
     * @param grosor grosor
     */
    static void onda(Graphics2D g, double y, double alto, double largo, double fase, Color color, double grosor) {
        double[] xy = new double[2 * 41];
        for (int i = 0; i <= 40; i++) {
            xy[2 * i] = ANCHO * i / 40;
            xy[2 * i + 1] = y + Math.sin(xy[2 * i] / largo * Math.PI * 2 + fase) * alto;
        }
        trazo(g, linea(xy), color, grosor);
    }
}
