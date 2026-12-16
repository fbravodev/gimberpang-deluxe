package gimberpang.arte;

import gimberpang.comun.Aspecto;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoArpon;
import gimberpang.comun.TipoBloque;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Fachada del dibujo: lo único que el resto del juego conoce del arte.
 * Todo se dibuja por código sobre la superficie lógica de
 * {@link Medidas#ANCHO} x {@link Medidas#ALTO}.
 *
 * <p>CONTRATO: las firmas públicas de esta clase no se cambian. Cada familia
 * de dibujos vive en su clase de este paquete ({@code Esferas},
 * {@code Heroes}, {@code Fondos}...) y esta fachada solo reparte.</p>
 *
 * <p>Reglas comunes: {@code t} es el tiempo en segundos (para animar); las
 * coordenadas son del centro del dibujo salvo que se diga otra cosa; ningún
 * método deja cambiado el {@code Graphics2D} que recibe (color, trazo,
 * transformación, composición).</p>
 */
public final class Arte {

    /** Texto alineado a la izquierda de x. */
    public static final int IZQUIERDA = -1;
    /** Texto centrado en x. */
    public static final int CENTRO = 0;
    /** Texto alineado a la derecha de x. */
    public static final int DERECHA = 1;

    private Arte() {
    }

    /** Prepara los dibujos. Se llama una vez al arrancar el juego. */
    public static void preparar() {
        Letras.fuente(16);
    }

    // ------------------------------------------------------------ fondos

    /**
     * Dibuja el fondo animado de un mundo, con su suelo, ocupando toda la
     * superficie.
     *
     * @param g     dónde se dibuja
     * @param mundo el mundo
     * @param t     tiempo en segundos
     */
    public static void fondo(Graphics2D g, Mundo mundo, double t) {
        Reloj.t = t;
        Fondos.mundo(g, mundo, t);
    }

    /**
     * Dibuja el fondo animado de los menús, ocupando toda la superficie.
     *
     * @param g dónde se dibuja
     * @param t tiempo en segundos
     */
    public static void fondoMenu(Graphics2D g, double t) {
        Reloj.t = t;
        Fondos.menu(g, t);
    }

    /**
     * Dibuja el logotipo «GimberPang Deluxe».
     *
     * @param g      dónde se dibuja
     * @param cx     centro en x
     * @param cy     centro en y
     * @param escala 1.0 son unos 520 px de ancho
     * @param t      tiempo en segundos
     */
    public static void logo(Graphics2D g, double cx, double cy, double escala, double t) {
        Reloj.t = t;
        Interfaz.logo(g, cx, cy, escala, t);
    }

    // ------------------------------------------------------------ personajes y cosas

    /**
     * Dibuja al héroe. El dibujo mide {@link Medidas#HEROE_ANCHO} x
     * {@link Medidas#HEROE_ALTO}.
     *
     * @param g       dónde se dibuja
     * @param aspecto personaje elegido
     * @param estado  qué está haciendo
     * @param derecha true si mira a la derecha
     * @param xCentro centro en x
     * @param yPies   coordenada y de los pies
     * @param t       tiempo en segundos
     */
    public static void heroe(Graphics2D g, Aspecto aspecto, EstadoHeroe estado, boolean derecha,
                             double xCentro, double yPies, double t) {
        Reloj.t = t;
        Heroes.dibujar(g, aspecto, estado, derecha, xCentro, yPies, t);
    }

    /**
     * Dibuja una esfera.
     *
     * @param g     dónde se dibuja
     * @param tipo  tipo de esfera
     * @param cx    centro en x
     * @param cy    centro en y
     * @param radio radio en píxeles
     * @param giro  ángulo de giro en radianes
     * @param dano  0.0 intacta; hasta 1.0, cada vez más agrietada
     * @param alfa  opacidad de 0.0 a 1.0
     */
    public static void esfera(Graphics2D g, TipoEsfera tipo, double cx, double cy, double radio,
                              double giro, double dano, double alfa) {
        Esferas.dibujar(g, tipo, cx, cy, radio, giro, dano, alfa);
    }

    /**
     * Dibuja un arpón con su cuerda: una línea vertical de {@code yBase} (el
     * suelo) a {@code yPunta}.
     *
     * @param g      dónde se dibuja
     * @param tipo   aspecto del arpón
     * @param x      coordenada x
     * @param yPunta coordenada y de la punta
     * @param yBase  coordenada y de donde sale la cuerda
     * @param t      tiempo en segundos
     */
    public static void arpon(Graphics2D g, TipoArpon tipo, double x, double yPunta, double yBase, double t) {
        Reloj.t = t;
        Arpones.dibujar(g, tipo, x, yPunta, yBase, t);
    }

    /**
     * Dibuja una nave. Miden unos 72 x 36 (avioneta y jet) y 64 x 36 (ovni).
     *
     * @param g       dónde se dibuja
     * @param tipo    tipo de nave
     * @param derecha true si vuela hacia la derecha
     * @param cx      centro en x
     * @param cy      centro en y
     * @param t       tiempo en segundos
     */
    public static void nave(Graphics2D g, TipoNave tipo, boolean derecha, double cx, double cy, double t) {
        Reloj.t = t;
        Naves.dibujar(g, tipo, derecha, cx, cy, t);
    }

    /**
     * Dibuja un objeto recogible (fruta, manzana o poder) dentro de un
     * cuadrado de {@code lado} píxeles. También sirve de icono en el marcador
     * y en la ayuda.
     *
     * @param g    dónde se dibuja
     * @param tipo tipo de objeto
     * @param cx   centro en x
     * @param cy   centro en y
     * @param lado lado del cuadrado (en el juego, 32)
     * @param t    tiempo en segundos
     */
    public static void objeto(Graphics2D g, TipoObjeto tipo, double cx, double cy, double lado, double t) {
        Reloj.t = t;
        Objetos.dibujar(g, tipo, cx, cy, lado, t);
    }

    /**
     * Dibuja un bloque de nivel.
     *
     * @param g     dónde se dibuja
     * @param tipo  tipo de bloque
     * @param mundo mundo del nivel (cambia el material)
     * @param x     esquina izquierda
     * @param y     esquina superior
     * @param ancho ancho
     * @param alto  alto
     */
    public static void bloque(Graphics2D g, TipoBloque tipo, Mundo mundo, double x, double y,
                              double ancho, double alto) {
        Bloques.dibujar(g, tipo, mundo, x, y, ancho, alto);
    }

    /**
     * Dibuja un corazón de vida.
     *
     * @param g     dónde se dibuja
     * @param cx    centro en x
     * @param cy    centro en y
     * @param lado  tamaño
     * @param lleno true si la vida está; false para el hueco vacío
     */
    public static void corazon(Graphics2D g, double cx, double cy, double lado, boolean lleno) {
        Interfaz.corazon(g, cx, cy, lado, lleno);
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
    public static void escudo(Graphics2D g, double cx, double cy, double radio, double t) {
        Reloj.t = t;
        Interfaz.escudo(g, cx, cy, radio, t);
    }

    /**
     * Dibuja un destello redondo y difuminado (para partículas y brillos).
     *
     * @param g     dónde se dibuja
     * @param cx    centro en x
     * @param cy    centro en y
     * @param radio radio
     * @param color color
     * @param alfa  opacidad de 0.0 a 1.0
     */
    public static void destello(Graphics2D g, double cx, double cy, double radio, Color color, double alfa) {
        Interfaz.destello(g, cx, cy, radio, color, alfa);
    }

    // ------------------------------------------------------------ interfaz

    /**
     * Dibuja un panel de interfaz (fondo de menús, marcador y ventanas).
     *
     * @param g     dónde se dibuja
     * @param x     esquina izquierda
     * @param y     esquina superior
     * @param ancho ancho
     * @param alto  alto
     */
    public static void panel(Graphics2D g, double x, double y, double ancho, double alto) {
        Interfaz.panel(g, x, y, ancho, alto);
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
    public static void boton(Graphics2D g, String texto, double x, double y, double ancho, double alto,
                             boolean elegido, double t) {
        Reloj.t = t;
        Interfaz.boton(g, texto, x, y, ancho, alto, elegido, t);
    }

    /**
     * Escribe un texto de interfaz con contorno, legible sobre cualquier fondo.
     *
     * @param g          dónde se dibuja
     * @param texto      el texto
     * @param x          posición x (según la alineación)
     * @param y          línea base
     * @param tamano     tamaño de letra
     * @param color      color
     * @param alineacion {@link #IZQUIERDA}, {@link #CENTRO} o {@link #DERECHA}
     */
    public static void texto(Graphics2D g, String texto, double x, double y, float tamano, Color color,
                             int alineacion) {
        Letras.texto(g, texto, x, y, tamano, color, alineacion);
    }

    /**
     * Escribe un título grande y llamativo, centrado.
     *
     * @param g      dónde se dibuja
     * @param texto  el texto
     * @param cx     centro en x
     * @param y      línea base
     * @param tamano tamaño de letra
     * @param color  color
     */
    public static void titulo(Graphics2D g, String texto, double cx, double y, float tamano, Color color) {
        Letras.titulo(g, texto, cx, y, tamano, color);
    }

    /**
     * Mide el ancho de un texto escrito con {@link #texto}.
     *
     * @param g      dónde se dibujaría
     * @param texto  el texto
     * @param tamano tamaño de letra
     * @return ancho en píxeles
     */
    public static int anchoTexto(Graphics2D g, String texto, float tamano) {
        return Letras.ancho(g, texto, tamano);
    }

    /**
     * Devuelve la letra de la interfaz.
     *
     * @param tamano tamaño de letra
     * @return la fuente
     */
    public static Font fuente(float tamano) {
        return Letras.fuente(tamano);
    }

    // ------------------------------------------------------------ colores

    /**
     * Color principal de un tipo de esfera (para sus partículas).
     *
     * @param tipo tipo de esfera
     * @return el color
     */
    public static Color color(TipoEsfera tipo) {
        return Esferas.color(tipo);
    }

    /**
     * Color característico de un mundo (para carteles y partículas).
     *
     * @param mundo el mundo
     * @return el color
     */
    public static Color colorMundo(Mundo mundo) {
        return switch (mundo) {
            case PLAYA -> new Color(255, 190, 72);
            case BOSQUE -> new Color(84, 178, 96);
            case CIUDAD -> new Color(228, 98, 190);
            case VOLCAN -> new Color(242, 94, 52);
            case GLACIAR -> new Color(112, 206, 246);
            case ESPACIO -> new Color(126, 110, 238);
        };
    }
}
