package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Aspecto;
import gimberpang.comun.Efecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.juego.Dificultad;
import gimberpang.juego.Eleccion;
import gimberpang.juego.Modo;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;

/** Último paso de la aventura: elegir en qué mundo se empieza, entre los ya alcanzados. */
public final class PantallaMundo extends PantallaBase {

    private static final double ESCALA_VISTA = 0.42;

    private final Dificultad dificultad;
    private final Aspecto aspecto;
    private final Menu menu;

    /**
     * Crea la pantalla.
     *
     * @param sesion     motor y datos
     * @param dificultad la dificultad ya elegida
     * @param aspecto    el personaje ya elegido
     */
    public PantallaMundo(Sesion sesion, Dificultad dificultad, Aspecto aspecto) {
        super(sesion);
        this.dificultad = dificultad;
        this.aspecto = aspecto;
        String[] textos = new String[Mundo.values().length + 1];
        for (Mundo mundo : Mundo.values()) {
            textos[mundo.ordinal()] = (mundo.ordinal() + 1) + ". "
                    + (abierto(mundo) ? Textos.nombre(mundo) : "Bloqueado");
        }
        textos[Mundo.values().length] = "Volver";
        menu = new Menu(80, 120, 320, 40, textos);
    }

    @Override
    void paso(double dt) {
        int aceptado = menu.actualizar(entrada);
        if (atras() || aceptado == Mundo.values().length) {
            ir(new PantallaPersonaje(sesion, Modo.AVENTURA, dificultad));
        } else if (aceptado >= 0 && abierto(Mundo.values()[aceptado])) {
            ir(new PantallaPartida(sesion, new Eleccion(Modo.AVENTURA, dificultad, aspecto, Mundo.values()[aceptado], 1)));
        } else if (aceptado >= 0) {
            Sonido.efecto(Efecto.MENU_ATRAS);
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "ELIGE EL MUNDO");
        menu.dibujar(g, t);
        if (menu.elegido < Mundo.values().length) {
            Mundo mundo = Mundo.values()[menu.elegido];
            Arte.panel(g, 440, 120, 440, 330);
            if (abierto(mundo)) {
                vista(g, mundo);
                Arte.texto(g, Textos.nombre(mundo), 460, 398, 26f, AMARILLO, Arte.IZQUIERDA);
                parrafo(g, Textos.descripcion(mundo), 460, 426, 400, 16f, BLANCO);
            } else {
                Arte.texto(g, "Bloqueado", 660, 270, 30f, GRIS, Arte.CENTRO);
                Arte.texto(g, "Llega a este mundo jugando la aventura.", 660, 305, 16f, BLANCO, Arte.CENTRO);
            }
        }
        pie(g, "Enter: elegir · Esc: volver");
    }

    private boolean abierto(Mundo mundo) {
        return mundo.ordinal() <= sesion.progreso.mundo;
    }

    /** Dibuja el fondo del mundo en pequeño dentro del panel. */
    private void vista(Graphics2D g, Mundo mundo) {
        AffineTransform vieja = g.getTransform();
        Shape recorte = g.getClip();
        g.translate(458, 136);
        g.scale(ESCALA_VISTA, ESCALA_VISTA);
        g.clipRect(0, 0, Medidas.ANCHO, Medidas.ALTO);
        Arte.fondo(g, mundo, t);
        g.setTransform(vieja);
        g.setClip(recorte);
    }
}
