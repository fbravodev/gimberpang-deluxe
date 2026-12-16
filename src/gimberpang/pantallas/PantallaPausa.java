package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Medidas;

import java.awt.Graphics2D;

/** Pausa: la partida se ve detrás, parada, con el menú encima. */
public final class PantallaPausa extends PantallaBase {

    private final PantallaPartida partida;
    private final Menu menu = new Menu(330, 222, 300, 40, "Continuar", "Reiniciar", "Opciones", "Salir al menú");

    /**
     * Pone la partida en pausa.
     *
     * @param sesion  motor y datos
     * @param partida la partida que queda detrás
     */
    public PantallaPausa(Sesion sesion, PantallaPartida partida) {
        super(sesion);
        this.partida = partida;
        Sonido.pausarMusica(true);
    }

    @Override
    void paso(double dt) {
        int aceptado = menu.actualizar(entrada);
        if (atras() || aceptado == 0) {
            Sonido.pausarMusica(false);
            sesion.motor.cambiarYa(partida);
        } else if (aceptado == 1) {
            Sonido.pausarMusica(false);
            ir(new PantallaPartida(sesion, partida.eleccion()));
        } else if (aceptado == 2) {
            ir(new PantallaOpciones(sesion, this));
        } else if (aceptado == 3) {
            Sonido.pausarMusica(false);
            ir(new PantallaPrincipal(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        partida.dibujar(g);
        Arte.panel(g, -20, -20, Medidas.ANCHO + 40, Medidas.ALTO + 40);
        Arte.panel(g, 290, 130, 380, 300);
        Arte.titulo(g, "PAUSA", CENTRO_X, 192, 44f, AMARILLO);
        menu.dibujar(g, t);
        pie(g, "Esc o P: continuar");
    }
}
