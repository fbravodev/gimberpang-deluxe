package gimberpang.motor;

import java.util.HashSet;
import java.util.Set;

/**
 * Estado del teclado y del ratón. La ventana apunta aquí lo que pasa y las
 * pantallas lo consultan en cada paso. Las coordenadas del ratón están en la
 * superficie lógica.
 */
public final class Entrada {

    private final Set<Integer> pulsadas = new HashSet<>();
    private final Set<Integer> recien = new HashSet<>();
    private final StringBuilder escrito = new StringBuilder();
    private double ratonX;
    private double ratonY;
    private boolean ratonMovido;
    private boolean clic;

    /** Crea una entrada sin teclas ni clics. */
    public Entrada() {
    }

    /**
     * Apunta que se ha pulsado una tecla. Las repeticiones automáticas se ignoran.
     *
     * @param codigo código de {@link java.awt.event.KeyEvent}
     */
    public void teclaPulsada(int codigo) {
        if (pulsadas.add(codigo)) {
            recien.add(codigo);
        }
    }

    /**
     * Apunta que se ha soltado una tecla.
     *
     * @param codigo código de {@link java.awt.event.KeyEvent}
     */
    public void teclaSoltada(int codigo) {
        pulsadas.remove(codigo);
    }

    /**
     * Apunta un carácter escrito (para los nombres).
     *
     * @param caracter el carácter
     */
    public void caracterEscrito(char caracter) {
        escrito.append(caracter);
    }

    /**
     * Apunta que el ratón se ha movido.
     *
     * @param x posición x
     * @param y posición y
     */
    public void ratonMovido(double x, double y) {
        ratonX = x;
        ratonY = y;
        ratonMovido = true;
    }

    /**
     * Apunta un clic del ratón.
     *
     * @param x posición x
     * @param y posición y
     */
    public void ratonPulsado(double x, double y) {
        ratonX = x;
        ratonY = y;
        clic = true;
    }

    /** Suelta todas las teclas (al perder el foco). */
    public void soltarTodo() {
        pulsadas.clear();
    }

    /**
     * Dice si alguna de las teclas está pulsada ahora.
     *
     * @param codigos códigos de tecla
     * @return true si alguna está pulsada
     */
    public boolean pulsada(int... codigos) {
        for (int codigo : codigos) {
            if (pulsadas.contains(codigo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Dice si alguna de las teclas se ha pulsado en este paso.
     *
     * @param codigos códigos de tecla
     * @return true si alguna se acaba de pulsar
     */
    public boolean recienPulsada(int... codigos) {
        for (int codigo : codigos) {
            if (recien.contains(codigo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve lo escrito en este paso.
     *
     * @return los caracteres escritos
     */
    public String escrito() {
        return escrito.toString();
    }

    /**
     * Devuelve la posición x del ratón.
     *
     * @return x en la superficie lógica
     */
    public double ratonX() {
        return ratonX;
    }

    /**
     * Devuelve la posición y del ratón.
     *
     * @return y en la superficie lógica
     */
    public double ratonY() {
        return ratonY;
    }

    /**
     * Dice si el ratón se ha movido en este paso.
     *
     * @return true si se ha movido
     */
    public boolean ratonMovido() {
        return ratonMovido;
    }

    /**
     * Dice si ha habido un clic en este paso.
     *
     * @return true si se ha hecho clic
     */
    public boolean clic() {
        return clic;
    }

    /** Olvida lo que solo vale para un paso. Lo llama el motor al final de cada paso. */
    public void finDePaso() {
        recien.clear();
        escrito.setLength(0);
        ratonMovido = false;
        clic = false;
    }
}
