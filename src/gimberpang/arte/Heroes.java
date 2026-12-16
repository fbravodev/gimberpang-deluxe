package gimberpang.arte;

import static gimberpang.arte.Pincel.BLANCO;
import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.ciclo;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.curva;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.redondo;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.comun.Aspecto;
import gimberpang.comun.EstadoHeroe;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/**
 * Los tres héroes. Son muñecos articulados: una {@link Pose} dice cómo están
 * las piernas, los brazos, el cuerpo y la cara en cada instante, y el mismo
 * esqueleto se viste con el traje y la cabeza de cada personaje. Se dibujan
 * mirando a la derecha, con los pies en el origen; para la izquierda se
 * voltea el lienzo.
 */
final class Heroes {

    /** Ojos de la cara. */
    private enum Ojos { ABIERTOS, CERRADOS, APRETADOS, EQUIS, FELICES, ARRIBA }

    /** Boca de la cara. */
    private enum Boca { SONRISA, ABIERTA, SUSTO, MUECA }

    /**
     * Postura del muñeco. Los ángulos van en radianes: 0 es colgando hacia
     * abajo y lo positivo es hacia delante.
     */
    private static final class Pose {
        double x;
        double y;
        double giro;
        double cabeza;
        double piernaA = 0.14;
        double rodillaA = 0.05;
        double piernaB = -0.14;
        double rodillaB = 0.05;
        double brazoA = 0.1;
        double codoA = 0.25;
        double brazoB = -0.1;
        double codoB = 0.25;
        double estirarA = 1;
        Ojos ojos = Ojos.ABIERTOS;
        Boca boca = Boca.SONRISA;
    }

    /**
     * Colores de las extremidades de un personaje.
     *
     * @param brazo     parte alta del brazo
     * @param antebrazo parte baja del brazo
     * @param mano      mano
     * @param muslo     parte alta de la pierna
     * @param pierna    parte baja de la pierna
     * @param zapato    zapato
     * @param suela     suela del zapato
     */
    private record Traje(Color brazo, Color antebrazo, Color mano, Color muslo, Color pierna, Color zapato,
                         Color suela) {
    }

    /**
     * Colores de la cara: los humanos la tienen de tinta con brillo en los
     * ojos; el robot, de luces.
     *
     * @param trazo  color de ojos y boca
     * @param hueco  color del interior de la boca abierta
     * @param brillo true si los ojos llevan un brillo blanco
     */
    private record Cara(Color trazo, Color hueco, boolean brillo) {
    }

    private static final double MUSLO = 6.4;
    private static final double PIERNA = 6.4;
    private static final double BRAZO = 6;
    private static final double ANTEBRAZO = 6;
    /** Altura del tobillo sobre el suelo con el pie apoyado. */
    private static final double TOBILLO = 2.5;
    /** Altura del cuello sobre la cadera: ahí gira la cabeza. */
    private static final double CUELLO = -17;
    /** Altura del centro de la cabeza sobre la cadera. */
    private static final double CABEZA = -29;
    private static final double GROSOR = 1.7;

    private static final Color PIEL = new Color(255, 216, 174);
    private static final Color NARANJA = new Color(255, 140, 40);
    private static final Color PELO = new Color(126, 74, 40);
    private static final Color MORENA = new Color(222, 154, 112);
    private static final Color VIOLETA = new Color(150, 96, 248);
    private static final Color ROSA = new Color(255, 104, 164);
    private static final Color NIEVE = new Color(244, 244, 255);
    private static final Color TURQUESA = new Color(40, 204, 192);
    private static final Color HIERRO = new Color(92, 102, 136);
    private static final Color PLATA = new Color(208, 216, 232);
    private static final Color LUZ = new Color(150, 255, 236);

    private static final Cara HUMANA = new Cara(TINTA, new Color(150, 30, 56), true);
    private static final Cara ROBOT = new Cara(LUZ, LUZ, false);

    private Heroes() {
    }

