package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Cómo jugar: los controles y la leyenda con el dibujo de cada esfera, objeto y nave. */
public final class PantallaAyuda extends PantallaBase {

    private static final String[] PAGINAS = {"Controles", "Esferas", "Fruta y vida", "Poderes", "Naves y puntos"};
    private static final String[][] CONTROLES = {
        {"Mover", "Flechas izquierda y derecha, o A y D"},
        {"Disparar", "Espacio, flecha arriba o W"},
        {"Pausa / atrás", "P o Esc"},
        {"Aceptar", "Enter"},
        {"Pantalla completa", "F11 (también en Opciones)"},
        {"Silenciar", "M"}};
    private static final double ALTO_FILA = 35;
    private static final double Y_FILAS = 142;

    private final Menu menu = new Menu(40, 492, 140, 30, "Volver");
    private int pagina;

    /**
     * Crea la pantalla.
     *
     * @param sesion motor y datos
     */
    public PantallaAyuda(Sesion sesion) {
        super(sesion);
    }

    @Override
    void paso(double dt) {
        int cambio = (entrada.recienPulsada(KeyEvent.VK_RIGHT, KeyEvent.VK_D) ? 1 : 0)
                - (entrada.recienPulsada(KeyEvent.VK_LEFT, KeyEvent.VK_A) ? 1 : 0);
        int nueva = Math.max(0, Math.min(PAGINAS.length - 1, pagina + cambio));
        if (nueva != pagina) {
            pagina = nueva;
            Sonido.efecto(Efecto.MENU_MOVER);
        }
        if (menu.actualizar(entrada) == 0 || atras()) {
            ir(new PantallaPrincipal(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "CÓMO JUGAR");
        Arte.texto(g, PAGINAS[pagina] + " · página " + (pagina + 1) + " de " + PAGINAS.length, CENTRO_X, 102, 18f, CIAN,
                Arte.CENTRO);
        Arte.panel(g, 60, 114, 840, 372);
        switch (pagina) {
            case 0 -> controles(g);
            case 1 -> esferas(g);
            case 2 -> objetos(g, TipoObjeto.CEREZA, TipoObjeto.MANZANA);
            case 3 -> objetos(g, TipoObjeto.DISPARO_RAPIDO, TipoObjeto.ESTRELLA);
            default -> naves(g);
        }
        menu.dibujar(g, t);
        pie(g, "Izquierda y derecha: cambiar de página · Esc: volver");
    }

    private void controles(Graphics2D g) {
        for (int i = 0; i < CONTROLES.length; i++) {
            fila(g, i, CONTROLES[i][0], CONTROLES[i][1]);
        }
        parrafo(g, "Rompe todas las esferas con el arpón: la cuerda entera las rompe, no solo la punta. Cada esfera se "
                + "parte en dos más pequeñas, y las más pequeñas desaparecen. Si una te toca, pierdes una vida. Solo "
                + "puede haber un arpón en pantalla a la vez.", 100, 372, 760, 16f, BLANCO);
    }

    private void esferas(Graphics2D g) {
        for (TipoEsfera tipo : TipoEsfera.values()) {
            Arte.esfera(g, tipo, 110, yFila(tipo.ordinal()) - 6, 14, t, 0, 1);
            fila(g, tipo.ordinal(), Textos.nombre(tipo), Textos.descripcion(tipo));
        }
    }

    /** Dibuja los objetos que van del primero al último, los dos incluidos. */
    private void objetos(Graphics2D g, TipoObjeto primero, TipoObjeto ultimo) {
        for (int i = primero.ordinal(); i <= ultimo.ordinal(); i++) {
            TipoObjeto tipo = TipoObjeto.values()[i];
            int fila = i - primero.ordinal();
            Arte.objeto(g, tipo, 110, yFila(fila) - 6, 28, t);
            fila(g, fila, Textos.nombre(tipo), Textos.descripcion(tipo));
        }
    }

    private void naves(Graphics2D g) {
        for (TipoNave tipo : TipoNave.values()) {
            Arte.nave(g, tipo, true, 110, yFila(tipo.ordinal() * 2) - 6, t);
            fila(g, tipo.ordinal() * 2, Textos.nombre(tipo), Textos.descripcion(tipo));
        }
        double y = parrafo(g, "Combo: cada esfera que rompes a menos de 2 segundos de la anterior sube el combo, y el "
                + "combo multiplica los puntos hasta por 8. Se pierde si tardas o si te golpean.", 100, 350, 760, 16f,
                BLANCO);
        parrafo(g, "Puntos por esfera: 50 la más grande, 100, 150 y 200 la más pequeña. En la aventura, cada segundo "
                + "que sobra al acabar un nivel da 10 puntos.", 100, y + 8, 760, 16f, BLANCO);
    }

    /** Escribe una fila de la leyenda: el nombre y, a su derecha, la explicación. */
    private void fila(Graphics2D g, int fila, String nombre, String explicacion) {
        Arte.texto(g, nombre, 160, yFila(fila), 17f, AMARILLO, Arte.IZQUIERDA);
        Arte.texto(g, explicacion, 330, yFila(fila), 15f, BLANCO, Arte.IZQUIERDA);
    }

    private double yFila(int fila) {
        return Y_FILAS + fila * ALTO_FILA;
    }
}
