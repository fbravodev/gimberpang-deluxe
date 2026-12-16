package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.Musica;
import gimberpang.datos.Opciones;
import gimberpang.datos.Puntuacion;
import gimberpang.datos.Records;
import gimberpang.juego.Efectos;
import gimberpang.juego.Eleccion;
import gimberpang.juego.Modo;
import gimberpang.juego.Resumen;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.time.LocalDate;

/**
 * Fin de partida: puntos, estadísticas y puesto en los récords. Si la
 * puntuación entra entre las diez mejores, primero pide el nombre.
 */
public final class PantallaFin extends PantallaBase {

    private final Resumen resumen;
    private final Eleccion eleccion;
    private final int puesto;
    private final Efectos confeti = new Efectos();
    private final Menu menu = new Menu(330, 362, 300, 40, "Reintentar", "Menú");
    private boolean pidiendoNombre;
    private String nombre;

    /**
     * Crea la pantalla y mira en qué puesto queda la puntuación.
     *
     * @param sesion   motor y datos
     * @param resumen  resultado de la partida
     * @param eleccion lo que se había elegido (para reintentar)
     */
    public PantallaFin(Sesion sesion, Resumen resumen, Eleccion eleccion) {
        super(sesion);
        this.resumen = resumen;
        this.eleccion = eleccion;
        this.puesto = sesion.records.puesto(resumen.modo(), resumen.puntos());
        this.pidiendoNombre = resumen.puntos() > 0 && puesto <= Records.MAXIMO;
        this.nombre = sesion.opciones.nombre;
        Sonido.musica(Musica.FIN);
        Sonido.efecto(pidiendoNombre ? Efecto.RECORD : Efecto.FIN_PARTIDA);
        if (pidiendoNombre && puesto == 1) {
            confeti.confeti();
        }
    }

    @Override
    boolean escribiendo() {
        return pidiendoNombre;
    }

    @Override
    void paso(double dt) {
        confeti.actualizar(dt);
        if (pidiendoNombre) {
            nombre = editarNombre(nombre);
            if (entrada.recienPulsada(KeyEvent.VK_ENTER) || entrada.clic()) {
                guardarRecord();
            }
            return;
        }
        int aceptado = menu.actualizar(entrada);
        if (aceptado == 0) {
            ir(new PantallaPartida(sesion, eleccion));
        } else if (aceptado == 1 || atras()) {
            ir(new PantallaPrincipal(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        Arte.fondoMenu(g, t);
        boolean derrota = !resumen.victoria() && resumen.modo() != Modo.CONTRARRELOJ;
        Arte.titulo(g, titulo(), CENTRO_X, 80, 54f, derrota ? ROJO : AMARILLO);
        Arte.texto(g, "Has conseguido " + resumen.puntos() + " puntos", CENTRO_X, 124, 26f, BLANCO, Arte.CENTRO);
        Arte.panel(g, 180, 144, 600, 142);
        dato(g, 210, 180, "Nivel", Textos.nivel(resumen.modo(), resumen.nivel()));
        dato(g, 210, 220, "Esferas rotas", String.valueOf(resumen.esferas()));
        dato(g, 210, 260, "Mejor combo", String.valueOf(resumen.mejorCombo()));
        dato(g, 500, 180, "Puntería", resumen.punteria() + " %");
        dato(g, 500, 220, "Naves derribadas", String.valueOf(resumen.naves()));
        dato(g, 500, 260, "Tiempo", Textos.tiempo(resumen.segundos()));
        Arte.texto(g, textoPuesto(), CENTRO_X, 322, 20f, CIAN, Arte.CENTRO);
        if (pidiendoNombre) {
            Arte.panel(g, 280, 344, 400, 96);
            Arte.texto(g, "Escribe tu nombre y pulsa Enter", CENTRO_X, 372, 15f, GRIS, Arte.CENTRO);
            Arte.texto(g, nombre + ((int) (t * 2) % 2 == 0 ? "_" : " "), CENTRO_X, 418, 30f, AMARILLO, Arte.CENTRO);
        } else {
            menu.dibujar(g, t);
        }
        confeti.dibujar(g);
    }

    private String titulo() {
        if (resumen.victoria()) {
            return "¡VICTORIA!";
        }
        return resumen.modo() == Modo.CONTRARRELOJ ? "¡TIEMPO!" : "GAME OVER";
    }

    private String textoPuesto() {
        if (resumen.puntos() > 0 && puesto <= Records.MAXIMO) {
            return "¡Puesto " + puesto + " en los récords de " + resumen.modo().nombre + "!";
        }
        return "No entra entre los " + Records.MAXIMO + " mejores de " + resumen.modo().nombre + ".";
    }

    /** Escribe una estadística: el nombre a la izquierda y el valor a la derecha. */
    private void dato(Graphics2D g, double x, double y, String nombreDato, String valor) {
        Arte.texto(g, nombreDato, x, y, 18f, GRIS, Arte.IZQUIERDA);
        Arte.texto(g, valor, x + 250, y, 20f, BLANCO, Arte.DERECHA);
    }

    private void guardarRecord() {
        nombre = Opciones.limpiarNombre(nombre);
        sesion.records.agregar(resumen.modo(), new Puntuacion(nombre, resumen.puntos(), resumen.nivel(),
                resumen.dificultad(), LocalDate.now().toString()));
        sesion.records.guardar();
        sesion.opciones.nombre = nombre;
        sesion.opciones.guardar();
        pidiendoNombre = false;
        Sonido.efecto(Efecto.MENU_ELEGIR);
    }
}
