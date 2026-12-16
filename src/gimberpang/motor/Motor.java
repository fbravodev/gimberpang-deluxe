package gimberpang.motor;

import gimberpang.comun.Medidas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Gestor de pantallas: guarda la pantalla actual, la hace avanzar a paso fijo
 * y cambia de una a otra con un fundido a negro. No sabe nada de ventanas,
 * así que también sirve para las pruebas sin ventana.
 */
public final class Motor {

    /** Duración de un paso de lógica: 60 pasos por segundo. */
    public static final double PASO = 1.0 / 60;

    private static final double FUNDIDO = 0.25;

    private final Entrada entrada = new Entrada();
    private Pantalla actual;
    private Pantalla siguiente;
    private double velo = 1;
    private boolean pantallaCompleta;
    private boolean cerrado;

    /** Crea un motor sin pantalla; la primera se pone con {@link #cambiar(Pantalla)}. */
    public Motor() {
    }

    /**
     * Devuelve el teclado y el ratón.
     *
     * @return la entrada
     */
    public Entrada entrada() {
        return entrada;
    }

    /**
     * Devuelve la pantalla que se está mostrando.
     *
     * @return la pantalla actual
     */
    public Pantalla pantalla() {
        return actual;
    }

    /**
     * Cambia de pantalla con un fundido a negro.
     *
     * @param nueva la pantalla nueva
     */
    public void cambiar(Pantalla nueva) {
        if (actual == null) {
            actual = nueva;
        } else {
            siguiente = nueva;
        }
    }

    /**
     * Cambia de pantalla al momento, sin fundido (para la pausa).
     *
     * @param nueva la pantalla nueva
     */
    public void cambiarYa(Pantalla nueva) {
        actual = nueva;
        siguiente = null;
    }

    /** Avanza un paso: el fundido o la pantalla actual. */
    public void paso() {
        if (siguiente != null) {
            velo += PASO / FUNDIDO;
            if (velo >= 1) {
                velo = 1;
                actual = siguiente;
                siguiente = null;
            }
        } else {
            velo = Math.max(0, velo - PASO / FUNDIDO);
            actual.actualizar(PASO);
        }
        entrada.finDePaso();
    }

    /**
     * Dibuja la pantalla actual y, encima, el velo negro del fundido.
     *
     * @param g dónde se dibuja, ya escalado a la superficie lógica
     */
    public void dibujar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        actual.dibujar(g);
        if (velo > 0) {
            g.setColor(new Color(0, 0, 0, (int) (255 * velo)));
            g.fillRect(0, 0, Medidas.ANCHO, Medidas.ALTO);
        }
    }

    /** Avisa a la pantalla actual de que la ventana ha perdido el foco. */
    public void focoPerdido() {
        entrada.soltarTodo();
        actual.alPerderFoco();
    }

    /**
     * Dice si se quiere el juego a pantalla completa.
     *
     * @return true si se quiere pantalla completa
     */
    public boolean pantallaCompleta() {
        return pantallaCompleta;
    }

    /**
     * Pide pantalla completa o ventana. La ventana lo aplica en su siguiente tic.
     *
     * @param completa true para pantalla completa
     */
    public void pantallaCompleta(boolean completa) {
        pantallaCompleta = completa;
    }

    /** Pide cerrar el juego. */
    public void cerrar() {
        cerrado = true;
    }

    /**
     * Dice si se ha pedido cerrar el juego.
     *
     * @return true si hay que salir
     */
    public boolean cerrado() {
        return cerrado;
    }
}
