package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.juego.Dificultad;
import gimberpang.juego.Modo;

import java.awt.Graphics2D;

/** Segundo paso de «Jugar»: elegir la dificultad. */
public final class PantallaDificultad extends PantallaBase {

    private final Modo modo;
    private final Menu menu = new Menu(80, 130, 320, 44, Dificultad.FACIL.nombre, Dificultad.NORMAL.nombre,
            Dificultad.DIFICIL.nombre, Dificultad.EXTREMO.nombre, "Volver");

    /**
     * Crea la pantalla.
     *
     * @param sesion motor y datos
     * @param modo   el modo ya elegido
     */
    public PantallaDificultad(Sesion sesion, Modo modo) {
        super(sesion);
        this.modo = modo;
        menu.elegido = Dificultad.NORMAL.ordinal();
    }

    @Override
    void paso(double dt) {
        int aceptado = menu.actualizar(entrada);
        if (atras() || aceptado == Dificultad.values().length) {
            ir(new PantallaModo(sesion));
        } else if (aceptado >= 0) {
            ir(new PantallaPersonaje(sesion, modo, Dificultad.values()[aceptado]));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "ELIGE LA DIFICULTAD");
        menu.dibujar(g, t);
        if (menu.elegido < Dificultad.values().length) {
            Dificultad d = Dificultad.values()[menu.elegido];
            Arte.panel(g, 440, 130, 440, 252);
            Arte.texto(g, d.nombre, 470, 178, 30f, AMARILLO, Arte.IZQUIERDA);
            String vidas = modo == Modo.CONTRARRELOJ ? "Sin vidas: cada golpe quita 5 s" : "Vidas: " + d.vidas;
            Arte.texto(g, vidas, 470, 220, 18f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, "Velocidad de las esferas: " + porcentaje(d.velocidad), 470, 250, 18f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, "Una manzana cada " + (int) d.manzana + " s", 470, 280, 18f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, "Poder al romper una esfera: " + porcentaje(d.poder), 470, 310, 18f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, "Puntos: " + porcentaje(d.puntos), 470, 350, 20f, CIAN, Arte.IZQUIERDA);
        }
        pie(g, "Enter: elegir · Esc: volver");
    }

    private String porcentaje(double factor) {
        return Math.round(factor * 100) + " %";
    }
}
