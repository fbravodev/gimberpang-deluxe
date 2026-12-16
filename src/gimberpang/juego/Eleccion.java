package gimberpang.juego;

import gimberpang.comun.Aspecto;
import gimberpang.comun.Mundo;

/**
 * Lo que el jugador elige antes de empezar una partida.
 *
 * @param modo       modo de juego
 * @param dificultad dificultad
 * @param aspecto    personaje
 * @param mundo      mundo en el que se empieza
 * @param nivel      nivel del mundo en el que se empieza (1 a 5; solo cuenta en Aventura)
 */
public record Eleccion(Modo modo, Dificultad dificultad, Aspecto aspecto, Mundo mundo, int nivel) {
}
