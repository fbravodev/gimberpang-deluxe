package gimberpang.arte;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Herramientas comunes de dibujo: colores, formas y la manera única de
 * pintar una pieza (degradado suave y contorno oscuro). Todas las familias de
 * dibujos usan estas mismas herramientas para que el estilo sea uniforme.
 */
final class Pincel {

    /** Color del contorno de todos los dibujos: un morado casi negro. */
    static final Color TINTA = new Color(34, 22, 52);
    /** Blanco. */
    static final Color BLANCO = Color.WHITE;

    private Pincel() {
    }

    // ------------------------------------------------------------ lienzo

    /**
     * Devuelve una copia del lienzo lista para dibujar con suavizado. Cada
     * dibujo trabaja sobre su copia y la suelta al acabar, así nunca deja
     * cambiado el lienzo que recibió.
     *
     * @param g lienzo recibido
     * @return la copia
     */
    static Graphics2D copia(Graphics2D g) {
        Graphics2D c = (Graphics2D) g.create();
        c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        c.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        c.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return c;
    }

    /**
     * Multiplica la opacidad con la que se dibuja a partir de ahora.
     *
     * @param g    lienzo
     * @param alfa opacidad de 0.0 a 1.0
     */
    static void opacidad(Graphics2D g, double alfa) {
        Composite actual = g.getComposite();
        float previa = actual instanceof AlphaComposite a ? a.getAlpha() : 1f;
        g.setComposite(AlphaComposite.SrcOver.derive((float) limitar(previa * alfa, 0, 1)));
    }

    // ------------------------------------------------------------ colores

