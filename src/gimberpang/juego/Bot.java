package gimberpang.juego;

import gimberpang.comun.Medidas;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoObjeto;

import java.util.Random;

/**
 * Jugador automático sencillo para las pruebas y las capturas. El hábil mira
 * medio segundo por delante para no ponerse debajo de una esfera y dispara
 * cuando acertaría (con la estrella no esquiva: va a por ellas); el torpe se
 * mueve al azar.
 */
public final class Bot {

    private static final double HUECO_SEGURO = 30;
    private static final double PASO_VISTA = 0.06;
    private static final int PASOS_VISTA = 9;

    private final boolean habil;
    private final Random azar;
    private int pasos;
    private int rumbo;

    /**
     * Crea un jugador automático.
     *
     * @param habil   true para que esquive y apunte; false para que juegue al azar
     * @param semilla semilla de sus decisiones al azar
     */
    public Bot(boolean habil, long semilla) {
        this.habil = habil;
        this.azar = new Random(semilla);
    }

    /**
     * Decide qué hacer en este paso.
     *
     * @param p la partida
     * @param c dónde deja la decisión
     */
    public void decidir(Partida p, Controles c) {
        pasos++;
        c.izquierda = false;
        c.derecha = false;
        c.disparar = false;
        if (habil) {
            jugarBien(p, c);
        } else {
            jugarAlAzar(c);
        }
    }

    private void jugarAlAzar(Controles c) {
        if (pasos % 40 == 1) {
            rumbo = azar.nextInt(3) - 1;
        }
        c.izquierda = rumbo < 0;
        c.derecha = rumbo > 0;
        c.disparar = pasos % 20 == 0;
    }

    /**
     * Va hacia la esfera más cercana si el camino es seguro; si no, toma el
     * rumbo que más lejos le deja de las esferas. Dispara cuando acertaría.
     */
    private void jugarBien(Partida p, Controles c) {
        double x = p.heroe.x;
        Esfera objetivo = null;
        boolean aTiro = false;
        for (Esfera e : p.esferas) {
            if (!e.tangible()) {
                continue;
            }
            if (objetivo == null || Math.abs(e.x - x) < Math.abs(objetivo.x - x)) {
                objetivo = e;
            }
            double xAlLlegarElArpon = e.x + e.vx * (Medidas.SUELO - e.y) / Arpon.VELOCIDAD;
            aTiro |= Math.abs(xAlLlegarElArpon - x) < e.radio;
        }
        c.disparar = aTiro && pasos % 2 == 0;
        boolean lejos = objetivo != null && Math.abs(objetivo.x - x) > objetivo.radio / 2;
        int deseado = lejos ? (int) Math.signum(objetivo.x - x) : 0;
        int elegido = deseado;
        if (!p.poderes.activo(TipoObjeto.ESTRELLA) && hueco(p, deseado) < HUECO_SEGURO) {
            elegido = hueco(p, -1) > hueco(p, 1) ? -1 : 1;
            elegido = hueco(p, 0) >= hueco(p, elegido) ? 0 : elegido;
        }
        c.izquierda = elegido < 0;
        c.derecha = elegido > 0;
    }

    /**
     * Calcula lo cerca que le pasará una esfera al héroe en el próximo medio
     * segundo si toma ese rumbo (-1 izquierda, 0 quieto, 1 derecha). Sigue el
     * vuelo de cada esfera con sus botes en el suelo y en las paredes.
     */
    private double hueco(Partida p, int rumbo) {
        double minimo = Medidas.ANCHO;
        for (Esfera e : p.esferas) {
            if (e.tipo == TipoEsfera.DORADA) {
                continue;
            }
            double x = e.x;
            double y = e.y;
            double vx = e.vx;
            double vy = e.vy;
            double xHeroe = p.heroe.x;
            for (int i = 0; i < PASOS_VISTA; i++) {
                vy += e.tipo == TipoEsfera.COMETA ? 0 : p.gravedad() * PASO_VISTA;
                x += vx * PASO_VISTA;
                y += vy * PASO_VISTA;
                if (x < e.radio || x > Medidas.ANCHO - e.radio) {
                    vx = -vx;
                }
                if (y > Medidas.SUELO - e.radio) {
                    y = Medidas.SUELO - e.radio;
                    vy = -Math.sqrt(2 * p.gravedad() * e.alturaBote());
                }
                xHeroe = Math.max(0, Math.min(Medidas.ANCHO, xHeroe + rumbo * Heroe.VELOCIDAD * PASO_VISTA));
                double dx = Math.max(0, Math.abs(x - xHeroe) - Heroe.MEDIO_ANCHO);
                double dy = Math.max(0, Medidas.SUELO - Heroe.ALTO - y);
                minimo = Math.min(minimo, Math.hypot(dx, dy) - e.radio);
            }
        }
        return minimo;
    }
}
