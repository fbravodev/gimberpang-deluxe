package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.motor.Entrada;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Una columna de botones que se maneja con las flechas y Enter o con el ratón. */
final class Menu {

    private static final double HUECO = 8;

    final String[] textos;
    int elegido;
    private final double x;
    private final double y;
    private final double ancho;
    private final double alto;

    Menu(double x, double y, double ancho, double alto, String... textos) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.textos = textos;
    }

    /** Mueve el cursor y devuelve el botón que se acaba de aceptar, o -1 si ninguno. */
    int actualizar(Entrada entrada) {
        if (entrada.recienPulsada(KeyEvent.VK_UP, KeyEvent.VK_W)) {
            elegir((elegido + textos.length - 1) % textos.length);
        }
        if (entrada.recienPulsada(KeyEvent.VK_DOWN, KeyEvent.VK_S)) {
            elegir((elegido + 1) % textos.length);
        }
        int bajoRaton = bajoRaton(entrada);
        if (bajoRaton >= 0 && (entrada.ratonMovido() || entrada.clic())) {
            elegir(bajoRaton);
        }
        boolean aceptado = entrada.recienPulsada(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)
                || (entrada.clic() && bajoRaton >= 0);
        if (aceptado) {
            Sonido.efecto(Efecto.MENU_ELEGIR);
        }
        return aceptado ? elegido : -1;
    }

    void dibujar(Graphics2D g, double t) {
        for (int i = 0; i < textos.length; i++) {
            Arte.boton(g, textos[i], x, y + i * (alto + HUECO), ancho, alto, i == elegido, t);
        }
    }

    private void elegir(int nuevo) {
        if (nuevo != elegido) {
            elegido = nuevo;
            Sonido.efecto(Efecto.MENU_MOVER);
        }
    }

    /** Índice del botón que hay bajo el ratón, o -1. */
    private int bajoRaton(Entrada entrada) {
        for (int i = 0; i < textos.length; i++) {
            double arriba = y + i * (alto + HUECO);
            boolean dentro = entrada.ratonX() >= x && entrada.ratonX() <= x + ancho && entrada.ratonY() >= arriba
                    && entrada.ratonY() <= arriba + alto;
            if (dentro) {
                return i;
            }
        }
        return -1;
    }
}
