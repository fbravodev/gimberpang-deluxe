package gimberpang.audio;

import static gimberpang.audio.Onda.CUADRADA;
import static gimberpang.audio.Onda.PULSO;
import static gimberpang.audio.Onda.PULSO_FINO;
import static gimberpang.audio.Onda.RUIDO;
import static gimberpang.audio.Onda.SENO;
import static gimberpang.audio.Onda.SIERRA;
import static gimberpang.audio.Onda.TRIANGULO;
import static gimberpang.audio.Toque.GOLPE;
import static gimberpang.audio.Toque.NOTA;
import static gimberpang.audio.Toque.SUAVE;

import gimberpang.comun.Efecto;

/**
 * Los efectos de sonido del juego. Todos se hacen igual: una {@link Pista}
 * con la duración del efecto, a la que se le suman trazos
 * (toque, onda, inicio, duración, frecuencia inicial, frecuencia final,
 * volumen) o frases de notas, y al final se le pone su nivel.
 */
final class Efectos {

    private Efectos() {
    }

    /**
     * Fabrica el sonido de un efecto.
     *
     * @param efecto el efecto
     * @return sus muestras de sonido
     */
    static float[] crear(Efecto efecto) {
        Pista pista = switch (efecto) {
            // Un «piu» corto hacia arriba.
            case DISPARO -> new Pista(0.15)
                    .trazo(GOLPE, PULSO, 0.00, 0.13, 520, 1400, 0.8)
                    .trazo(GOLPE, RUIDO, 0.00, 0.03, 12000, 6000, 0.35)
                    .nivel(0.40);
            // Un «tac» seco.
            case ARPON_TECHO -> new Pista(0.10)
                    .trazo(GOLPE, RUIDO, 0.00, 0.04, 9000, 4000, 0.6)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.08, 1100, 700, 0.7)
                    .nivel(0.35);
            // Los tres «pop»: cuanto más grande la esfera, más grave y más largo.
            case POP_GRANDE -> new Pista(0.32)
                    .trazo(GOLPE, SENO, 0.00, 0.30, 260, 60, 1.0)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.18, 520, 120, 0.4)
                    .trazo(GOLPE, RUIDO, 0.00, 0.10, 5000, 900, 0.5)
                    .nivel(0.65);
            case POP_MEDIANA -> new Pista(0.22)
                    .trazo(GOLPE, SENO, 0.00, 0.20, 420, 130, 1.0)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.12, 840, 260, 0.4)
                    .trazo(GOLPE, RUIDO, 0.00, 0.07, 7000, 1800, 0.45)
                    .nivel(0.55);
            case POP_PEQUENA -> new Pista(0.14)
                    .trazo(GOLPE, SENO, 0.00, 0.12, 760, 300, 1.0)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.08, 1520, 600, 0.4)
                    .trazo(GOLPE, RUIDO, 0.00, 0.04, 10000, 4000, 0.4)
                    .nivel(0.48);
            // Un «clang» metálico: tonos que no afinan entre sí.
            case GOLPE_ACERO -> new Pista(0.32)
                    .trazo(GOLPE, CUADRADA, 0.00, 0.30, 1180, 1180, 0.5)
                    .trazo(GOLPE, SENO, 0.00, 0.26, 1773, 1773, 0.5)
                    .trazo(GOLPE, SENO, 0.00, 0.20, 2931, 2931, 0.35)
                    .trazo(GOLPE, RUIDO, 0.00, 0.02, 14000, 8000, 0.5)
                    .nivel(0.45);
            // Chasquido, estruendo que se apaga y un grave que le da cuerpo.
            case BOMBA -> new Pista(0.95)
                    .trazo(GOLPE, RUIDO, 0.00, 0.06, 16000, 6000, 0.9)
                    .trazo(GOLPE, RUIDO, 0.00, 0.90, 2600, 180, 1.0)
                    .trazo(GOLPE, SENO, 0.00, 0.60, 150, 38, 1.0)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.35, 90, 45, 0.6)
                    .nivel(0.85);
            // Campanitas de cristal y un soplo frío.
            case HIELO -> new Pista(0.70)
                    .trazo(GOLPE, SENO, 0.00, 0.30, 2637, 2637, 0.6)
                    .trazo(GOLPE, SENO, 0.05, 0.30, 3520, 3520, 0.5)
                    .trazo(GOLPE, SENO, 0.10, 0.30, 2093, 2093, 0.5)
                    .trazo(GOLPE, SENO, 0.16, 0.30, 3136, 3136, 0.5)
                    .trazo(GOLPE, RUIDO, 0.00, 0.25, 16000, 9000, 0.25)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.50, 1800, 600, 0.2)
                    .eco(0.07, 0.4)
                    .nivel(0.50);
            // Tres crujidos seguidos, cada uno más grave.
            case BLOQUE_ROTO -> new Pista(0.30)
                    .trazo(GOLPE, RUIDO, 0.00, 0.08, 3000, 1200, 0.9)
                    .trazo(GOLPE, RUIDO, 0.06, 0.10, 1800, 600, 0.7)
                    .trazo(GOLPE, RUIDO, 0.14, 0.14, 900, 300, 0.5)
                    .trazo(GOLPE, CUADRADA, 0.00, 0.12, 180, 90, 0.5)
                    .nivel(0.55);
            // Dos notitas rápidas hacia arriba y una tercera que se queda sonando.
            case RECOGER_FRUTA -> new Pista(0.24)
                    .frase(NOTA, PULSO, 0.00, 0.045, "do6:1 mi6:1", 0.7)
                    .trazo(GOLPE, PULSO, 0.09, 0.14, 1568, 1568, 0.8)
                    .nivel(0.42);
            // Una escalera larga que sube, con un silbido por debajo.
            case RECOGER_PODER -> new Pista(0.62)
                    .frase(NOTA, SIERRA, 0.00, 0.05, "do5:1 sol5:1 do6:1 mi6:1 sol6:1 do7:4", 0.6)
                    .trazo(NOTA, TRIANGULO, 0.00, 0.45, 300, 1800, 0.4)
                    .eco(0.06, 0.3)
                    .nivel(0.50);
            // Fanfarria pequeña.
            case VIDA_EXTRA -> new Pista(0.92)
                    .frase(NOTA, PULSO, 0.00, 0.065, "sol5:1 si5:1 re6:1 sol6:2 re6:1 sol6:1 si6:4", 0.7)
                    .frase(NOTA, TRIANGULO, 0.00, 0.065, "sol4:3 sol4:2 re5:2 sol5:4", 0.5)
                    .eco(0.08, 0.3)
                    .nivel(0.55);
            // Cristal que salta y un tono que se viene abajo.
            case ESCUDO_ROTO -> new Pista(0.45)
                    .trazo(GOLPE, RUIDO, 0.00, 0.12, 14000, 5000, 0.7)
                    .trazo(GOLPE, SIERRA, 0.00, 0.40, 1400, 180, 0.7)
                    .trazo(GOLPE, SENO, 0.02, 0.30, 2200, 2200, 0.4)
                    .trazo(GOLPE, SENO, 0.05, 0.30, 3300, 3300, 0.3)
                    .nivel(0.55);
            // Caída áspera.
            case DANO -> new Pista(0.40)
                    .trazo(NOTA, CUADRADA, 0.00, 0.36, 420, 90, 0.8)
                    .trazo(GOLPE, SIERRA, 0.00, 0.30, 210, 60, 0.5)
                    .trazo(GOLPE, RUIDO, 0.00, 0.10, 4000, 1000, 0.5)
                    .nivel(0.60);
            // Baja dando tumbos y acaba en un golpe grave.
            case MUERTE -> new Pista(1.32)
                    .frase(NOTA, PULSO, 0.00, 0.11, "la5:1 fa5:1 sol#5:1 mi5:1 fa5:1 re5:1 mi5:1 do5:1", 0.7)
                    .trazo(NOTA, TRIANGULO, 0.88, 0.40, 220, 55, 0.9)
                    .trazo(GOLPE, RUIDO, 0.88, 0.25, 2000, 300, 0.5)
                    .nivel(0.60);
            // Motor que sube y baja, flojito.
            case NAVE_PASA -> new Pista(0.62)
                    .trazo(NOTA, TRIANGULO, 0.00, 0.15, 500, 800, 0.6)
                    .trazo(NOTA, TRIANGULO, 0.15, 0.15, 800, 500, 0.6)
                    .trazo(NOTA, TRIANGULO, 0.30, 0.15, 500, 800, 0.6)
                    .trazo(NOTA, TRIANGULO, 0.45, 0.15, 800, 500, 0.6)
                    .trazo(SUAVE, SIERRA, 0.00, 0.60, 120, 160, 0.3)
                    .nivel(0.30);
            // Estallido y silbido que cae.
            case NAVE_DERRIBADA -> new Pista(0.70)
                    .trazo(GOLPE, RUIDO, 0.00, 0.50, 4000, 400, 0.9)
                    .trazo(NOTA, SIERRA, 0.00, 0.65, 1500, 160, 0.6)
                    .trazo(GOLPE, SENO, 0.00, 0.30, 200, 60, 0.7)
                    .nivel(0.65);
            // Dos notas brillantes; el juego le sube el tono con el combo.
            case COMBO -> new Pista(0.16)
                    .trazo(GOLPE, PULSO, 0.00, 0.05, 880, 880, 0.7)
                    .trazo(GOLPE, PULSO, 0.04, 0.11, 1320, 1320, 0.8)
                    .trazo(GOLPE, TRIANGULO, 0.04, 0.11, 2640, 2640, 0.3)
                    .nivel(0.42);
            // La explosión más grande: dos estallidos seguidos y un grave largo.
            case DINAMITA -> new Pista(1.45)
                    .trazo(GOLPE, RUIDO, 0.00, 0.05, 16000, 8000, 1.0)
                    .trazo(GOLPE, RUIDO, 0.00, 1.40, 3500, 120, 1.0)
                    .trazo(GOLPE, SENO, 0.00, 0.90, 180, 30, 1.0)
                    .trazo(GOLPE, SIERRA, 0.00, 0.50, 400, 50, 0.4)
                    .trazo(GOLPE, RUIDO, 0.18, 1.00, 1800, 100, 0.7)
                    .trazo(GOLPE, SENO, 0.18, 0.70, 120, 28, 0.8)
                    .nivel(0.85);
            // Tic, tac, tic, tac y un tono que se frena.
            case RELOJ -> new Pista(0.70)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.05, 2000, 2000, 0.8)
                    .trazo(GOLPE, TRIANGULO, 0.14, 0.05, 1500, 1500, 0.8)
                    .trazo(GOLPE, TRIANGULO, 0.28, 0.05, 2000, 2000, 0.8)
                    .trazo(GOLPE, TRIANGULO, 0.42, 0.05, 1500, 1500, 0.8)
                    .trazo(SUAVE, SENO, 0.00, 0.65, 900, 220, 0.5)
                    .nivel(0.45);
            // Los sonidos del menú: cortos y discretos.
            case MENU_MOVER -> new Pista(0.06)
                    .trazo(GOLPE, TRIANGULO, 0.00, 0.05, 880, 880, 0.8)
                    .trazo(GOLPE, PULSO, 0.00, 0.03, 1760, 1760, 0.2)
                    .nivel(0.28);
            case MENU_ELEGIR -> new Pista(0.20)
                    .frase(GOLPE, PULSO, 0.00, 0.06, "mi6:1 la6:2", 0.7)
                    .nivel(0.38);
            case MENU_ATRAS -> new Pista(0.20)
                    .frase(GOLPE, PULSO, 0.00, 0.06, "la5:1 mi5:2", 0.7)
                    .nivel(0.36);
            case PAUSA -> new Pista(0.52)
                    .frase(NOTA, TRIANGULO, 0.00, 0.08, "sol5:1 re5:1 sol4:2", 0.7)
                    .eco(0.09, 0.3)
                    .nivel(0.40);
            // La cuenta atrás: un pitido por número y uno más agudo y largo para el «¡YA!».
            case CUENTA_ATRAS -> new Pista(0.18)
                    .trazo(NOTA, CUADRADA, 0.00, 0.16, 660, 660, 0.7)
                    .nivel(0.40);
            case YA -> new Pista(0.46)
                    .trazo(NOTA, CUADRADA, 0.00, 0.42, 1320, 1320, 0.7)
                    .trazo(NOTA, PULSO, 0.00, 0.42, 1980, 1980, 0.3)
                    .trazo(NOTA, TRIANGULO, 0.00, 0.42, 660, 660, 0.5)
                    .nivel(0.50);
            // Dos pitidos de aviso.
            case TIEMPO_BAJO -> new Pista(0.22)
                    .trazo(NOTA, PULSO_FINO, 0.00, 0.08, 1568, 1568, 0.8)
                    .trazo(NOTA, PULSO_FINO, 0.12, 0.08, 1568, 1568, 0.8)
                    .nivel(0.40);
            // Melodía de victoria: sube y se queda arriba.
            case NIVEL_SUPERADO -> new Pista(1.80)
                    .frase(NOTA, PULSO, 0.00, 0.085, "sol5:1 do6:1 mi6:1 sol6:2 mi6:1 sol6:2 la6:2 si6:2 do7:6", 0.6)
                    .frase(NOTA, CUADRADA, 0.00, 0.085, "mi5:1 sol5:1 do6:1 mi6:2 do6:1 mi6:2 fa6:2 sol6:2 mi6:6", 0.35)
                    .frase(NOTA, TRIANGULO, 0.00, 0.085, "do3:3 do3:3 do3:2 fa3:2 sol3:2 do3:6", 0.6)
                    .eco(0.12, 0.3)
                    .nivel(0.60);
            // El jefe revienta y suena una fanfarria.
            case JEFE_DERROTADO -> new Pista(2.90)
                    .trazo(GOLPE, RUIDO, 0.00, 0.90, 2500, 150, 0.8)
                    .trazo(GOLPE, SENO, 0.00, 0.70, 140, 35, 0.9)
                    .frase(NOTA, PULSO, 0.45, 0.09, "re5:2 re5:1 re5:1 fa#5:2 la5:2 re6:4 la5:2 re6:2 fa#6:8", 0.6)
                    .frase(NOTA, CUADRADA, 0.45, 0.09, "la4:2 la4:1 la4:1 re5:2 fa#5:2 la5:4 fa#5:2 la5:2 re6:8", 0.35)
                    .frase(NOTA, TRIANGULO, 0.45, 0.09, "re3:4 re3:4 re3:4 la2:4 re3:8", 0.6)
                    .eco(0.12, 0.3)
                    .nivel(0.65);
            // Melodía triste que baja.
            case FIN_PARTIDA -> new Pista(2.85)
                    .frase(NOTA, PULSO, 0.00, 0.14, "la5:2 mi5:2 do5:2 la4:2 si4:2 sol#4:2 la4:6", 0.6)
                    .frase(NOTA, TRIANGULO, 0.00, 0.14, "do5:2 la4:2 mi4:2 do4:2 re4:2 si3:2 do4:6", 0.5)
                    .frase(NOTA, TRIANGULO, 0.00, 0.14, "la2:8 mi2:4 la2:6", 0.6)
                    .eco(0.15, 0.3)
                    .nivel(0.55);
            // Fanfarria rápida y brillante.
            case RECORD -> new Pista(1.18)
                    .frase(NOTA, PULSO, 0.00, 0.06, "do6:1 mi6:1 sol6:1 do7:1 sol6:1 do7:1 mi7:2 do7:1 mi7:1 sol7:6", 0.6)
                    .frase(NOTA, CUADRADA, 0.00, 0.06, "mi5:1 sol5:1 do6:1 mi6:1 do6:1 mi6:1 sol6:2 mi6:1 sol6:1 do7:6", 0.35)
                    .frase(NOTA, TRIANGULO, 0.00, 0.06, "do4:4 do4:4 do4:2 sol4:6", 0.5)
                    .eco(0.09, 0.35)
                    .nivel(0.58);
        };
        return pista.muestras;
    }
}
