package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.juego.Dificultad;
import gimberpang.juego.Modo;

import java.awt.Graphics2D;

/** Primer paso de «Jugar»: elegir el modo de juego. */
public final class PantallaModo extends PantallaBase {

    private final Menu menu = new Menu(80, 130, 320, 44, Modo.AVENTURA.nombre, Modo.SUPERVIVENCIA.nombre,
            Modo.CONTRARRELOJ.nombre, Modo.RETO_DEL_DIA.nombre, "Volver");

    /**
     * Crea la pantalla.
     *
     * @param sesion motor y datos
     */
    public PantallaModo(Sesion sesion) {
        super(sesion);
    }

    @Override
    void paso(double dt) {
        int aceptado = menu.actualizar(entrada);
        if (atras() || aceptado == Modo.values().length) {
            ir(new PantallaPrincipal(sesion));
        } else if (aceptado == Modo.RETO_DEL_DIA.ordinal()) {
            ir(new PantallaPersonaje(sesion, Modo.RETO_DEL_DIA, Dificultad.NORMAL));
        } else if (aceptado >= 0) {
            ir(new PantallaDificultad(sesion, Modo.values()[aceptado]));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "ELIGE EL MODO");
        menu.dibujar(g, t);
        if (menu.elegido < Modo.values().length) {
            Modo modo = Modo.values()[menu.elegido];
            Arte.panel(g, 440, 130, 440, 252);
            Arte.texto(g, modo.nombre, 470, 178, 30f, AMARILLO, Arte.IZQUIERDA);
            double y = parrafo(g, modo.descripcion, 470, 220, 380, 18f, BLANCO);
            Arte.texto(g, "Tu récord: " + sesion.records.mejor(modo), 470, y + 24, 20f, CIAN, Arte.IZQUIERDA);
        }
        pie(g, "Enter: elegir · Esc: volver");
    }
}
