package gimberpang.arte;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Almacén de «sellos»: dibujos que no cambian y se pintan una sola vez en
 * una imagen, a la resolución real de la ventana, para estamparlos después
 * muy deprisa. Todas las familias guardan aquí lo que es caro de dibujar.
 */
final class Lienzos {

    /**
     * Un dibujo ya pintado.
     *
     * @param imagen la imagen, con el origen del dibujo en su centro
     * @param escala píxeles reales por cada píxel lógico
     */
    record Sello(BufferedImage imagen, double escala) {
    }

    /** Familia de los fondos. */
    static final int FONDOS = 1;
    /** Familia de las esferas. */
    static final int ESFERAS = 2;
    /** Familia de los arpones. */
    static final int ARPONES = 3;
    /** Familia de las naves. */
    static final int NAVES = 4;
    /** Familia de los objetos. */
    static final int OBJETOS = 5;
    /** Familia de los bloques. */
    static final int BLOQUES = 6;
    /** Familia de la interfaz. */
    static final int INTERFAZ = 7;

    /** Por encima de esta escala los sellos se amplían al estampar. */
    private static final double ESCALA_MAXIMA = 3;
    /** Memoria máxima que pueden ocupar los sellos, en bytes. */
    private static final long MEMORIA_MAXIMA = 192L * 1024 * 1024;
    /** Fotogramas seguidos con una escala nueva antes de rehacer los sellos. */
    private static final int ESPERA = 20;

    private static final Map<Long, Sello> SELLOS = new LinkedHashMap<>(256, 0.75f, true);
    private static final AffineTransform SIN_ESCALA = new AffineTransform();
    private static long memoria;
    private static double escala = 1;
    private static double candidata;
    private static int vistas;

    private Lienzos() {
    }

    /**
     * Mira a qué escala se está pintando la superficie del juego. La llaman
     * los fondos, que son lo primero de cada fotograma. Si la escala cambia
     * (se ha cambiado el tamaño de la ventana) y se mantiene, se tiran los
     * sellos para rehacerlos nítidos.
     *
     * @param g lienzo del fotograma
     */
    static void mirar(Graphics2D g) {
        AffineTransform a = g.getTransform();
        double vista = Math.sqrt(Math.abs(a.getScaleX() * a.getScaleY() - a.getShearX() * a.getShearY()));
        vista = Math.round(Math.min(vista, ESCALA_MAXIMA) * 1000) / 1000.0;
        if (vista == escala) {
            vistas = 0;
        } else if (SELLOS.isEmpty()) {
            escala = vista;
        } else if (vista != candidata) {
            candidata = vista;
            vistas = 1;
        } else if (++vistas >= ESPERA) {
            escala = vista;
            vaciar();
        }
    }

    /** Tira todos los sellos guardados. */
    static void vaciar() {
        SELLOS.clear();
        memoria = 0;
    }

    /**
     * Fabrica la clave de un sello.
     *
     * @param familia número de la familia de dibujos (cada clase usa el suyo)
     * @param a       primer dato (de 0 a 65535)
     * @param b       segundo dato (de 0 a 65535)
     * @param c       tercer dato (de 0 a 65535)
     * @return la clave
     */
    static long clave(int familia, int a, int b, int c) {
        return ((long) familia << 48) | ((long) a << 32) | ((long) b << 16) | c;
    }

    /**
     * Devuelve el sello de una clave; si no existe, lo pinta.
     *
     * @param clave  clave del sello
     * @param ancho  ancho lógico del dibujo
     * @param alto   alto lógico del dibujo
     * @param opaco  true si el dibujo tapa todo su rectángulo
     * @param pintor quien lo pinta, en coordenadas lógicas y con el origen en el centro
     * @return el sello
     */
    static Sello sello(long clave, double ancho, double alto, boolean opaco, Consumer<Graphics2D> pintor) {
        Sello s = SELLOS.get(clave);
        if (s == null) {
            s = pintar(ancho, alto, opaco, pintor);
            SELLOS.put(clave, s);
            memoria += peso(s);
            Iterator<Sello> viejos = SELLOS.values().iterator();
            while (memoria > MEMORIA_MAXIMA && SELLOS.size() > 1) {
                memoria -= peso(viejos.next());
                viejos.remove();
            }
        }
        return s;
    }

