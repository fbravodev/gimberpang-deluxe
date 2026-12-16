package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.datos.Puntuacion;
import gimberpang.juego.Modo;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

/** Récords: los diez mejores de cada modo, con una pestaña por modo. */
public final class PantallaRecords extends PantallaBase {

    private static final double ANCHO_PESTANA = 196;

    private final Menu menu = new Menu(40, 492, 140, 30, "Volver");
    private int pestana;

    /**
     * Crea la pantalla.
     *
     * @param sesion motor y datos
     */
    public PantallaRecords(Sesion sesion) {
        super(sesion);
    }

    @Override
    void paso(double dt) {
        int cambio = (entrada.recienPulsada(KeyEvent.VK_RIGHT, KeyEvent.VK_D) ? 1 : 0)
                - (entrada.recienPulsada(KeyEvent.VK_LEFT, KeyEvent.VK_A) ? 1 : 0);
        int pulsada = entrada.clic() ? pestanaBajoRaton() : -1;
        int nueva = pulsada >= 0 ? pulsada : (pestana + cambio + Modo.values().length) % Modo.values().length;
        if (nueva != pestana) {
            pestana = nueva;
            Sonido.efecto(Efecto.MENU_MOVER);
        }
        if (menu.actualizar(entrada) == 0 || atras()) {
            ir(new PantallaPrincipal(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "RÉCORDS");
        for (Modo modo : Modo.values()) {
            Arte.boton(g, modo.nombre, xPestana(modo.ordinal()), 94, ANCHO_PESTANA, 34, modo.ordinal() == pestana, t);
        }
        Arte.panel(g, 70, 138, 820, 346);
        Arte.texto(g, "N.º", 110, 164, 13f, GRIS, Arte.DERECHA);
        Arte.texto(g, "NOMBRE", 140, 164, 13f, GRIS, Arte.IZQUIERDA);
        Arte.texto(g, "PUNTOS", 470, 164, 13f, GRIS, Arte.DERECHA);
        Arte.texto(g, "NIVEL", 550, 164, 13f, GRIS, Arte.CENTRO);
        Arte.texto(g, "DIFICULTAD", 670, 164, 13f, GRIS, Arte.CENTRO);
        Arte.texto(g, "FECHA", 860, 164, 13f, GRIS, Arte.DERECHA);
        Modo modo = Modo.values()[pestana];
        List<Puntuacion> lista = sesion.records.lista(modo);
        for (int i = 0; i < lista.size(); i++) {
            Puntuacion p = lista.get(i);
            double y = 194 + i * 30;
            Arte.texto(g, String.valueOf(i + 1), 110, y, 18f, i == 0 ? AMARILLO : CIAN, Arte.DERECHA);
            Arte.texto(g, p.nombre(), 140, y, 18f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, String.valueOf(p.puntos()), 470, y, 18f, AMARILLO, Arte.DERECHA);
            Arte.texto(g, Textos.nivel(modo, p.nivel()), 550, y, 18f, BLANCO, Arte.CENTRO);
            Arte.texto(g, p.dificultad().nombre, 670, y, 18f, BLANCO, Arte.CENTRO);
            Arte.texto(g, p.fecha(), 860, y, 16f, GRIS, Arte.DERECHA);
        }
        if (lista.isEmpty()) {
            String vacio = modo == Modo.RETO_DEL_DIA ? "Hoy todavía no has jugado el reto del día."
                    : "Todavía no hay récords en este modo.";
            Arte.texto(g, vacio, CENTRO_X, 310, 20f, GRIS, Arte.CENTRO);
        }
        menu.dibujar(g, t);
        pie(g, "Izquierda y derecha: cambiar de modo · Esc: volver");
    }

    private double xPestana(int indice) {
        return 70 + indice * (ANCHO_PESTANA + 12);
    }

    /** Índice de la pestaña que hay bajo el ratón, o -1. */
    private int pestanaBajoRaton() {
        for (int i = 0; i < Modo.values().length; i++) {
            boolean dentro = entrada.ratonX() >= xPestana(i) && entrada.ratonX() <= xPestana(i) + ANCHO_PESTANA
                    && entrada.ratonY() >= 94 && entrada.ratonY() <= 128;
            if (dentro) {
                return i;
            }
        }
        return -1;
    }
}
