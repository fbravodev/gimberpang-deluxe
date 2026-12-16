package gimberpang.motor;

import java.awt.Graphics2D;

/** Una pantalla del juego: avanza a paso fijo y se dibuja sobre la superficie lógica. */
public interface Pantalla {

    /**
     * Avanza un paso de lógica.
     *
     * @param dt duración del paso en segundos
     */
    void actualizar(double dt);

    /**
     * Dibuja la pantalla entera.
     *
     * @param g dónde se dibuja, ya escalado a la superficie lógica
     */
    void dibujar(Graphics2D g);

    /** Avisa de que la ventana ha perdido el foco. */
    void alPerderFoco();
}
