package gimberpang.datos;

import gimberpang.juego.Dificultad;
import gimberpang.juego.Modo;

/**
 * Una partida del historial.
 *
 * @param fecha      día en que se jugó (año-mes-día)
 * @param modo       modo de juego
 * @param dificultad dificultad
 * @param puntos     puntos conseguidos
 * @param nivel      nivel alcanzado
 * @param segundos   duración
 */
public record PartidaJugada(String fecha, Modo modo, Dificultad dificultad, int puntos, int nivel, int segundos) {
}
