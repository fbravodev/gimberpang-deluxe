package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.Medidas;
import gimberpang.datos.Opciones;
import gimberpang.motor.Entrada;
import gimberpang.motor.Pantalla;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Lo común a todas las pantallas: la sesión, el tiempo para animar y los dibujos que se repiten. */
abstract class PantallaBase implements Pantalla {

    static final Color BLANCO = Color.WHITE;
    static final Color AMARILLO = new Color(255, 220, 80);
    static final Color CIAN = new Color(140, 230, 255);
    static final Color GRIS = new Color(190, 190, 210);
    static final Color ROJO = new Color(255, 90, 90);
    static final double CENTRO_X = Medidas.ANCHO / 2.0;

    final Sesion sesion;
    final Entrada entrada;
    /** Segundos que lleva abierta la pantalla. */
    double t;

    PantallaBase(Sesion sesion) {
        this.sesion = sesion;
        this.entrada = sesion.motor.entrada();
    }

    @Override
    public final void actualizar(double dt) {
        t += dt;
        sesion.teclasGlobales(escribiendo());
        paso(dt);
    }

    @Override
    public void alPerderFoco() {
    }

    /** Lo que hace cada pantalla en un paso. */
    abstract void paso(double dt);

    /** Dice si la pantalla está pidiendo un nombre; entonces las letras no son atajos. */
    boolean escribiendo() {
        return false;
    }

    /** Cambia a otra pantalla con fundido. */
    void ir(Pantalla nueva) {
        sesion.motor.cambiar(nueva);
    }

    /** Dice si se ha pedido volver atrás (Esc o P) y hace sonar el aviso. */
    boolean atras() {
        boolean pedido = entrada.recienPulsada(KeyEvent.VK_ESCAPE, KeyEvent.VK_P);
        if (pedido) {
            Sonido.efecto(Efecto.MENU_ATRAS);
        }
        return pedido;
    }

    /** Aplica a un nombre lo que se acaba de teclear: letras, números, espacios y borrar. */
    String editarNombre(String nombre) {
        StringBuilder nuevo = new StringBuilder(nombre);
        for (char c : entrada.escrito().toUpperCase().toCharArray()) {
            if (c == '\b' && nuevo.length() > 0) {
                nuevo.setLength(nuevo.length() - 1);
            }
            if ((Character.isLetterOrDigit(c) || c == ' ') && nuevo.length() < Opciones.LARGO_NOMBRE) {
                nuevo.append(c);
            }
        }
        return nuevo.toString();
    }

    /** Dibuja el fondo de los menús y el título de la pantalla. */
    void cabecera(Graphics2D g, String titulo) {
        Arte.fondoMenu(g, t);
        Arte.titulo(g, titulo, CENTRO_X, 72, 40f, AMARILLO);
    }

    /** Escribe la línea de ayuda de abajo. */
    void pie(Graphics2D g, String texto) {
        Arte.texto(g, texto, CENTRO_X, 526, 13f, GRIS, Arte.CENTRO);
    }

    /** Escribe un texto largo partiéndolo en líneas. Devuelve la y de la línea siguiente. */
    double parrafo(Graphics2D g, String texto, double x, double y, double ancho, float tamano, Color color) {
        double yLinea = y;
        String linea = "";
        for (String palabra : texto.split(" ")) {
            String masLarga = linea.isEmpty() ? palabra : linea + " " + palabra;
            if (!linea.isEmpty() && Arte.anchoTexto(g, masLarga, tamano) > ancho) {
                Arte.texto(g, linea, x, yLinea, tamano, color, Arte.IZQUIERDA);
                yLinea += tamano * 1.4;
                linea = palabra;
            } else {
                linea = masLarga;
            }
        }
        Arte.texto(g, linea, x, yLinea, tamano, color, Arte.IZQUIERDA);
        return yLinea + tamano * 1.4;
    }
}