    /**
     * Dibuja al héroe.
     *
     * @param g       dónde se dibuja
     * @param aspecto personaje elegido
     * @param estado  qué está haciendo
     * @param derecha true si mira a la derecha
     * @param xCentro centro en x
     * @param yPies   coordenada y de los pies
     * @param t       tiempo en segundos
     */
    static void dibujar(Graphics2D g, Aspecto aspecto, EstadoHeroe estado, boolean derecha, double xCentro,
                        double yPies, double t) {
        Graphics2D c = copia(g);
        c.translate(xCentro, yPies);
        c.scale(derecha ? 1 : -1, 1);
        Graphics2D figura = (Graphics2D) c.create();
        if (estado == EstadoHeroe.CAIDO) {
            figura.translate(30, -10.5);
            figura.rotate(-Math.PI / 2);
        }
        figura(figura, aspecto, pose(estado, t), t);
        figura.dispose();
        if (estado == EstadoHeroe.CAIDO) {
            for (int i = 0; i < 3; i++) {
                double a = t * 4 + i * Math.PI * 2 / 3;
                Path2D mareo = estrella(-12 + Math.cos(a) * 14, -31 + Math.sin(a) * 4, 4.2, 1.9, 5, a);
                pieza(c, mareo, new Color(255, 246, 150), new Color(255, 190, 40), 1.3);
            }
        }
        c.dispose();
    }

    // ------------------------------------------------------------ posturas

    private static Pose pose(EstadoHeroe estado, double t) {
        Pose p = new Pose();
        switch (estado) {
            case QUIETO -> {
                double aire = Math.sin(t * 2.4);
                p.y = aire * 0.7;
                p.cabeza = aire * 0.02;
                p.brazoA = 0.1 + aire * 0.05;
                p.brazoB = -0.1 - aire * 0.05;
                p.ojos = ciclo(t / 3.1) > 0.955 ? Ojos.CERRADOS : Ojos.ABIERTOS;
            }
            case CORRIENDO -> {
                double paso = t * Math.PI * 2 * 2.6;
                p.giro = 0.15;
                p.piernaA = Math.sin(paso) * 0.95;
                p.rodillaA = 0.2 + Math.max(0, Math.cos(paso));
                p.piernaB = -Math.sin(paso) * 0.95;
                p.rodillaB = 0.2 + Math.max(0, -Math.cos(paso));
                p.brazoA = -Math.sin(paso) * 0.95;
                p.codoA = 1.25;
                p.brazoB = Math.sin(paso) * 0.95;
                p.codoB = 1.25;
                p.cabeza = -0.06;
                p.boca = Boca.ABIERTA;
            }
            case DISPARANDO -> {
                p.giro = -0.08;
                p.cabeza = -0.16;
                p.y = Math.abs(Math.sin(t * 16)) * 0.8;
                p.piernaA = 0.4;
                p.piernaB = -0.4;
                p.brazoA = Math.PI + 0.3;
                p.codoA = -0.15;
                p.estirarA = 1.5;
                p.brazoB = 0.5;
                p.codoB = 1.3;
                p.ojos = Ojos.ARRIBA;
                p.boca = Boca.ABIERTA;
            }
            case GOLPEADO -> {
                p.x = Math.sin(t * 46) * 1.4;
                p.giro = -0.26;
                p.cabeza = -0.16;
                p.piernaA = 0.7;
                p.rodillaA = 0.1;
                p.piernaB = -0.3;
                p.rodillaB = 0.8;
                p.brazoA = -2.0;
                p.codoA = -0.3;
                p.brazoB = 2.0;
                p.codoB = 0.3;
                p.ojos = Ojos.APRETADOS;
                p.boca = Boca.SUSTO;
            }
            case CAIDO -> {
                p.piernaA = 0.55;
                p.piernaB = 0.1;
                p.brazoA = 1.1;
                p.codoA = 0.5;
                p.brazoB = 2.1;
                p.codoB = 0.3;
                p.ojos = Ojos.EQUIS;
                p.boca = Boca.MUECA;
            }
            case VICTORIA -> {
                double salto = Math.abs(Math.sin(t * Math.PI / 0.62));
                p.y = -salto * 9;
                p.giro = Math.sin(t * Math.PI / 0.62) * 0.07;
                p.piernaA = 0.3 + salto * 0.4;
                p.rodillaA = 0.2 + salto * 0.9;
                p.piernaB = -0.3 - salto * 0.3;
                p.rodillaB = 0.2 + salto * 0.9;
                p.brazoA = -2.3 - salto * 0.4;
                p.codoA = -0.2;
                p.brazoB = 2.3 + salto * 0.4;
                p.codoB = 0.2;
                p.ojos = Ojos.FELICES;
                p.boca = Boca.ABIERTA;
            }
        }
        return p;
    }

