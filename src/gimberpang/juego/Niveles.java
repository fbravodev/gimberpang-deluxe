package gimberpang.juego;

import static gimberpang.comun.TipoEsfera.ACERO;
import static gimberpang.comun.TipoEsfera.BOMBA;
import static gimberpang.comun.TipoEsfera.COMETA;
import static gimberpang.comun.TipoEsfera.FANTASMA;
import static gimberpang.comun.TipoEsfera.GOMA;
import static gimberpang.comun.TipoEsfera.HIDRA;
import static gimberpang.comun.TipoEsfera.HIELO;
import static gimberpang.comun.TipoEsfera.NORMAL;
import static gimberpang.comun.TipoEsfera.REINA;

import gimberpang.comun.Mundo;

/**
 * Los 30 niveles de la aventura, hechos a mano: 6 mundos de 5 niveles. El
 * quinto de cada mundo es el jefe. Cada esfera se escribe como tipo, tamaño,
 * x, y y sentido (1 derecha, -1 izquierda); cada bloque, como x, y y ancho.
 */
final class Niveles {

    static final int POR_MUNDO = 5;

    private Niveles() {
    }

    static Nivel de(Mundo mundo, int numero) {
        return switch (mundo) {
            case PLAYA -> playa(numero);
            case BOSQUE -> bosque(numero);
            case CIUDAD -> ciudad(numero);
            case VOLCAN -> volcan(numero);
            case GLACIAR -> glaciar(numero);
            case ESPACIO -> espacio(numero);
        };
    }

