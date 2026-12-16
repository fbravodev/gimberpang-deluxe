package gimberpang.juego;

/**
 * Resultado de una partida terminada.
 *
 * @param modo       modo de juego
 * @param dificultad dificultad
 * @param puntos     puntos conseguidos
 * @param nivel      nivel alcanzado (en Aventura, del 1 al 30)
 * @param esferas    esferas rotas
 * @param mejorCombo combo más largo
 * @param disparos   arpones lanzados
 * @param aciertos   arpones que dieron en algo
 * @param naves      naves derribadas
 * @param segundos   duración de la partida
 * @param victoria   true si se completó la aventura
 */
public record Resumen(Modo modo, Dificultad dificultad, int puntos, int nivel, int esferas, int mejorCombo,
                      int disparos, int aciertos, int naves, int segundos, boolean victoria) {

    /**
     * Calcula la puntería.
     *
     * @return porcentaje de arpones que dieron en algo
     */
    public int punteria() {
        return disparos == 0 ? 0 : aciertos * 100 / disparos;
    }
}