    // ------------------------------------------------------------ muñeco

    private static void figura(Graphics2D g, Aspecto aspecto, Pose p, double t) {
        Traje traje = traje(aspecto);
        double apoyoA = MUSLO * Math.cos(p.piernaA) + PIERNA * Math.cos(p.piernaA - p.rodillaA);
        double apoyoB = MUSLO * Math.cos(p.piernaB) + PIERNA * Math.cos(p.piernaB - p.rodillaB);
        double cadera = p.y - TOBILLO - Math.max(apoyoA, apoyoB);
        Graphics2D torso = (Graphics2D) g.create();
        torso.translate(p.x, cadera);
        torso.rotate(p.giro);
        Graphics2D cabeza = (Graphics2D) torso.create();
        cabeza.rotate(p.cabeza, 0, CUELLO);
        cabeza.translate(1.5, CABEZA);

        brazo(torso, 8, -13.5, p.brazoB, p.codoB, 1, oscuro(traje.brazo, 0.22), oscuro(traje.antebrazo, 0.22),
                oscuro(traje.mano, 0.14));
        pierna(g, p.x + 3.6, cadera, p.piernaB, p.rodillaB, oscuro(traje.muslo, 0.22), oscuro(traje.pierna, 0.22),
                oscuro(traje.zapato, 0.22), traje.suela);
        pierna(g, p.x - 3.2, cadera, p.piernaA, p.rodillaA, traje.muslo, traje.pierna, traje.zapato, traje.suela);
        switch (aspecto) {
            case GIMBER -> {
                cuerpoGimber(torso);
                cabezaGimber(cabeza, p);
            }
            case NOVA -> {
                cuerpoNova(torso);
                cabezaNova(cabeza, p);
            }
            case BOLT -> {
                cuerpoBolt(torso, t);
                cabezaBolt(cabeza, p, t);
            }
        }
        brazo(torso, -8, -13.5, p.brazoA, p.codoA, p.estirarA, traje.brazo, traje.antebrazo, traje.mano);
        cabeza.dispose();
        torso.dispose();
    }

    private static Traje traje(Aspecto aspecto) {
        return switch (aspecto) {
            case GIMBER -> new Traje(NARANJA, NARANJA, PIEL, new Color(74, 116, 210), new Color(74, 116, 210),
                    new Color(238, 62, 70), BLANCO);
            case NOVA -> new Traje(VIOLETA, VIOLETA, NIEVE, VIOLETA, NIEVE, NIEVE, new Color(120, 110, 170));
            case BOLT -> new Traje(HIERRO, TURQUESA, PLATA, HIERRO, TURQUESA, new Color(24, 160, 160),
                    new Color(50, 56, 84));
        };
    }

    /** Brazo de dos tramos con su mano. */
    private static void brazo(Graphics2D g, double x, double y, double hombro, double codo, double estirar,
                              Color alto, Color bajo, Color mano) {
        double x1 = x + Math.sin(hombro) * BRAZO * estirar;
        double y1 = y + Math.cos(hombro) * BRAZO * estirar;
        double x2 = x1 + Math.sin(hombro + codo) * ANTEBRAZO * estirar;
        double y2 = y1 + Math.cos(hombro + codo) * ANTEBRAZO * estirar;
        trazo(g, linea(x, y, x1, y1, x2, y2), TINTA, 5.4 + GROSOR * 1.6);
        trazo(g, linea(x, y, x1, y1), alto, 5.4);
        trazo(g, linea(x1, y1, x2, y2), bajo, 5.4);
        pieza(g, circulo(x2, y2, 3.6), mano, GROSOR * 0.85);
    }

