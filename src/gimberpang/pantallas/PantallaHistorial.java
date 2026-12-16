package gimberpang.pantallas;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.datos.Historial;
import gimberpang.datos.PartidaJugada;
import gimberpang.juego.Textos;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

/** Historial: los totales de todas las partidas y las últimas 50, de diez en diez. */
public final class PantallaHistorial extends PantallaBase {

    private static final int POR_PAGINA = 10;

    private final Menu menu = new Menu(40, 492, 140, 30, "Volver");
    private int pagina;

    /**
     * Crea la pantalla.
     *
     * @param sesion motor y datos
     */
    public PantallaHistorial(Sesion sesion) {
        super(sesion);
    }

    @Override
    void paso(double dt) {
        int cambio = (entrada.recienPulsada(KeyEvent.VK_RIGHT, KeyEvent.VK_D) ? 1 : 0)
                - (entrada.recienPulsada(KeyEvent.VK_LEFT, KeyEvent.VK_A) ? 1 : 0);
        int nueva = Math.max(0, Math.min(paginas() - 1, pagina + cambio));
        if (nueva != pagina) {
            pagina = nueva;
            Sonido.efecto(Efecto.MENU_MOVER);
        }
        if (menu.actualizar(entrada) == 0 || atras()) {
            ir(new PantallaPrincipal(sesion));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        cabecera(g, "HISTORIAL");
        Historial h = sesion.historial;
        Arte.panel(g, 70, 92, 820, 60);
        total(g, 0, "PARTIDAS", String.valueOf(h.totalPartidas));
        total(g, 1, "TIEMPO JUGADO", Textos.tiempo(h.totalSegundos));
        total(g, 2, "ESFERAS ROTAS", String.valueOf(h.totalEsferas));
        total(g, 3, "MEJOR COMBO", String.valueOf(h.mejorCombo));
        total(g, 4, "NAVES DERRIBADAS", String.valueOf(h.totalNaves));
        Arte.panel(g, 70, 160, 820, 324);
        Arte.texto(g, "FECHA", 100, 184, 13f, GRIS, Arte.IZQUIERDA);
        Arte.texto(g, "MODO", 250, 184, 13f, GRIS, Arte.IZQUIERDA);
        Arte.texto(g, "DIFICULTAD", 440, 184, 13f, GRIS, Arte.IZQUIERDA);
        Arte.texto(g, "PUNTOS", 660, 184, 13f, GRIS, Arte.DERECHA);
        Arte.texto(g, "NIVEL", 730, 184, 13f, GRIS, Arte.CENTRO);
        Arte.texto(g, "DURACIÓN", 860, 184, 13f, GRIS, Arte.DERECHA);
        List<PartidaJugada> lista = h.lista();
        for (int i = pagina * POR_PAGINA; i < Math.min(lista.size(), (pagina + 1) * POR_PAGINA); i++) {
            PartidaJugada p = lista.get(i);
            double y = 210 + (i - pagina * POR_PAGINA) * 27;
            Arte.texto(g, p.fecha(), 100, y, 16f, GRIS, Arte.IZQUIERDA);
            Arte.texto(g, p.modo().nombre, 250, y, 17f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, p.dificultad().nombre, 440, y, 17f, BLANCO, Arte.IZQUIERDA);
            Arte.texto(g, String.valueOf(p.puntos()), 660, y, 17f, AMARILLO, Arte.DERECHA);
            Arte.texto(g, Textos.nivel(p.modo(), p.nivel()), 730, y, 17f, BLANCO, Arte.CENTRO);
            Arte.texto(g, Textos.tiempo(p.segundos()), 860, y, 17f, BLANCO, Arte.DERECHA);
        }
        if (lista.isEmpty()) {
            Arte.texto(g, "Todavía no has jugado ninguna partida.", CENTRO_X, 320, 20f, GRIS, Arte.CENTRO);
        }
        Arte.texto(g, "Página " + (pagina + 1) + " de " + paginas(), 860, 512, 14f, CIAN, Arte.DERECHA);
        menu.dibujar(g, t);
        pie(g, "Izquierda y derecha: cambiar de página · Esc: volver");
    }

    private int paginas() {
        return Math.max(1, (sesion.historial.lista().size() + POR_PAGINA - 1) / POR_PAGINA);
    }

    /** Escribe uno de los cinco totales de arriba. */
    private void total(Graphics2D g, int columna, String nombre, String valor) {
        double x = 152 + columna * 164;
        Arte.texto(g, nombre, x, 112, 11f, GRIS, Arte.CENTRO);
        Arte.texto(g, valor, x, 140, 22f, BLANCO, Arte.CENTRO);
    }
}
