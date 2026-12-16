package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.datos.Opciones;
import gimberpang.motor.Pantalla;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Opciones: volúmenes, pantalla completa, nombre del jugador y borrar los datos. */
public final class PantallaOpciones extends PantallaBase {

    private static final int MUSICA = 0;
    private static final int EFECTOS = 1;
    private static final int PANTALLA_COMPLETA = 2;
    private static final int NOMBRE = 3;
    private static final int BORRAR = 4;
    private static final int VOLVER = 5;

    private final Pantalla anterior;
    private final Menu menu = new Menu(260, 120, 440, 42, "", "", "", "", "Borrar todos los datos", "Volver");
    private final Menu confirmacion = new Menu(330, 290, 300, 42, "No, volver", "Sí, borrar todo");
    private boolean escribiendoNombre;
    private boolean confirmando;

    /**
     * Crea la pantalla.
     *
     * @param sesion   motor y datos
     * @param anterior pantalla a la que se vuelve al salir (el menú o la pausa)
     */
    public PantallaOpciones(Sesion sesion, Pantalla anterior) {
        super(sesion);
        this.anterior = anterior;
        escribirTextos();
    }

    @Override
    boolean escribiendo() {
        return escribiendoNombre;
    }

    @Override
    void paso(double dt) {
        if (escribiendoNombre) {
            escribirNombre();
        } else if (confirmando) {
            confirmar();
        } else {
            elegir();
        }
        escribirTextos();
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "OPCIONES");
        if (confirmando) {
            Arte.panel(g, 250, 180, 460, 230);
            Arte.texto(g, "¿Borrar récords, historial,", CENTRO_X, 226, 20f, BLANCO, Arte.CENTRO);
            Arte.texto(g, "progreso y opciones?", CENTRO_X, 254, 20f, BLANCO, Arte.CENTRO);
            confirmacion.dibujar(g, t);
            pie(g, "Esc: volver sin borrar");
            return;
        }
        menu.dibujar(g, t);
        pie(g, escribiendoNombre ? "Escribe el nombre y pulsa Enter"
                : "Izquierda y derecha: cambiar el valor · Enter: elegir · Esc: volver");
    }

    /** Menú normal: las flechas cambian los volúmenes y Enter actúa sobre la opción elegida. */
    private void elegir() {
        if (atras()) {
            salir();
            return;
        }
        int cambio = (entrada.recienPulsada(KeyEvent.VK_RIGHT, KeyEvent.VK_D) ? 1 : 0)
                - (entrada.recienPulsada(KeyEvent.VK_LEFT, KeyEvent.VK_A) ? 1 : 0);
        if (cambio != 0 && menu.elegido <= EFECTOS) {
            cambiarVolumen(menu.elegido, cambio);
        }
        switch (menu.actualizar(entrada)) {
            case MUSICA -> cambiarVolumen(MUSICA, 1);
            case EFECTOS -> cambiarVolumen(EFECTOS, 1);
            case PANTALLA_COMPLETA -> {
                sesion.opciones.pantallaCompleta = !sesion.opciones.pantallaCompleta;
                sesion.motor.pantallaCompleta(sesion.opciones.pantallaCompleta);
            }
            case NOMBRE -> escribiendoNombre = true;
            case BORRAR -> {
                confirmando = true;
                confirmacion.elegido = 0;
            }
            case VOLVER -> salir();
            default -> {
            }
        }
    }

    /** Sube o baja un volumen de diez en diez; al pasarse da la vuelta. */
    private void cambiarVolumen(int cual, int cambio) {
        Opciones o = sesion.opciones;
        int decimas = (int) Math.round((cual == MUSICA ? o.volumenMusica : o.volumenEfectos) * 10) + cambio;
        double nuevo = (decimas > 10 ? 0 : decimas < 0 ? 10 : decimas) / 10.0;
        if (cual == MUSICA) {
            o.volumenMusica = nuevo;
        } else {
            o.volumenEfectos = nuevo;
        }
        sesion.aplicarVolumen();
        Sonido.efecto(Efecto.MENU_MOVER);
    }

    private void escribirNombre() {
        sesion.opciones.nombre = editarNombre(sesion.opciones.nombre);
        if (entrada.recienPulsada(KeyEvent.VK_ENTER, KeyEvent.VK_ESCAPE) || entrada.clic()) {
            sesion.opciones.nombre = Opciones.limpiarNombre(sesion.opciones.nombre);
            escribiendoNombre = false;
            Sonido.efecto(Efecto.MENU_ELEGIR);
        }
    }

    private void confirmar() {
        int aceptado = confirmacion.actualizar(entrada);
        if (aceptado == 1) {
            sesion.borrarDatos();
        }
        if (aceptado >= 0 || atras()) {
            confirmando = false;
        }
    }

    private void salir() {
        sesion.opciones.guardar();
        ir(anterior);
    }

    /** Pone en los botones los valores actuales. */
    private void escribirTextos() {
        Opciones o = sesion.opciones;
        menu.textos[MUSICA] = "Música: " + Math.round(o.volumenMusica * 100) + " %";
        menu.textos[EFECTOS] = "Efectos: " + Math.round(o.volumenEfectos * 100) + " %";
        menu.textos[PANTALLA_COMPLETA] = "Pantalla completa: " + (o.pantallaCompleta ? "sí" : "no");
        menu.textos[NOMBRE] = "Nombre: " + o.nombre + (escribiendoNombre && (int) (t * 2) % 2 == 0 ? "_" : "");
    }
}