    /** Pierna de dos tramos con su zapato. */
    private static void pierna(Graphics2D g, double x, double y, double muslo, double rodilla, Color alto,
                               Color bajo, Color zapato, Color suela) {
        double x1 = x + Math.sin(muslo) * MUSLO;
        double y1 = y + Math.cos(muslo) * MUSLO;
        double x2 = x1 + Math.sin(muslo - rodilla) * PIERNA;
        double y2 = y1 + Math.cos(muslo - rodilla) * PIERNA;
        trazo(g, linea(x, y, x1, y1, x2, y2), TINTA, 6.6 + GROSOR * 1.6);
        trazo(g, linea(x, y, x1, y1), alto, 6.6);
        trazo(g, linea(x1, y1, x2, y2), bajo, 6.6);
        Graphics2D pie = (Graphics2D) g.create();
        pie.translate(x2, y2);
        pie.rotate(-(muslo - rodilla) * 0.6);
        pieza(pie, caja(-4, -3, 11.6, 5.8, 2.9), zapato, GROSOR * 0.9);
        trazo(pie, linea(-2.4, 1.9, 5.8, 1.9), suela, 1.3);
        pie.dispose();
    }

    // ------------------------------------------------------------ caras

    private static void ojos(Graphics2D g, double x1, double x2, double y, Ojos tipo, Cara cara) {
        for (int i = 0; i < 2; i++) {
            double x = i == 0 ? x1 : x2;
            int lado = i == 0 ? 1 : -1;
            switch (tipo) {
                case ABIERTOS, ARRIBA -> {
                    double sube = tipo == Ojos.ARRIBA ? -1.3 : 0;
                    if (cara.brillo) {
                        plano(g, ovalo(x, y + sube, 2.2, 3.2), cara.trazo);
                        plano(g, circulo(x - 0.7, y + sube - 1.3, 0.95), BLANCO);
                    } else {
                        plano(g, caja(x - 1.8, y + sube - 3, 3.6, 6, 1.6), cara.trazo);
                    }
                }
                case CERRADOS -> trazo(g, curva(x - 2.3, y, x, y + 1.2, x + 2.3, y), cara.trazo, 1.5);
                case APRETADOS -> trazo(g, linea(x - lado * 2.2, y - 2.3, x + lado * 1.8, y, x - lado * 2.2, y + 2.3),
                        cara.trazo, 1.6);
                case EQUIS -> {
                    trazo(g, linea(x - 2.2, y - 2.2, x + 2.2, y + 2.2), cara.trazo, 1.6);
                    trazo(g, linea(x - 2.2, y + 2.2, x + 2.2, y - 2.2), cara.trazo, 1.6);
                }
                case FELICES -> trazo(g, curva(x - 2.5, y + 1.3, x, y - 1.9, x + 2.5, y + 1.3), cara.trazo, 1.7);
            }
        }
    }

    private static void boca(Graphics2D g, double x, double y, Boca tipo, Cara cara) {
        switch (tipo) {
            case SONRISA -> trazo(g, curva(x - 2.8, y - 0.6, x, y + 1.5, x + 2.8, y - 0.6), cara.trazo, 1.4);
            case ABIERTA -> {
                Arc2D forma = new Arc2D.Double(x - 3.6, y - 4.2, 7.2, 7.6, 180, 180, Arc2D.CHORD);
                plano(g, forma, cara.hueco);
                trazo(g, forma, cara.trazo, 1.2);
            }
            case SUSTO -> plano(g, ovalo(x, y + 0.6, 1.9, 2.5), cara.trazo);
            case MUECA -> trazo(g, linea(x - 3.2, y, x - 1.6, y + 1.3, x, y, x + 1.6, y + 1.3, x + 3.2, y), cara.trazo,
                    1.4);
        }
    }

    private static void rubor(Graphics2D g, double x, double y) {
        plano(g, ovalo(x, y, 2.3, 1.4), new Color(255, 110, 120, 110));
    }

    // ------------------------------------------------------------ Gimber

