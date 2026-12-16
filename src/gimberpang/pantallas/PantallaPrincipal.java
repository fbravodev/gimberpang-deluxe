package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Musica;

import java.awt.Graphics2D;

/** Menú principal: logotipo y las seis opciones. */
public final class PantallaPrincipal extends PantallaBase {

    private final Menu menu = new Menu(330, 214, 300, 40, "Jugar", "Récords", "Historial", "Cómo jugar", "Opciones",
            "Salir");

    /**
     * Crea el menú principal y pone su música.
     *
     * @param sesion motor y datos
     */
    public PantallaPrincipal(Sesion sesion) {
        super(sesion);
        Sonido.musica(Musica.MENU);
    }

    @Override
    void paso(double dt) {
        switch (menu.actualizar(entrada)) {
            case 0 -> ir(new PantallaModo(sesion));
            case 1 -> ir(new PantallaRecords(sesion));
            case 2 -> ir(new PantallaHistorial(sesion));
            case 3 -> ir(new PantallaAyuda(sesion));
            case 4 -> ir(new PantallaOpciones(sesion, this));
            case 5 -> sesion.motor.cerrar();
            default -> {
            }
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        Arte.fondoMenu(g, t);
        Arte.logo(g, CENTRO_X, 120, 1.0, t);
        menu.dibujar(g, t);
        pie(g, "Flechas y Enter, o el ratón · F11: pantalla completa · M: silenciar");
    }
}