    /**
     * Estampa un sello con su centro en un punto.
     *
     * @param g  lienzo
     * @param s  sello
     * @param cx centro en x
     * @param cy centro en y
     */
    static void estampar(Graphics2D g, Sello s, double cx, double cy) {
        AffineTransform a = g.getTransform();
        if (directo(a, s)) {
            Point2D p = a.transform(new Point2D.Double(cx, cy), null);
            g.setTransform(SIN_ESCALA);
            g.drawImage(s.imagen, (int) Math.round(p.getX() - s.imagen.getWidth() / 2.0),
                    (int) Math.round(p.getY() - s.imagen.getHeight() / 2.0), null);
            g.setTransform(a);
        } else {
            estampar(g, s, cx, cy, 0, 1, 1);
        }
    }

    /**
     * Estampa solo la parte de arriba de un sello (sirve para la cuerda del
     * arpón, que se va alargando).
     *
     * @param g       lienzo
     * @param s       sello
     * @param cx      centro en x
     * @param yArriba dónde queda el borde superior del sello
     * @param alto    cuánto alto del sello se estampa, en píxeles lógicos
     */
    static void estamparTramo(Graphics2D g, Sello s, double cx, double yArriba, double alto) {
        AffineTransform a = g.getTransform();
        int w = s.imagen.getWidth();
        int filas = (int) Math.min(s.imagen.getHeight(), Math.round(alto * s.escala));
        if (directo(a, s)) {
            Point2D p = a.transform(new Point2D.Double(cx, yArriba), null);
            g.setTransform(SIN_ESCALA);
            g.translate(Math.round(p.getX() - w / 2.0), Math.round(p.getY()));
        } else {
            g.translate(cx, yArriba);
            g.scale(1 / s.escala, 1 / s.escala);
            g.translate(-w / 2.0, 0);
        }
        g.drawImage(s.imagen, 0, 0, w, filas, 0, 0, w, filas, null);
        g.setTransform(a);
    }

    /** Dice si un sello se puede estampar píxel a píxel con esta transformación. */
    private static boolean directo(AffineTransform a, Sello s) {
        return a.getShearX() == 0 && a.getShearY() == 0 && Math.abs(a.getScaleX() - s.escala) < 0.0005
                && Math.abs(a.getScaleY() - s.escala) < 0.0005;
    }

    /**
     * Estampa un sello girado y estirado.
     *
     * @param g       lienzo
     * @param s       sello
     * @param cx      centro en x
     * @param cy      centro en y
     * @param giro    giro en radianes
     * @param escalaX estirado horizontal (1 es su tamaño)
     * @param escalaY estirado vertical (1 es su tamaño)
     */
    static void estampar(Graphics2D g, Sello s, double cx, double cy, double giro, double escalaX,
                         double escalaY) {
        AffineTransform a = new AffineTransform();
        a.translate(cx, cy);
        a.rotate(giro);
        a.scale(escalaX / s.escala, escalaY / s.escala);
        a.translate(-s.imagen.getWidth() / 2.0, -s.imagen.getHeight() / 2.0);
        g.drawImage(s.imagen, a, null);
    }

    /**
     * Talla del sello para un dibujo de cierto tamaño: el múltiplo de 4
     * igual o superior. Así los tamaños del juego (20 y 32) se estampan tal
     * cual y los intermedios se reducen un poco.
     *
     * @param lado tamaño pedido
     * @return la talla
     */
    static int talla(double lado) {
        return Math.max(8, (int) Math.ceil(lado / 4 - 0.001) * 4);
    }

    /**
     * Estampa un sello de talla: directo si coincide con el tamaño pedido y
     * reducido si no.
     *
     * @param g      lienzo
     * @param s      sello
     * @param cx     centro en x
     * @param cy     centro en y
     * @param factor tamaño pedido entre talla
     */
    static void estampar(Graphics2D g, Sello s, double cx, double cy, double factor) {
        if (factor == 1) {
            estampar(g, s, cx, cy);
        } else {
            estampar(g, s, cx, cy, 0, factor, factor);
        }
    }

    private static Sello pintar(double ancho, double alto, boolean opaco, Consumer<Graphics2D> pintor) {
        int w = Math.max(2, (int) Math.ceil(ancho * escala / 2) * 2);
        int h = Math.max(2, (int) Math.ceil(alto * escala / 2) * 2);
        BufferedImage imagen = new BufferedImage(w, h,
                opaco ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D base = imagen.createGraphics();
        Graphics2D g = Pincel.copia(base);
        g.translate(w / 2.0, h / 2.0);
        g.scale(escala, escala);
        pintor.accept(g);
        g.dispose();
        base.dispose();
        return new Sello(imagen, escala);
    }

    private static long peso(Sello s) {
        return 4L * s.imagen.getWidth() * s.imagen.getHeight();
    }
}