    private static void cuerpoGimber(Graphics2D g) {
        pieza(g, ovalo(-3.5, -16, 9.5, 5.2), oscuro(NARANJA, 0.2), GROSOR);
        pieza(g, caja(-10, -17, 20, 19.5, 7.5), NARANJA, GROSOR);
        trazo(g, linea(-8.6, -0.6, 8.6, -0.6), oscuro(NARANJA, 0.4), 1.4);
        trazo(g, curva(-3, -3.4, 2.5, -6.4, 8, -3.4), oscuro(NARANJA, 0.45), 1.3);
        trazo(g, linea(2.4, -15, 2, -10.6), new Color(255, 240, 210), 1.2);
        trazo(g, linea(5.6, -15, 6, -10.6), new Color(255, 240, 210), 1.2);
    }

    /** Cabeza de Gimber: pelo de punta y gafas de aviador puestas, con los ojos dentro de las lentes. */
    private static void cabezaGimber(Graphics2D g, Pose p) {
        pieza(g, mancha(-13.5, 5, -16.5, -3, -13, -6, -15.5, -12, -9, -11.5, -8, -17, -2, -14, 2, -18.5, 6, -14, 11.5,
                -15.5, 12, -9, 15, -5, 12, 4), PELO, GROSOR);
        pieza(g, circulo(-11.4, 3.4, 3), PIEL, oscuro(PIEL, 0.2), GROSOR * 0.8);
        pieza(g, ovalo(1, 2, 12.8, 11.8), PIEL, new Color(250, 190, 148), GROSOR);
        pieza(g, poligono(-11.4, -2, -6, -6.6, -2.5, -3, 1.5, -7, 5.5, -3.4, 9.5, -7, 13, -3, 12.4, -8.4, 8, -11.6, -7,
                -11.6, -11.6, -7.6), PELO, GROSOR * 0.8);
        Path2D cinta = linea(-12.6, 1.2, -4, 2, 13, 2);
        trazo(g, cinta, TINTA, 5);
        trazo(g, cinta, new Color(110, 72, 58), 2.8);
        lente(g, 0.4, 2.2, 6.2);
        lente(g, 10.2, 2.2, 5.2);
        ojos(g, 1.2, 10.3, 2.4, p.ojos, HUMANA);
        boca(g, 5.6, 9.4, p.boca, HUMANA);
        rubor(g, -5.2, 8.2);
    }

    /** Una lente de las gafas de aviador. */
    private static void lente(Graphics2D g, double x, double y, double r) {
        pieza(g, circulo(x, y, r), new Color(150, 96, 62), new Color(96, 58, 44), GROSOR * 0.85);
        pieza(g, circulo(x, y, r - 1.3), new Color(255, 230, 120), new Color(220, 150, 30), 0);
        pieza(g, circulo(x, y, r - 2.2), new Color(226, 250, 255), new Color(120, 206, 255), 0);
        trazo(g, new Arc2D.Double(x - r + 3, y - r + 3, (r - 3) * 2, (r - 3) * 2, 110, 50, Arc2D.OPEN), BLANCO, 1);
    }

    // ------------------------------------------------------------ Nova

    private static void cuerpoNova(Graphics2D g) {
        pieza(g, caja(-14.5, -17, 8, 13.5, 3), NIEVE, new Color(180, 180, 214), GROSOR);
        pieza(g, caja(-9.5, -17, 19, 19.2, 7), VIOLETA, GROSOR);
        pieza(g, caja(-9.5, -3, 19, 3.2, 1.4), NIEVE, new Color(190, 190, 220), GROSOR * 0.7);
        pieza(g, caja(-0.5, -12.6, 9.4, 6.6, 2), NIEVE, new Color(200, 200, 230), GROSOR * 0.75);
        plano(g, circulo(1.8, -9.3, 1.1), new Color(240, 70, 90));
        plano(g, circulo(4.3, -9.3, 1.1), new Color(255, 206, 60));
        plano(g, circulo(6.8, -9.3, 1.1), new Color(70, 210, 240));
    }