    private static Nivel playa(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(60).esfera(NORMAL, 2, 300, 200, 1);
            case 2 -> new Nivel(70).esfera(NORMAL, 2, 240, 200, 1).esfera(NORMAL, 2, 720, 200, -1);
            case 3 -> new Nivel(80).esfera(NORMAL, 3, 300, 160, 1).fragil(400, 300, 160);
            case 4 -> new Nivel(90).esfera(NORMAL, 3, 250, 160, 1).esfera(NORMAL, 2, 700, 200, -1)
                    .solido(400, 250, 160).fragil(160, 320, 120).fragil(680, 320, 120);
            default -> new Nivel(120).esfera(REINA, 3, 480, 180, 1);
        };
    }

    private static Nivel bosque(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(70).esfera(GOMA, 2, 250, 200, 1).esfera(GOMA, 2, 710, 200, -1);
            case 2 -> new Nivel(80).esfera(HIDRA, 2, 600, 180, 1).esfera(NORMAL, 2, 200, 220, -1)
                    .fragil(420, 300, 120);
            case 3 -> new Nivel(90).esfera(GOMA, 3, 400, 160, 1).esfera(HIDRA, 1, 600, 200, -1)
                    .solido(120, 240, 140).solido(700, 240, 140);
            case 4 -> new Nivel(100).esfera(HIDRA, 2, 240, 180, 1).esfera(GOMA, 2, 720, 180, -1)
                    .esfera(NORMAL, 3, 480, 150, 1).fragil(300, 320, 360);
            default -> new Nivel(130).esfera(REINA, 3, 480, 180, 1).esfera(GOMA, 1, 150, 200, 1)
                    .esfera(GOMA, 1, 810, 200, -1);
        };
    }

    private static Nivel ciudad(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(80).esfera(ACERO, 2, 300, 200, 1).esfera(NORMAL, 2, 660, 200, -1);
            case 2 -> new Nivel(80).esfera(BOMBA, 2, 480, 180, 1).esfera(NORMAL, 2, 260, 220, -1)
                    .esfera(NORMAL, 2, 700, 220, 1);
            case 3 -> new Nivel(100).esfera(ACERO, 2, 200, 200, 1).esfera(ACERO, 2, 760, 200, -1)
                    .esfera(BOMBA, 1, 480, 160, 1).solido(400, 280, 160);
            case 4 -> new Nivel(110).esfera(ACERO, 3, 480, 150, 1).esfera(BOMBA, 2, 280, 200, 1)
                    .esfera(NORMAL, 2, 680, 200, -1).solido(100, 300, 120).solido(740, 300, 120)
                    .fragil(420, 330, 120);
            default -> new Nivel(140).esfera(REINA, 3, 480, 180, 1).esfera(ACERO, 1, 150, 200, 1)
                    .esfera(ACERO, 1, 810, 200, -1);
        };
    }

    private static Nivel volcan(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(80).esfera(COMETA, 1, 200, 150, 1).esfera(COMETA, 1, 760, 150, -1)
                    .esfera(NORMAL, 2, 480, 200, 1);
            case 2 -> new Nivel(90).esfera(COMETA, 2, 300, 150, 1).esfera(BOMBA, 2, 660, 200, -1)
                    .esfera(NORMAL, 2, 480, 220, 1).fragil(420, 300, 120);
            case 3 -> new Nivel(100).esfera(COMETA, 2, 100, 140, 1).esfera(COMETA, 2, 860, 140, -1)
                    .esfera(GOMA, 2, 480, 200, 1).solido(200, 280, 120).solido(640, 280, 120);
            case 4 -> new Nivel(110).esfera(COMETA, 3, 480, 160, 1).esfera(BOMBA, 2, 220, 200, 1)
                    .esfera(ACERO, 2, 740, 200, -1).fragil(360, 330, 240);
            default -> new Nivel(140).esfera(REINA, 3, 480, 180, 1).esfera(COMETA, 1, 150, 150, 1)
                    .esfera(COMETA, 1, 810, 150, -1);
        };
    }

    private static Nivel glaciar(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(80).esfera(HIELO, 2, 300, 200, 1).esfera(NORMAL, 2, 660, 200, -1);
            case 2 -> new Nivel(90).esfera(FANTASMA, 2, 260, 200, 1).esfera(FANTASMA, 2, 700, 200, -1)
                    .fragil(420, 300, 120);
            case 3 -> new Nivel(100).esfera(HIELO, 3, 480, 150, 1).esfera(FANTASMA, 2, 400, 320, 1)
                    .solido(140, 270, 140).solido(680, 270, 140);
            case 4 -> new Nivel(110).esfera(FANTASMA, 3, 340, 150, 1).esfera(HIELO, 2, 620, 200, -1)
                    .esfera(GOMA, 2, 480, 320, 1).fragil(120, 320, 160).fragil(680, 320, 160)
                    .solido(420, 240, 120);
            default -> new Nivel(140).esfera(REINA, 3, 480, 180, 1).esfera(FANTASMA, 1, 150, 200, 1)
                    .esfera(FANTASMA, 1, 810, 200, -1);
        };
    }

    private static Nivel espacio(int numero) {
        return switch (numero) {
            case 1 -> new Nivel(90).esfera(NORMAL, 3, 300, 160, 1).esfera(COMETA, 1, 700, 150, -1);
            case 2 -> new Nivel(100).esfera(GOMA, 2, 200, 200, 1).esfera(ACERO, 2, 480, 180, -1)
                    .esfera(HIELO, 2, 760, 200, -1).solido(420, 300, 120);
            case 3 -> new Nivel(110).esfera(HIDRA, 2, 400, 180, 1).esfera(BOMBA, 2, 560, 160, -1)
                    .esfera(FANTASMA, 2, 880, 200, -1).fragil(160, 320, 160).fragil(640, 320, 160);
            case 4 -> new Nivel(120).esfera(ACERO, 3, 480, 150, 1).esfera(COMETA, 2, 300, 140, 1)
                    .esfera(GOMA, 2, 640, 200, -1).esfera(BOMBA, 1, 360, 200, -1)
                    .solido(120, 260, 120).solido(720, 260, 120).fragil(400, 330, 160);
            default -> new Nivel(160).esfera(REINA, 3, 480, 180, 1).esfera(COMETA, 1, 150, 150, 1)
                    .esfera(FANTASMA, 1, 810, 200, -1);
        };
    }
}
