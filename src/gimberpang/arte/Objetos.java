package gimberpang.arte;

import static gimberpang.arte.Pincel.BLANCO;
import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.curva;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Los objetos que caen: fruta, gema, moneda, manzana y poderes. Todos se
 * dibujan en un cuadrado de 32 y se guardan en un sello por tamaño. La
 * fruta tiene forma propia; los poderes son fichas cuadradas de color con
 * un pictograma blanco, para que no se confundan con una esfera.
 */
final class Objetos {

    /** Lado del cuadrado en el que están pensados los dibujos. */
    private static final double LADO = 32;
    /** Grosor del contorno de las piezas. */
    private static final double GROSOR = 1.8;

    private Objetos() {
    }

    /**
     * Dibuja un objeto dentro de un cuadrado.
     *
     * @param g    dónde se dibuja
     * @param tipo tipo de objeto
     * @param cx   centro en x
     * @param cy   centro en y
     * @param lado lado del cuadrado
     * @param t    tiempo en segundos
     */
    static void dibujar(Graphics2D g, TipoObjeto tipo, double cx, double cy, double lado, double t) {
        Graphics2D c = copia(g);
        int talla = Lienzos.talla(lado);
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.OBJETOS, tipo.ordinal(), talla, 0), talla + 4, talla + 4, false,
                p -> {
                    p.scale(talla / LADO, talla / LADO);
                    pintar(p, tipo);
                });
        double k = lado / talla;
        double u = lado / LADO;
        switch (tipo) {
            case MONEDA -> Lienzos.estampar(c, s, cx, cy, 0, k * Math.max(0.16, Math.abs(Math.cos(t * 5))), k);
            case GEMA -> {
                Lienzos.estampar(c, s, cx, cy, k);
                double tam = u * 4.5 * (1 + Math.sin(t * 5));
                plano(c, estrella(cx - u * 7, cy - u * 9, tam, tam * 0.22, 4, 0), BLANCO);
            }
            case ESTRELLA -> {
                Lienzos.estampar(c, s, cx, cy, k);
                double tam = u * 3.5 * (1 + Math.sin(t * 6));
                plano(c, estrella(cx + u * 8, cy - u * 8, tam, tam * 0.22, 4, 0), BLANCO);
            }
            default -> Lienzos.estampar(c, s, cx, cy, k);
        }
        c.dispose();
    }

    private static void pintar(Graphics2D g, TipoObjeto tipo) {
        switch (tipo) {
            case CEREZA -> cereza(g);
            case PLATANO -> platano(g);
            case UVA -> uva(g);
            case SANDIA -> sandia(g);
            case GEMA -> gema(g);
            case MONEDA -> moneda(g);
            case MANZANA -> manzana(g);
            case DISPARO_RAPIDO -> disparoRapido(g);
            case DOBLE_ARPON -> dobleArpon(g);
            case ARPON_ANCLA -> arponAncla(g);
            case ESCUDO -> escudo(g);
            case RELOJ -> reloj(g);
            case CAMARA_LENTA -> camaraLenta(g);
            case DINAMITA -> dinamita(g);
            case IMAN -> iman(g);
            case PUNTOS_X2 -> puntosX2(g);
            case ESTRELLA -> estrellaPoder(g);
        }
    }

    // ------------------------------------------------------------ piezas comunes

    /** Tallo: una línea con contorno. */
    private static void tallo(Graphics2D g, Shape forma, Color color) {
        trazo(g, forma, TINTA, 3.6);
        trazo(g, forma, color, 1.7);
    }

    /** Hoja verde. */
    private static void hoja(Graphics2D g, double... xy) {
        pieza(g, mancha(xy), new Color(160, 226, 84), new Color(64, 158, 62), GROSOR * 0.85);
    }

    /** Brillo blanco pequeño. */
    private static void brillo(Graphics2D g, double x, double y, double rx, double ry) {
        Graphics2D b = (Graphics2D) g.create();
        b.rotate(-0.6, x, y);
        plano(b, ovalo(x, y, rx, ry), new Color(255, 255, 255, 215));
        b.dispose();
    }

    /** Ficha de poder: cuadrado redondeado del color del poder con un filete blanco. */
    private static void ficha(Graphics2D g, Color color) {
        pieza(g, caja(-14, -14, 28, 28, 7.5), claro(color, 0.3), oscuro(color, 0.3), GROSOR);
        plano(g, caja(-11.5, -11.5, 23, 9, 4.5), new Color(255, 255, 255, 60));
        trazo(g, caja(-11.8, -11.8, 23.6, 23.6, 5.5), new Color(255, 255, 255, 150), 1.3);
    }

    /** Pictograma de un poder: forma clara con borde de tinta. */
    private static void picto(Graphics2D g, Shape forma, Color color) {
        trazo(g, forma, TINTA, 2.6);
        plano(g, forma, color);
    }

    /** Pictograma hecho de líneas: línea clara con borde de tinta. */
    private static void pictoLinea(Graphics2D g, Shape forma, Color color, double grosor) {
        trazo(g, forma, TINTA, grosor + 2.4);
        trazo(g, forma, color, grosor);
    }

    // ------------------------------------------------------------ fruta y premios

    private static void cereza(Graphics2D g) {
        tallo(g, curva(-6, 3, -4, -6, 3, -12), new Color(120, 180, 60));
        tallo(g, curva(7, 4, 6, -5, 3, -12), new Color(120, 180, 60));
        hoja(g, 3, -12.5, 8, -15.5, 14, -12.5, 9, -8.5);
        pieza(g, circulo(-6.5, 7, 6.8), new Color(255, 104, 110), new Color(196, 18, 56), GROSOR);
        pieza(g, circulo(7, 8, 6.8), new Color(255, 104, 110), new Color(196, 18, 56), GROSOR);
        brillo(g, -8.8, 4.2, 2.3, 1.3);
        brillo(g, 4.7, 5.2, 2.3, 1.3);
    }

    private static void platano(Graphics2D g) {
        Path2D cuerpo = new Path2D.Double();
        cuerpo.moveTo(-12.5, -10);
        cuerpo.curveTo(-14, 6, 1, 16, 13.5, 4);
        cuerpo.lineTo(13.5, -1);
        cuerpo.curveTo(5, 6, -6, 2, -8.5, -11);
        cuerpo.closePath();
        pieza(g, cuerpo, new Color(255, 240, 110), new Color(250, 186, 36), GROSOR);
        trazo(g, curva(-10, -6, -7, 5, 2, 9, 11, 3.5), new Color(214, 150, 20, 200), 1.1);
        pieza(g, caja(-13.5, -13, 5.5, 4, 1.5), new Color(150, 104, 50), new Color(100, 66, 34), GROSOR * 0.8);
        plano(g, circulo(13.3, 1.5, 1.6), new Color(110, 72, 36));
        brillo(g, -9.6, -2, 1.2, 3.2);
    }

    private static void uva(Graphics2D g) {
        tallo(g, linea(0, -7, 1.5, -14), new Color(140, 96, 50));
        hoja(g, 1.5, -11, 7, -15.5, 13, -11.5, 8, -7);
        double[][] granos = {{-7.6, -3.5}, {0, -4.5}, {7.6, -3.5}, {-4, 3.5}, {4, 3.5}, {0, 10.2}};
        for (double[] grano : granos) {
            pieza(g, circulo(grano[0], grano[1], 4.9), new Color(206, 130, 255), new Color(112, 44, 190), GROSOR * 0.85);
            plano(g, circulo(grano[0] - 1.6, grano[1] - 1.8, 1.3), new Color(255, 255, 255, 210));
        }
    }

    private static void sandia(Graphics2D g) {
        Graphics2D c = (Graphics2D) g.create();
        c.rotate(-0.22);
        pieza(c, new Arc2D.Double(-14.5, -20.5, 29, 29, 180, 180, Arc2D.CHORD), new Color(96, 200, 90),
                new Color(30, 124, 62), GROSOR);
        plano(c, new Arc2D.Double(-12.3, -18.3, 24.6, 24.6, 180, 180, Arc2D.CHORD), new Color(226, 248, 204));
        pieza(c, new Arc2D.Double(-10.8, -16.8, 21.6, 21.6, 180, 180, Arc2D.CHORD), new Color(255, 112, 120),
                new Color(232, 40, 84), 0);
        trazo(c, linea(-14.5, -6, 14.5, -6), TINTA, GROSOR);
        double[][] pepitas = {{-6, -2.6}, {0, -1.6}, {6, -2.6}, {-3, 1.6}, {3, 1.6}};
        for (double[] pepita : pepitas) {
            plano(c, ovalo(pepita[0], pepita[1], 0.95, 1.5), TINTA);
        }
        c.dispose();
    }

    private static void gema(Graphics2D g) {
        plano(g, poligono(-13.5, -4, -7, -12.5, -3.5, -4), new Color(150, 240, 255));
        plano(g, poligono(-7, -12.5, 7, -12.5, 3.5, -4, -3.5, -4), new Color(226, 253, 255));
        plano(g, poligono(7, -12.5, 13.5, -4, 3.5, -4), new Color(96, 204, 252));
        plano(g, poligono(-13.5, -4, -3.5, -4, 0, 14), new Color(80, 178, 244));
        plano(g, poligono(-3.5, -4, 3.5, -4, 0, 14), new Color(170, 236, 255));
        plano(g, poligono(3.5, -4, 13.5, -4, 0, 14), new Color(36, 128, 222));
        trazo(g, linea(-13.5, -4, 13.5, -4), new Color(255, 255, 255, 170), 0.9);
        trazo(g, linea(-7, -12.5, -3.5, -4, 0, 14, 3.5, -4, 7, -12.5), new Color(255, 255, 255, 150), 0.9);
        trazo(g, poligono(-13.5, -4, -7, -12.5, 7, -12.5, 13.5, -4, 0, 14), TINTA, GROSOR);
    }

    private static void moneda(Graphics2D g) {
        pieza(g, circulo(0, 0, 12.8), new Color(255, 240, 120), new Color(240, 156, 26), GROSOR);
        trazo(g, circulo(0, 0, 9.6), new Color(198, 116, 16), 1.3);
        Path2D sol = estrella(0, 0, 6.4, 2.9, 5, 0);
        plano(g, sol, new Color(255, 252, 206));
        trazo(g, sol, new Color(190, 108, 12), 1);
        trazo(g, new Arc2D.Double(-11, -11, 22, 22, 105, 60, Arc2D.OPEN), new Color(255, 255, 255, 200), 1.5);
    }

    private static void manzana(Graphics2D g) {
        tallo(g, linea(0.5, -7, 2, -13.5), new Color(140, 92, 46));
        hoja(g, 2.5, -10.5, 8, -15.5, 13.5, -11.5, 8.5, -7.5);
        pieza(g, mancha(0, -6.5, -5.5, -10, -12.8, -5.5, -12.8, 5.5, -6.5, 14, 0, 11.5, 6.5, 14, 12.8, 5.5, 12.8, -5.5,
                5.5, -10), new Color(255, 112, 104), new Color(204, 20, 48), GROSOR);
        plano(g, Pincel.corazon(-5.2, -0.8, 6.6), new Color(255, 255, 255, 225));
    }

    // ------------------------------------------------------------ poderes

    private static void disparoRapido(Graphics2D g) {
        ficha(g, new Color(255, 146, 36));
        picto(g, poligono(-8.5, 0, 0, -9, 8.5, 0, 8.5, 5, 0, -3.5, -8.5, 5), BLANCO);
        picto(g, poligono(-8.5, 7.5, 0, -1.5, 8.5, 7.5, 8.5, 12, 0, 4, -8.5, 12), new Color(255, 244, 150));
    }

    private static void dobleArpon(Graphics2D g) {
        ficha(g, new Color(56, 126, 250));
        for (int lado = -1; lado <= 1; lado += 2) {
            double x = lado * 5.4;
            picto(g, poligono(x, -11.5, x + 4.6, -4.5, x + 1.7, -4.5, x + 1.7, 11, x - 1.7, 11, x - 1.7, -4.5, x - 4.6,
                    -4.5), BLANCO);
        }
    }

    private static void arponAncla(Graphics2D g) {
        ficha(g, new Color(22, 176, 164));
        Path2D ancla = linea(0, -6, 0, 10);
        ancla.append(linea(-5, -2.5, 5, -2.5), false);
        ancla.append(new Arc2D.Double(-8.5, -6, 17, 16, 200, 140, Arc2D.OPEN), false);
        ancla.append(circulo(0, -8.6, 2.4), false);
        pictoLinea(g, ancla, BLANCO, 2.3);
    }

    private static void escudo(Graphics2D g) {
        ficha(g, new Color(64, 190, 255));
        Path2D forma = new Path2D.Double();
        forma.moveTo(0, -11.5);
        forma.lineTo(9.5, -8);
        forma.curveTo(9.5, 2, 6, 8, 0, 11.5);
        forma.curveTo(-6, 8, -9.5, 2, -9.5, -8);
        forma.closePath();
        picto(g, forma, BLANCO);
        Path2D mitad = new Path2D.Double();
        mitad.moveTo(0, -8.5);
        mitad.lineTo(6.6, -5.9);
        mitad.curveTo(6.6, 1, 4.4, 5.4, 0, 8);
        mitad.closePath();
        plano(g, mitad, new Color(60, 120, 236));
    }

    private static void reloj(Graphics2D g) {
        ficha(g, new Color(150, 92, 244));
        picto(g, circulo(-6.8, -9, 2.6), new Color(255, 226, 110));
        picto(g, circulo(6.8, -9, 2.6), new Color(255, 226, 110));
        picto(g, circulo(0, 1, 9.8), BLANCO);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2;
            plano(g, circulo(Math.sin(a) * 7.2, 1 - Math.cos(a) * 7.2, 0.9), new Color(150, 130, 190));
        }
        trazo(g, linea(0, -4.6, 0, 1, 4.4, 3.6), TINTA, 1.9);
        plano(g, circulo(0, 1, 1.3), new Color(236, 60, 90));
    }

    private static void camaraLenta(Graphics2D g) {
        ficha(g, new Color(60, 186, 84));
        pictoLinea(g, linea(9.5, 2, 8.6, -6.2), new Color(255, 240, 170), 1.5);
        pictoLinea(g, linea(12, 2.6, 13.2, -4.6), new Color(255, 240, 170), 1.5);
        picto(g, mancha(-12.5, 10, -12, 5, -3, 5, 8, 5.5, 9, -1, 13.6, 0.5, 13.4, 8, 10, 10.6), new Color(255, 240, 170));
        picto(g, circulo(-2.6, 0.6, 8.2), new Color(255, 170, 70));
        trazo(g, curva(-2.6, 1, -0.4, -1, -3.4, -3, -6.2, 0, -3.6, 4.4, 1.6, 3, 2.4, -2.6), new Color(150, 70, 20), 1.5);
    }

    private static void dinamita(Graphics2D g) {
        ficha(g, new Color(76, 80, 112));
        pictoLinea(g, curva(0, -5, 1.5, -9, 6, -10.5), new Color(226, 190, 130), 1.4);
        for (int i = -1; i <= 1; i++) {
            pieza(g, caja(i * 6.2 - 3.1, -5.5, 6.2, 16.5, 1.6), new Color(255, 110, 96), new Color(202, 28, 44), 1.5);
        }
        pieza(g, caja(-10.3, 0.2, 20.6, 4.4, 1), new Color(255, 236, 170), new Color(226, 180, 110), 1.3);
        plano(g, estrella(6.8, -10.4, 4.6, 1.5, 4, 0.5), new Color(255, 244, 150));
    }

    private static void iman(Graphics2D g) {
        ficha(g, new Color(82, 74, 200));
        Graphics2D c = (Graphics2D) g.create();
        c.rotate(-0.3);
        Area herradura = new Area(new Rectangle2D.Double(-10.5, -10, 21, 12));
        herradura.add(new Area(circulo(0, 2, 10.5)));
        herradura.subtract(new Area(new Rectangle2D.Double(-3.8, -11, 7.6, 13)));
        herradura.subtract(new Area(circulo(0, 2, 3.8)));
        picto(c, herradura, new Color(250, 70, 84));
        plano(c, new Rectangle2D.Double(-10.5, -10, 6.7, 5.4), BLANCO);
        plano(c, new Rectangle2D.Double(3.8, -10, 6.7, 5.4), BLANCO);
        trazo(c, linea(-10.5, -4.6, -3.8, -4.6), TINTA, 1.2);
        trazo(c, linea(3.8, -4.6, 10.5, -4.6), TINTA, 1.2);
        c.dispose();
    }

    private static void puntosX2(Graphics2D g) {
        ficha(g, new Color(250, 176, 26));
        Shape silueta = Letras.silueta("×2");
        Rectangle2D caja = silueta.getBounds2D();
        double k = 21 / caja.getWidth();
        AffineTransform a = AffineTransform.getScaleInstance(k, k);
        a.translate(-caja.getCenterX(), -caja.getCenterY());
        Shape forma = a.createTransformedShape(silueta);
        trazo(g, forma, TINTA, 3);
        plano(g, forma, BLANCO);
    }

    private static void estrellaPoder(Graphics2D g) {
        ficha(g, new Color(196, 70, 226));
        Path2D forma = estrella(0, 0.8, 11.6, 5.4, 5, 0);
        trazo(g, forma, TINTA, 2.6);
        pieza(g, forma, new Color(255, 250, 160), new Color(255, 184, 36), 0);
        brillo(g, -3.4, -2.6, 2, 1.1);
    }
}
