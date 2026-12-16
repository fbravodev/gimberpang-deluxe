package gimberpang.pantallas;

import gimberpang.audio.Sonido;
import gimberpang.datos.Historial;
import gimberpang.datos.Opciones;
import gimberpang.datos.Progreso;
import gimberpang.datos.Records;
import gimberpang.motor.Entrada;
import gimberpang.motor.Motor;

import java.awt.event.KeyEvent;

/** Lo que comparten todas las pantallas: el motor y los datos guardados. */
public final class Sesion {

    /** Gestor de pantallas. */
    public final Motor motor;
    /** Opciones del jugador. */
    public final Opciones opciones = new Opciones();
    /** Tablas de récords. */
    public final Records records = new Records();
    /** Historial de partidas. */
    public final Historial historial = new Historial();
    /** Progreso de la aventura. */
    public final Progreso progreso = new Progreso();

    private boolean silenciado;

    /**
     * Carga los datos guardados y aplica las opciones.
     *
     * @param motor el gestor de pantallas
     */
    public Sesion(Motor motor) {
        this.motor = motor;
        opciones.cargar();
        records.cargar();
        historial.cargar();
        progreso.cargar();
        motor.pantallaCompleta(opciones.pantallaCompleta);
        aplicarVolumen();
    }

    /** Pasa al sonido los volúmenes de las opciones (o cero si está silenciado). */
    public void aplicarVolumen() {
        Sonido.volumenMusica(silenciado ? 0 : opciones.volumenMusica);
        Sonido.volumenEfectos(silenciado ? 0 : opciones.volumenEfectos);
    }

    /**
     * Atiende las teclas que valen en cualquier pantalla: F11 (pantalla
     * completa) y M (silenciar).
     *
     * @param escribiendo true si se está escribiendo un nombre; entonces la M es una letra
     */
    public void teclasGlobales(boolean escribiendo) {
        Entrada entrada = motor.entrada();
        if (entrada.recienPulsada(KeyEvent.VK_F11)) {
            opciones.pantallaCompleta = !opciones.pantallaCompleta;
            opciones.guardar();
            motor.pantallaCompleta(opciones.pantallaCompleta);
        }
        if (!escribiendo && entrada.recienPulsada(KeyEvent.VK_M)) {
            silenciado = !silenciado;
            aplicarVolumen();
        }
    }

    /** Borra todo lo guardado y vuelve a los valores por defecto. */
    public void borrarDatos() {
        opciones.borrar();
        records.borrar();
        historial.borrar();
        progreso.borrar();
        motor.pantallaCompleta(opciones.pantallaCompleta);
        aplicarVolumen();
    }
}
