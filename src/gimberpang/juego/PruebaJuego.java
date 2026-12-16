package gimberpang.juego;

import gimberpang.comun.Aspecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoObjeto;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Prueba sin ventana: el jugador automático juega solo miles de pasos en cada
 * modo y dificultad, y en cada paso se comprueba que el estado es posible.
 * Falla (código de salida 1) si salta una excepción, si algo queda imposible
 * o si no se ha pasado por lo que hay que ver: perder vidas, subir de nivel,
 * derrotar a un jefe y terminar la partida.
 *
 * <p>Se ejecuta con
 * {@code java -Djava.awt.headless=true -cp out gimberpang.juego.PruebaJuego}.</p>
 */
public final class PruebaJuego {

    private static final double PASO = 1.0 / 60;
    private static final int PASOS_MAXIMOS = 60 * 60 * 30;
    private static final int PASOS_POR_NIVEL = 60 * 45;
    private static final double MARGEN = 0.001;

    private static final BufferedImage IMAGEN = new BufferedImage(Medidas.ANCHO, Medidas.ALTO,
            BufferedImage.TYPE_INT_RGB);
    private static boolean vidaPerdida;
    private static boolean nivelSubido;
    private static boolean jefeDerrotado;
    private static boolean aventuraCompletada;
    private static int terminadas;
    private static int pasosTotales;

    private PruebaJuego() {
    }

    /**
     * Lanza la prueba.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        for (Modo modo : Modo.values()) {
            for (Dificultad dificultad : Dificultad.values()) {
                jugarEntera(new Eleccion(modo, dificultad, Aspecto.GIMBER, Mundo.PLAYA, 1), true);
                jugarEntera(new Eleccion(modo, dificultad, Aspecto.NOVA, Mundo.PLAYA, 1), false);
            }
        }
        for (Mundo mundo : Mundo.values()) {
            for (int nivel = 1; nivel <= Niveles.POR_MUNDO; nivel++) {
                jugarNivel(new Eleccion(Modo.AVENTURA, Dificultad.FACIL, Aspecto.BOLT, mundo, nivel));
            }
        }
        jugarConEstrella(new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.GIMBER, Mundo.PLAYA, 1));
        jugarConEstrella(new Eleccion(Modo.SUPERVIVENCIA, Dificultad.DIFICIL, Aspecto.NOVA, Mundo.PLAYA, 1));
        comprobarMismaSemilla();
        exigir(vidaPerdida, "ninguna partida ha perdido una vida");
        exigir(nivelSubido, "ninguna partida ha subido de nivel");
        exigir(jefeDerrotado, "ningún jefe ha sido derrotado");
        exigir(aventuraCompletada, "la aventura no se ha completado ni con la estrella siempre puesta");
        exigir(terminadas >= 2 * Modo.values().length * Dificultad.values().length,
                "no todas las partidas enteras han terminado");
        System.out.println("PRUEBA SUPERADA: " + pasosTotales + " pasos, " + terminadas + " partidas terminadas");
    }

    /** Juega una partida hasta que termina y comprueba que termina. */
    private static void jugarEntera(Eleccion eleccion, boolean habil) {
        Partida p = new Partida(eleccion, 7, 1000);
        int pasos = jugar(p, new Bot(habil, 11), PASOS_MAXIMOS, false);
        Resumen r = p.resumen();
        exigir(p.terminada(), "la partida no termina: " + eleccion);
        exigir(r.punteria() >= 0 && r.punteria() <= 100, "puntería imposible");
        terminadas++;
        System.out.println(eleccion.modo() + " " + eleccion.dificultad() + (habil ? " hábil" : " torpe") + ": "
                + r.puntos() + " puntos, nivel " + Textos.nivel(r.modo(), r.nivel()) + ", " + pasos / 60 + " s");
    }

    /** Juega un rato uno de los niveles de la aventura, para pasar por los 30. */
    private static void jugarNivel(Eleccion eleccion) {
        Partida p = new Partida(eleccion, 3, 0);
        for (Esfera e : p.esferas) {
            for (Bloque b : p.bloques) {
                boolean fuera = e.x + e.radio < b.x || e.x - e.radio > b.x + b.ancho || e.y + e.radio < b.y
                        || e.y - e.radio > b.y + b.alto;
                exigir(fuera, "una esfera nace dentro de un bloque: " + eleccion);
            }
        }
        exigir(p.hostiles() > 0, "nivel sin esferas: " + eleccion);
        jugar(p, new Bot(true, 5), PASOS_POR_NIVEL, false);
    }

