package gimberpang.datos;

import gimberpang.juego.Dificultad;

/**
 * Una entrada de la tabla de récords.
 *
 * @param nombre     nombre del jugador
 * @param puntos     puntos conseguidos
 * @param nivel      nivel alcanzado
 * @param dificultad dificultad de la partida
 * @param fecha      día en que se consiguió (año-mes-día)
 */
public record Puntuacion(String nombre, int puntos, int nivel, Dificultad dificultad, String fecha) {
}