    /** Cabeza de Nova: pelo rosa con coleta dentro de un casco de cristal. */
    private static void cabezaNova(Graphics2D g, Pose p) {
        pieza(g, mancha(-8, -9, -13.4, -3, -13.2, 6, -9, 9.4, -6, 3), ROSA, GROSOR * 0.85);
        pieza(g, mancha(-11.5, 3, -12, -7, -5, -12.6, 5, -12.4, 11, -7, 12, 2), ROSA, GROSOR * 0.85);
        pieza(g, ovalo(1, 2, 10.8, 10.4), MORENA, new Color(204, 128, 92), GROSOR * 0.9);
        pieza(g, mancha(-9.6, -2.6, -3, -10, 9, -8.8, 11.6, -3, 5.4, -5.6, -1.6, -2), ROSA, GROSOR * 0.8);
        ojos(g, 2.6, 9, 2.6, p.ojos, HUMANA);
        boca(g, 5.8, 8.2, p.boca, HUMANA);
        rubor(g, -3.6, 7.2);
        redondo(g, circulo(0, 0, 15), 0, 0, 15, new float[] {0f, 0.7f, 1f},
                new Color[] {new Color(255, 255, 255, 0), new Color(214, 240, 255, 36), new Color(190, 228, 255, 120)});
        trazo(g, circulo(0, 0, 15), TINTA, GROSOR * 0.95);
        trazo(g, new Arc2D.Double(-12, -12, 24, 24, 112, 50, Arc2D.OPEN), new Color(255, 255, 255, 220), 1.8);
        plano(g, circulo(-11.4, 2.6, 1), new Color(255, 255, 255, 220));
        pieza(g, ovalo(-0.4, 13.6, 10, 3.2), NIEVE, new Color(186, 186, 220), GROSOR * 0.9);
    }

    // ------------------------------------------------------------ Bolt

    private static void cuerpoBolt(Graphics2D g, double t) {
        pieza(g, caja(-3, -20.5, 8, 5.5, 1.2), HIERRO, GROSOR * 0.8);
        pieza(g, caja(-10, -17, 20, 19, 5), TURQUESA, GROSOR);
        plano(g, caja(-10, -3, 20, 2.6, 0), new Color(20, 120, 130, 200));
        trazo(g, linea(-6.5, -11.4, -2, -11.4), new Color(16, 110, 120), 1.3);
        trazo(g, linea(-6.5, -8.6, -2, -8.6), new Color(16, 110, 120), 1.3);
        boolean late = ciclo(t * 1.4) < 0.5;
        pieza(g, circulo(4, -9.6, 3.3), late ? new Color(255, 250, 170) : new Color(255, 206, 80),
                late ? new Color(255, 190, 40) : new Color(226, 130, 20), GROSOR * 0.8);
    }

    /** Cabeza de Bolt: caja redondeada con una pantalla por cara y una antena que parpadea. */
    private static void cabezaBolt(Graphics2D g, Pose p, double t) {
        trazo(g, linea(-4, -10, -4, -14.6), TINTA, 3.6);
        trazo(g, linea(-4, -10, -4, -14.6), PLATA, 1.5);
        boolean parpadea = ciclo(t * 2) < 0.5;
        if (parpadea) {
            Interfaz.destello(g, -4, -15.6, 6.5, new Color(255, 230, 90), 0.8);
        }
        pieza(g, circulo(-4, -15.6, 2.4), parpadea ? new Color(255, 250, 170) : new Color(230, 150, 40),
                GROSOR * 0.8);
        pieza(g, circulo(-13.4, 0.6, 3.4), PLATA, GROSOR * 0.85);
        pieza(g, caja(-13.5, -11, 27, 22.5, 7), TURQUESA, GROSOR);
        plano(g, caja(-10, -9.2, 20, 3.2, 1.6), new Color(255, 255, 255, 90));
        pieza(g, caja(-6.6, -6.2, 19.4, 14.6, 4.5), new Color(40, 56, 92), new Color(14, 20, 44), GROSOR * 0.8);
        ojos(g, 0.4, 8, -0.4, p.ojos, ROBOT);
        boca(g, 4.2, 5, p.boca == Boca.ABIERTA ? Boca.SONRISA : p.boca, ROBOT);
    }
}
