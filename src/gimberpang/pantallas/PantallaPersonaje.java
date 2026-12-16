package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.comun.Aspecto;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Mundo;
import gimberpang.juego.Dificultad;
import gimberpang.juego.Eleccion;
import gimberpang.juego.Modo;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

/** Tercer paso de «Jugar»: elegir el personaje. */
public final class PantallaPersonaje extends PantallaBase {

    private final Modo modo;
    private final Dificultad dificultad;
    private final Menu menu = new Menu(80, 130, 320, 44, Textos.nombre(Aspecto.GIMBER), Textos.nombre(Aspecto.NOVA),
            Textos.nombre(Aspecto.BOLT), "Volver");

    /**
     * Crea la pantalla.
     *
     * @param sesion     motor y datos
     * @param modo       el modo ya elegido
     * @param dificultad la dificultad ya elegida
     */
    public PantallaPersonaje(Sesion sesion, Modo modo, Dificultad dificultad) {
        super(sesion);
        this.modo = modo;
        this.dificultad = dificultad;
    }

    @Override
    void paso(double dt) {
        int aceptado = menu.actualizar(entrada);
        if (atras() || aceptado == Aspecto.values().length) {
            ir(modo == Modo.RETO_DEL_DIA ? new PantallaModo(sesion) : new PantallaDificultad(sesion, modo));
        } else if (aceptado >= 0 && modo == Modo.AVENTURA) {
            ir(new PantallaMundo(sesion, dificultad, Aspecto.values()[aceptado]));
        } else if (aceptado >= 0) {
            ir(new PantallaPartida(sesion, new Eleccion(modo, dificultad, Aspecto.values()[aceptado], Mundo.PLAYA, 1)));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "ELIGE EL PERSONAJE");
        menu.dibujar(g, t);
        if (menu.elegido < Aspecto.values().length) {
            Aspecto aspecto = Aspecto.values()[menu.elegido];
            Arte.panel(g, 440, 130, 440, 330);
            AffineTransform vieja = g.getTransform();
            g.translate(660, 340);
            g.scale(3, 3);
            Arte.heroe(g, aspecto, EstadoHeroe.CORRIENDO, true, 0, 0, t);
            g.setTransform(vieja);
            Arte.texto(g, Textos.nombre(aspecto), 660, 385, 28f, AMARILLO, Arte.CENTRO);
            parrafo(g, Textos.descripcion(aspecto), 470, 418, 380, 16f, BLANCO);
        }
        pie(g, "Enter: elegir · Esc: volver");
    }
}
