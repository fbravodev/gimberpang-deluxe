package gimberpang.arte;

import static gimberpang.arte.Pincel.BLANCO;
import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.limitar;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.trazo;

import java.awt.Color;
import java.awt.Font;
import java.awt.LinearGradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * La letra del juego y los textos con contorno. Busca en el sistema una
 * letra redonda y gruesa; si no hay ninguna, usa la letra sin remates de
 * Java, que existe en cualquier ordenador.
 */
final class Letras {

    /** Letras redondas y gruesas, de la más deseada a la menos. */
    private static final String[] PREFERIDAS = {"Arial Rounded MT Bold", "Varela Round", "Nunito", "Fredoka",
        "Baloo 2", "Segoe UI Black", "Verdana", "DejaVu Sans"};
    /** Letras que el juego tiene que poder escribir. */
    private static final String PRUEBA = "ÁÉÍÓÚÜÑáéíóúüñ¡!¿?·×0123456789";
    /** Tamaño al que se guardan las siluetas de los títulos. */
    private static final float MOLDE = 100f;
    /** Títulos distintos que se recuerdan. */
    private static final int TITULOS_MAXIMOS = 64;
    /** Las ocho direcciones del contorno de los textos. */
    private static final float[] BORDE_X = {1f, 0.7f, 0f, -0.7f, -1f, -0.7f, 0f, 0.7f};
    private static final float[] BORDE_Y = {0f, 0.7f, 1f, 0.7f, 0f, -0.7f, -1f, -0.7f};

    private static final Font SEGURA = new Font(Font.SANS_SERIF, Font.BOLD, 1);
    private static final Font BASE = elegir();
    private static final Map<Integer, Font> TAMANOS = new HashMap<>();
    private static final Map<String, Shape> TITULOS = new LinkedHashMap<>(32, 0.75f, true);
    private static final FontRenderContext MEDIDA = new FontRenderContext(null, true, true);

    private Letras() {
    }

    private static Font elegir() {
        List<String> instaladas = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String nombre : PREFERIDAS) {
            int estilo = nombre.endsWith("Bold") || nombre.endsWith("Black") ? Font.PLAIN : Font.BOLD;
            Font f = new Font(nombre, estilo, 1);
            if (instaladas.contains(nombre) && f.canDisplayUpTo(PRUEBA) == -1) {
                return f;
            }
        }
        return SEGURA;
    }

    /**
     * Devuelve la letra de la interfaz.
     *
     * @param tamano tamaño de letra
     * @return la fuente
     */
    static Font fuente(float tamano) {
        int cuartos = Math.max(4, Math.round(tamano * 4));
        if (TAMANOS.size() > 512) {
            TAMANOS.clear();
        }
        return TAMANOS.computeIfAbsent(cuartos, c -> BASE.deriveFont(c / 4f));
    }

    /**
     * Devuelve la letra con la que se escribe un texto: la de la interfaz o,
     * si le falta algún signo, la letra segura de Java.
     *
     * @param texto  el texto
     * @param tamano tamaño de letra
     * @return la fuente
     */
    static Font fuentePara(String texto, float tamano) {
        Font f = fuente(tamano);
        return f.canDisplayUpTo(texto) == -1 ? f : SEGURA.deriveFont(f.getSize2D());
    }

    /**
     * Mide el ancho de un texto.
     *
     * @param g      dónde se dibujaría
     * @param texto  el texto
     * @param tamano tamaño de letra
     * @return ancho en píxeles
     */
    static int ancho(Graphics2D g, String texto, float tamano) {
        return g.getFontMetrics(fuentePara(texto, tamano)).stringWidth(texto);
    }

    /**
     * Escribe un texto con contorno y sombra.
     *
     * @param g          dónde se dibuja
     * @param texto      el texto
     * @param x          posición x (según la alineación)
     * @param y          línea base
     * @param tamano     tamaño de letra
     * @param color      color
     * @param alineacion {@link Arte#IZQUIERDA}, {@link Arte#CENTRO} o {@link Arte#DERECHA}
     */
    static void texto(Graphics2D g, String texto, double x, double y, float tamano, Color color,
                      int alineacion) {
        Graphics2D c = copia(g);
        c.setFont(fuentePara(texto, tamano));
        int ancho = c.getFontMetrics().stringWidth(texto);
        float xi = (float) (alineacion == Arte.CENTRO ? x - ancho / 2.0 : alineacion == Arte.DERECHA ? x - ancho : x);
        float yb = (float) y;
        float r = (float) limitar(tamano / 13.0, 1, 2.4);
        boolean oscuro = color.getRed() * 3 + color.getGreen() * 6 + color.getBlue() < 900;
        c.setColor(alfa(oscuro ? BLANCO : TINTA, color.getAlpha() / 255.0 * 0.92));
        c.drawString(texto, xi, yb + r * 2);
        for (int i = 0; i < BORDE_X.length; i++) {
            c.drawString(texto, xi + BORDE_X[i] * r, yb + BORDE_Y[i] * r);
        }
        c.setColor(color);
        c.drawString(texto, xi, yb);
        c.dispose();
    }

    /**
     * Escribe un título grande: contorno grueso, sombra y relleno con
     * degradado, centrado.
     *
     * @param g      dónde se dibuja
     * @param texto  el texto
     * @param cx     centro en x
     * @param y      línea base
     * @param tamano tamaño de letra
     * @param color  color
     */
    static void titulo(Graphics2D g, String texto, double cx, double y, float tamano, Color color) {
        Graphics2D c = copia(g);
        Shape silueta = silueta(texto);
        Rectangle2D caja = silueta.getBounds2D();
        double k = tamano / MOLDE;
        c.translate(cx - caja.getCenterX() * k, y);
        c.scale(k, k);
        Color borde = alfa(TINTA, color.getAlpha() / 255.0);
        c.translate(0, 7);
        trazo(c, silueta, borde, 15);
        c.translate(0, -7);
        trazo(c, silueta, borde, 15);
        c.setPaint(new LinearGradientPaint(0f, (float) caja.getMinY(), 0f, (float) caja.getMaxY(),
                new float[] {0f, 0.55f, 1f}, new Color[] {claro(color, 0.55), color, oscuro(color, 0.2)}));
        c.fill(silueta);
        c.dispose();
    }

    /**
     * Devuelve la silueta de un texto escrito con la letra del juego a
     * tamaño {@value #MOLDE}, con la línea base en y = 0 y empezando en
     * x = 0. Se guardan las últimas para no recalcularlas en cada fotograma.
     *
     * @param texto el texto
     * @return la silueta
     */
    static Shape silueta(String texto) {
        Shape s = TITULOS.get(texto);
        if (s == null) {
            s = fuentePara(texto, MOLDE).createGlyphVector(MEDIDA, texto).getOutline();
            if (TITULOS.size() >= TITULOS_MAXIMOS) {
                TITULOS.remove(TITULOS.keySet().iterator().next());
            }
            TITULOS.put(texto, s);
        }
        return s;
    }
}
