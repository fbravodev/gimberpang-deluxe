package gimberpang;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.motor.Motor;
import gimberpang.motor.Ventana;
import gimberpang.pantallas.PantallaPrincipal;
import gimberpang.pantallas.Sesion;

import javax.swing.SwingUtilities;

/** Punto de entrada de GimberPang Deluxe. */
public final class Main {

    private Main() {
    }

    /**
     * Prepara el arte y el sonido, abre la ventana y enseña el menú principal.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Arte.preparar();
            Sonido.iniciar();
            Motor motor = new Motor();
            motor.cambiar(new PantallaPrincipal(new Sesion(motor)));
            new Ventana(motor, Sonido::cerrar).abrir();
        });
    }
}