    /**
     * Mezcla dos colores.
     *
     * @param a primer color
     * @param b segundo color
     * @param f cuánto del segundo, de 0.0 a 1.0
     * @return la mezcla (conserva la opacidad del primero)
     */
    static Color mezcla(Color a, Color b, double f) {
        double k = limitar(f, 0, 1);
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * k),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * k),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * k), a.getAlpha());
    }

    /**
     * Aclara un color.
     *
     * @param c color
     * @param f cuánto, de 0.0 a 1.0
     * @return el color más claro
     */
    static Color claro(Color c, double f) {
        return mezcla(c, BLANCO, f);
    }

    /**
     * Oscurece un color hacia la tinta del contorno.
     *
     * @param c color
     * @param f cuánto, de 0.0 a 1.0
     * @return el color más oscuro
     */
    static Color oscuro(Color c, double f) {
        return mezcla(c, TINTA, f);
    }

    /**
     * Devuelve un color con otra opacidad.
     *
     * @param c    color
     * @param alfa opacidad de 0.0 a 1.0
     * @return el color translúcido
     */
    static Color alfa(Color c, double alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.round(255 * limitar(alfa, 0, 1)));
    }

    // ------------------------------------------------------------ pintar

    /**
     * Pinta una pieza al estilo del juego: degradado vertical suave y
     * contorno de tinta.
     *
     * @param g      lienzo
     * @param forma  forma de la pieza
     * @param arriba color de la parte alta
     * @param abajo  color de la parte baja
     * @param grosor grosor del contorno (0 para no dibujarlo)
     */
    static void pieza(Graphics2D g, Shape forma, Color arriba, Color abajo, double grosor) {
        Rectangle2D caja = forma.getBounds2D();
        g.setPaint(new GradientPaint(0f, (float) caja.getMinY(), arriba, 0f, (float) caja.getMaxY() + 0.01f, abajo));
        g.fill(forma);
        if (grosor > 0) {
            trazo(g, forma, TINTA, grosor);
        }
    }

    /**
     * Pinta una pieza de un solo color con su tono oscuro abajo.
     *
     * @param g      lienzo
     * @param forma  forma de la pieza
     * @param color  color principal
     * @param grosor grosor del contorno (0 para no dibujarlo)
     */
    static void pieza(Graphics2D g, Shape forma, Color color, double grosor) {
        pieza(g, forma, claro(color, 0.18), oscuro(color, 0.22), grosor);
    }

    /**
     * Rellena una forma de un color liso.
     *
     * @param g     lienzo
     * @param forma forma
     * @param color color
     */
    static void plano(Graphics2D g, Shape forma, Color color) {
        g.setPaint(color);
        g.fill(forma);
    }

    /**
     * Dibuja el borde de una forma con puntas y uniones redondas.
     *
     * @param g      lienzo
     * @param forma  forma
     * @param color  color
     * @param grosor grosor de la línea
     */
    static void trazo(Graphics2D g, Shape forma, Color color, double grosor) {
        g.setPaint(color);
        g.setStroke(new BasicStroke((float) grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(forma);
    }

    /**
     * Rellena una forma con un degradado redondo: del color del centro al
     * del borde.
     *
     * @param g      lienzo
     * @param forma  forma
     * @param cx     centro del degradado en x
     * @param cy     centro del degradado en y
     * @param radio  radio del degradado
     * @param pasos  posiciones de 0.0 a 1.0, crecientes
     * @param tonos  color de cada posición
     */
    static void redondo(Graphics2D g, Shape forma, double cx, double cy, double radio, float[] pasos,
                        Color[] tonos) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) radio, pasos, tonos));
        g.fill(forma);
    }

    // ------------------------------------------------------------ formas

    /**
     * Círculo.
     *
     * @param cx centro en x
     * @param cy centro en y
     * @param r  radio
     * @return la forma
     */
    static Shape circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
    }

    /**
     * Óvalo.
     *
     * @param cx centro en x
     * @param cy centro en y
     * @param rx radio horizontal
     * @param ry radio vertical
     * @return la forma
     */
    static Shape ovalo(double cx, double cy, double rx, double ry) {
        return new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2);
    }

    /**
     * Rectángulo de esquinas redondas.
     *
     * @param x     esquina izquierda
     * @param y     esquina superior
     * @param ancho ancho
     * @param alto  alto
     * @param radio radio de las esquinas
     * @return la forma
     */
    static Shape caja(double x, double y, double ancho, double alto, double radio) {
        return new RoundRectangle2D.Double(x, y, ancho, alto, radio * 2, radio * 2);
    }

    /**
     * Polígono cerrado de lados rectos.
     *
     * @param xy coordenadas x, y de cada vértice
     * @return la forma
     */
    static Path2D poligono(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        p.closePath();
        return p;
    }

    /**
     * Línea quebrada abierta.
     *
     * @param xy coordenadas x, y de cada punto
     * @return la forma
     */
    static Path2D linea(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        return p;
    }

    /**
     * Curva suave abierta que pasa por los puntos dados.
     *
     * @param xy coordenadas x, y de cada punto (al menos dos puntos)
     * @return la forma
     */
    static Path2D curva(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        anadirCurva(p, xy);
        return p;
    }

    /**
     * Forma cerrada de bordes suaves que pasa por los puntos dados.
     *
     * @param xy coordenadas x, y de cada punto (al menos tres puntos)
     * @return la forma
     */
    static Path2D mancha(double... xy) {
        int n = xy.length / 2;
        Path2D p = new Path2D.Double();
        p.moveTo((xy[0] + xy[2 * n - 2]) / 2, (xy[1] + xy[2 * n - 1]) / 2);
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            p.quadTo(xy[2 * i], xy[2 * i + 1], (xy[2 * i] + xy[2 * j]) / 2, (xy[2 * i + 1] + xy[2 * j + 1]) / 2);
        }
        p.closePath();
        return p;
    }

    /**
     * Estrella.
     *
     * @param cx      centro en x
     * @param cy      centro en y
     * @param fuera   radio de las puntas
     * @param dentro  radio de los entrantes
     * @param puntas  número de puntas
     * @param giro    ángulo de la primera punta, en radianes (0 es arriba)
     * @return la forma
     */
    static Path2D estrella(double cx, double cy, double fuera, double dentro, int puntas, double giro) {
        double[] xy = new double[puntas * 4];
        for (int i = 0; i < puntas * 2; i++) {
            double r = i % 2 == 0 ? fuera : dentro;
            double a = giro + Math.PI * i / puntas;
            xy[2 * i] = cx + Math.sin(a) * r;
            xy[2 * i + 1] = cy - Math.cos(a) * r;
        }
        return poligono(xy);
    }

    /**
     * Corazón.
     *
     * @param cx   centro en x
     * @param cy   centro en y
     * @param lado tamaño del cuadrado que ocupa
     * @return la forma
     */
    static Path2D corazon(double cx, double cy, double lado) {
        double u = lado / 2;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy + u * 0.9);
        p.curveTo(cx - u * 0.35, cy + u * 0.55, cx - u * 1.0, cy + u * 0.1, cx - u * 1.0, cy - u * 0.35);
        p.curveTo(cx - u * 1.0, cy - u * 0.95, cx - u * 0.2, cy - u * 1.0, cx, cy - u * 0.42);
        p.curveTo(cx + u * 0.2, cy - u * 1.0, cx + u * 1.0, cy - u * 0.95, cx + u * 1.0, cy - u * 0.35);
        p.curveTo(cx + u * 1.0, cy + u * 0.1, cx + u * 0.35, cy + u * 0.55, cx, cy + u * 0.9);
        p.closePath();
        return p;
    }

    private static void anadirCurva(Path2D p, double[] xy) {
        int n = xy.length / 2;
        for (int i = 0; i < n - 1; i++) {
            double x0 = xy[2 * Math.max(i - 1, 0)];
            double y0 = xy[2 * Math.max(i - 1, 0) + 1];
            double x1 = xy[2 * i];
            double y1 = xy[2 * i + 1];
            double x2 = xy[2 * i + 2];
            double y2 = xy[2 * i + 3];
            double x3 = xy[2 * Math.min(i + 2, n - 1)];
            double y3 = xy[2 * Math.min(i + 2, n - 1) + 1];
            p.curveTo(x1 + (x2 - x0) / 6, y1 + (y2 - y0) / 6, x2 - (x3 - x1) / 6, y2 - (y3 - y1) / 6, x2, y2);
        }
    }

    // ------------------------------------------------------------ números

    /**
     * Limita un número a un intervalo.
     *
     * @param v   valor
     * @param min mínimo
     * @param max máximo
     * @return el valor dentro del intervalo
     */
    static double limitar(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    /**
     * Número fijo «al azar» de 0.0 a 1.0: la misma semilla da siempre el
     * mismo número, así los dibujos salen iguales cada vez.
     *
     * @param semilla semilla
     * @return número de 0.0 (incluido) a 1.0 (excluido)
     */
    static double azar(int semilla) {
        int h = semilla * 374761393 + 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    /**
     * Parte decimal de un número, siempre de 0.0 a 1.0 (sirve para repetir
     * una animación en bucle).
     *
     * @param v valor
     * @return la parte decimal
     */
    static double ciclo(double v) {
        return v - Math.floor(v);
    }
}
