package gimberpang.juego;

import gimberpang.comun.Aspecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoBloque;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;

/** Partidas colocadas a mano para la herramienta de capturas. */
public final class Escenas {

    private Escenas() {
    }

    /**
     * Crea una partida con un poco de todo a la vez, para revisar los dibujos
     * y el marcador lleno: una esfera de cada tipo, las tres naves, objetos,
     * bloques, dos arpones, combo y todos los poderes activos.
     *
     * @param mundo el mundo de fondo
     * @return la partida, ya en juego
     */
    public static Partida muestrario(Mundo mundo) {
        Partida p = new Partida(new Eleccion(Modo.SUPERVIVENCIA, Dificultad.NORMAL, Aspecto.GIMBER, mundo, 7), 1, 50000);
        p.esferas.clear();
        p.fase = Partida.Fase.JUGANDO;
        p.tiempoFase = 5;
        p.duracion = 125;
        p.puntos = 123450;
        p.combo = 14;
        p.tiempoCombo = 1.3;
        TipoEsfera[] tipos = TipoEsfera.values();
        for (int i = 0; i < tipos.length - 1; i++) {
            Esfera e = p.nueva(tipos[i], i % 4, 70 + i * 95, 330 - (i % 3) * 60, i % 2 == 0 ? 1 : -1);
            e.edad = i == 6 ? 3.5 : 0;
        }
        p.esferas.get(2).vida = 1;
        p.esferas.get(3).congelada = 2;
        p.bloques.add(new Bloque(TipoBloque.SOLIDO, 120, 200, 140, Nivel.ALTO_BLOQUE));
        p.bloques.add(new Bloque(TipoBloque.FRAGIL, 640, 200, 140, Nivel.ALTO_BLOQUE));
        p.naves.add(new Nave(TipoNave.AVIONETA, 1, 200, 90));
        p.naves.add(new Nave(TipoNave.JET, -1, 480, 120));
        p.naves.add(new Nave(TipoNave.OVNI, 1, 760, 100));
        TipoObjeto[] objetos = TipoObjeto.values();
        for (int i = 0; i < objetos.length; i++) {
            Objeto o = new Objeto(objetos[i], 40 + i * 54, i % 2 == 0 ? Medidas.SUELO - 16 : 260 + i * 6);
            o.enSuelo = i % 2 == 0 ? 1 : -1;
            p.objetos.add(o);
            p.poderes.activar(objetos[i]);
        }
        p.arpones.add(new Arpon(430, 180, false, false));
        p.arpones.add(new Arpon(530, 260, true, true));
        p.heroe.x = 480;
        p.heroe.invulnerable = 0;
        p.efectos.estallido(300, 300, Color.ORANGE, 30, 200);
        p.efectos.texto("+450", 300, 280, 18f, Color.YELLOW);
        return p;
    }

    /**
     * Crea una partida y deja que el jugador automático la juegue un rato.
     *
     * @param eleccion modo, dificultad, personaje, mundo y nivel
     * @param segundos cuánto se juega antes de devolverla
     * @return la partida, tal como ha quedado
     */
    public static Partida jugada(Eleccion eleccion, double segundos) {
        Partida p = new Partida(eleccion, 5, 20000);
        Bot bot = new Bot(true, 3);
        Controles c = new Controles();
        for (int i = 0; i < segundos * 60; i++) {
            bot.decidir(p, c);
            p.actualizar(1.0 / 60, c);
        }
        return p;
    }

    /**
     * Crea una partida de aventura parada en el recuento de «nivel superado».
     *
     * @return la partida, a medio contar el bonus
     */
    public static Partida nivelSuperado() {
        Partida p = jugada(new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.NOVA, Mundo.BOSQUE, 1), 5);
        p.esferas.clear();
        Controles c = new Controles();
        for (int i = 0; i < 90; i++) {
            p.actualizar(1.0 / 60, c);
        }
        return p;
    }

    /**
     * Crea una partida de contrarreloj a la que le quedan pocos segundos.
     *
     * @return la partida, con el aviso de tiempo bajo
     */
    public static Partida tiempoBajo() {
        Partida p = jugada(new Eleccion(Modo.CONTRARRELOJ, Dificultad.NORMAL, Aspecto.BOLT, Mundo.PLAYA, 1), 12);
        p.tiempo = 6.4;
        return p;
    }

    /**
     * Crea una partida que acaba de perder la última vida.
     *
     * @return la partida, con el cartel de «GAME OVER»
     */
    public static Partida gameOver() {
        Partida p = jugada(new Eleccion(Modo.SUPERVIVENCIA, Dificultad.NORMAL, Aspecto.GIMBER, Mundo.PLAYA, 1), 8);
        p.vidas = 1;
        p.heroe.invulnerable = 0;
        p.poderes.quitar(TipoObjeto.ESCUDO);
        p.heroeGolpeado();
        Controles c = new Controles();
        for (int i = 0; i < 40; i++) {
            p.actualizar(1.0 / 60, c);
        }
        return p;
    }
}