    /**
     * Juega con la estrella siempre puesta (invencible y rompe al tocar), para
     * llegar lejos: todos los niveles y jefes de la aventura, o muchas oleadas.
     */
    private static void jugarConEstrella(Eleccion eleccion) {
        Partida p = new Partida(eleccion, 9, 0);
        int pasos = jugar(p, new Bot(true, 13), PASOS_MAXIMOS, true);
        Resumen r = p.resumen();
        aventuraCompletada |= r.victoria();
        System.out.println(eleccion.modo() + " con estrella: " + r.puntos() + " puntos, nivel "
                + Textos.nivel(r.modo(), r.nivel()) + ", " + pasos / 60 + " s" + (r.victoria() ? ", victoria" : ""));
    }

    /** Dos partidas con la misma semilla y el mismo jugador tienen que ir exactamente igual. */
    private static void comprobarMismaSemilla() {
        Eleccion reto = new Eleccion(Modo.RETO_DEL_DIA, Dificultad.NORMAL, Aspecto.GIMBER, Mundo.PLAYA, 1);
        Partida una = new Partida(reto, Partida.semillaDelDia(), 0);
        Partida otra = new Partida(reto, Partida.semillaDelDia(), 0);
        jugar(una, new Bot(true, 1), 60 * 60, false);
        jugar(otra, new Bot(true, 1), 60 * 60, false);
        exigir(una.puntos == otra.puntos && una.esferas.size() == otra.esferas.size() && una.heroe.x == otra.heroe.x,
                "el reto del día no sale igual con la misma semilla");
    }

    /** Avanza la partida con el jugador automático, comprobando el estado en cada paso. */
    private static int jugar(Partida p, Bot bot, int pasosMaximos, boolean estrella) {
        Controles c = new Controles();
        Graphics2D g = IMAGEN.createGraphics();
        int pasos = 0;
        while (!p.terminada() && pasos < pasosMaximos) {
            int vidas = p.vidas;
            int nivel = p.nivel;
            int puntos = p.puntos;
            boolean habiaReina = hayReina(p);
            if (estrella) {
                p.poderes.activar(TipoObjeto.ESTRELLA);
            }
            bot.decidir(p, c);
            p.actualizar(PASO, c);
            comprobar(p, puntos);
            vidaPerdida |= p.vidas < vidas;
            nivelSubido |= p.nivel > nivel;
            jefeDerrotado |= habiaReina && !hayReina(p);
            if (pasos % 300 == 0) {
                PintorPartida.dibujar(g, p);
            }
            pasos++;
        }
        PintorPartida.dibujar(g, p);
        g.dispose();
        pasosTotales += pasos;
        return pasos;
    }

    private static boolean hayReina(Partida p) {
        for (Esfera e : p.esferas) {
            if (e.tipo == TipoEsfera.REINA) {
                return true;
            }
        }
        return false;
    }

    /** Comprueba que nada ha quedado en un estado imposible. */
    private static void comprobar(Partida p, int puntosAntes) {
        exigir(p.vidas >= 0 && p.vidas <= Partida.VIDAS_MAXIMAS, "vidas imposibles: " + p.vidas);
        exigir(p.puntos >= puntosAntes, "los puntos han bajado");
        exigir(p.combo >= 0 && p.multiplicador() >= 1 && p.multiplicador() <= Partida.MULTIPLICADOR_MAXIMO,
                "combo imposible");
        exigir(p.tiempo >= 0 && p.tiempo < 100000, "tiempo imposible: " + p.tiempo);
        exigir(p.heroe.x >= Heroe.MEDIO_ANCHO && p.heroe.x <= Medidas.ANCHO - Heroe.MEDIO_ANCHO, "héroe fuera");
        exigir(p.arpones.size() <= 2, "más de dos arpones");
        exigir(p.esferas.size() < 400, "demasiadas esferas: " + p.esferas.size());
        exigir(p.objetos.size() < 100 && p.naves.size() < 10, "demasiados objetos o naves");
        exigir(p.efectos.particulas() <= 500, "demasiadas partículas");
        exigir(p.aciertos <= p.disparos, "más aciertos que disparos");
        for (Esfera e : p.esferas) {
            exigir(e.vida >= 1 && e.tamano >= 0 && e.tamano <= 3, "esfera imposible");
            exigir(e.x >= e.radio - MARGEN && e.x <= Medidas.ANCHO - e.radio + MARGEN, "esfera fuera en x: " + e.x);
            exigir(e.y >= Medidas.TECHO + e.radio - MARGEN && e.y <= Medidas.SUELO - e.radio + MARGEN,
                    "esfera fuera en y: " + e.y + " (" + e.tipo + ")");
        }
        for (Arpon a : p.arpones) {
            exigir(a.yPunta >= Medidas.TECHO && a.yPunta <= Medidas.SUELO, "arpón fuera");
        }
        for (Objeto o : p.objetos) {
            exigir(o.x >= 0 && o.x <= Medidas.ANCHO && o.y <= Medidas.SUELO, "objeto fuera");
        }
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            System.err.println("PRUEBA FALLIDA: " + mensaje);
            System.exit(1);
        }
    }
}
