package gimberpang.pantallas;

import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.Musica;
import gimberpang.juego.Controles;
import gimberpang.juego.Eleccion;
import gimberpang.juego.Modo;
import gimberpang.juego.Partida;
import gimberpang.juego.PintorPartida;
import gimberpang.juego.Resumen;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** La partida: pasa las teclas al juego, pone la música del mundo y, al acabar, guarda y va al fin. */
public final class PantallaPartida extends PantallaBase {

    private final Eleccion eleccion;
    private final Partida partida;
    private final Controles controles = new Controles();
    private Musica musica = Musica.NINGUNA;

    /**
     * Empieza una partida nueva.
     *
     * @param sesion   motor y datos
     * @param eleccion lo que ha elegido el jugador
     */
    public PantallaPartida(Sesion sesion, Eleccion eleccion) {
        super(sesion);
        this.eleccion = eleccion;
        long semilla = eleccion.modo() == Modo.RETO_DEL_DIA ? Partida.semillaDelDia() : System.nanoTime();
        this.partida = new Partida(eleccion, semilla, sesion.records.mejor(eleccion.modo()));
    }

    /**
     * Devuelve lo que eligió el jugador (para reiniciar desde la pausa).
     *
     * @return la elección
     */
    public Eleccion eleccion() {
        return eleccion;
    }

    @Override
    void paso(double dt) {
        if (entrada.recienPulsada(KeyEvent.VK_ESCAPE, KeyEvent.VK_P)) {
            pausar();
            return;
        }
        controles.izquierda = entrada.pulsada(KeyEvent.VK_LEFT, KeyEvent.VK_A);
        controles.derecha = entrada.pulsada(KeyEvent.VK_RIGHT, KeyEvent.VK_D);
        controles.disparar = entrada.recienPulsada(KeyEvent.VK_SPACE, KeyEvent.VK_UP, KeyEvent.VK_W);
        partida.actualizar(dt, controles);
        ponerMusica();
        if (eleccion.modo() == Modo.AVENTURA) {
            sesion.progreso.alcanzar(partida.mundo());
        }
        if (partida.terminada()) {
            Resumen resumen = partida.resumen();
            sesion.historial.agregar(resumen);
            sesion.historial.guardar();
            ir(new PantallaFin(sesion, resumen, eleccion));
        }
    }

    @Override
    public void alPerderFoco() {
        if (!partida.terminada()) {
            pausar();
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        PintorPartida.dibujar(g, partida);
    }

    private void pausar() {
        Sonido.efecto(Efecto.PAUSA);
        sesion.motor.cambiarYa(new PantallaPausa(sesion, this));
    }

    /** Cada pareja de mundos tiene su música; los jefes, la suya. */
    private void ponerMusica() {
        Musica toca = partida.jefe() ? Musica.JEFE : switch (partida.mundo()) {
            case PLAYA, BOSQUE -> Musica.JUEGO_ALEGRE;
            case CIUDAD, VOLCAN -> Musica.JUEGO_INTENSO;
            case GLACIAR, ESPACIO -> Musica.JUEGO_MISTERIO;
        };
        if (toca != musica) {
            musica = toca;
            Sonido.musica(toca);
        }
    }
}
