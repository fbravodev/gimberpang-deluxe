package gimberpang.arte;

import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoBloque;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Path2D;

/**
 * Los bloques de los niveles. El material cambia con el mundo, pero los dos
 * tipos se reconocen siempre igual: el SOLIDO es macizo, de contorno grueso
 * y con remaches; el FRAGIL es claro, tiene las esquinas rotas y grietas.
 * Cada bloque se guarda en un sello por material y tamaño.
 */
final class Bloques {

    private Bloques() {
    }

    /**
     * Dibuja un bloque.
     *
     * @param g     dónde se dibuja
     * @param tipo  tipo de bloque
     * @param mundo mundo del nivel
     * @param x     esquina izquierda
     * @param y     esquina superior
     * @param ancho ancho
     * @param alto  alto
     */
    static void dibujar(Graphics2D g, TipoBloque tipo, Mundo mundo, double x, double y, double ancho, double alto) {
        Graphics2D c = copia(g);
        int w = (int) Math.round(ancho);
        int h = (int) Math.round(alto);
        Sello s = Lienzos.sello(Lienzos.clave(Lienzos.BLOQUES, tipo.ordinal() * 8 + mundo.ordinal(), w, h), w + 8,
                h + 8, false, p -> {
                    p.translate(-w / 2.0, -h / 2.0);
                    if (tipo == TipoBloque.SOLIDO) {
                        solido(p, mundo, w, h);
                    } else {
                        fragil(p, mundo, w, h);
                    }
                });
        Lienzos.estampar(c, s, x + ancho / 2, y + alto / 2);
        c.dispose();
    }

    /** Número de tramos en que se reparte una medida del bloque. */
    private static int tramos(double medida, double corta) {
        return (int) Math.max(1, Math.round(medida / (corta * 1.7)));
    }

    // ------------------------------------------------------------ sólido

    private static Color colorSolido(Mundo mundo) {
        return switch (mundo) {
            case PLAYA -> new Color(190, 132, 78);
            case BOSQUE -> new Color(132, 146, 128);
            case CIUDAD -> new Color(110, 126, 170);
            case VOLCAN -> new Color(96, 74, 88);
            case GLACIAR -> new Color(84, 130, 200);
            case ESPACIO -> new Color(138, 134, 190);
        };
    }

    private static void solido(Graphics2D g, Mundo mundo, double w, double h) {
        Color color = colorSolido(mundo);
        double corta = Math.min(w, h);
        int nx = tramos(w, corta);
        int ny = tramos(h, corta);
        Shape forma = caja(0, 0, w, h, 3.5);
        pieza(g, forma, claro(color, 0.22), oscuro(color, 0.3), 0);
        Graphics2D dentro = (Graphics2D) g.create();
        dentro.clip(forma);
        plano(dentro, caja(0, 0, w, Math.min(4, h * 0.25), 0), new Color(255, 255, 255, 70));
        plano(dentro, caja(0, h - Math.min(4, h * 0.25), w, Math.min(4, h * 0.25), 0), alfa(TINTA, 0.3));
        for (int i = 1; i < nx; i++) {
            junta(dentro, mundo, w * i / nx, 0, w * i / nx, h);
        }
        for (int j = 1; j < ny; j++) {
            junta(dentro, mundo, 0, h * j / ny, w, h * j / ny);
        }
        adornoSolido(dentro, mundo, w, h, nx, ny);
        dentro.dispose();
        double remache = Math.max(1.5, Math.min(2.6, corta * 0.1));
        double borde = Math.min(6, corta * 0.3);
        for (int i = 0; i <= nx; i++) {
            for (int j = 0; j <= ny; j++) {
                double rx = Math.max(borde, Math.min(w - borde, w * i / nx + (i == 0 ? borde : i == nx ? -borde : 0)));
                double ry = Math.max(borde, Math.min(h - borde, h * j / ny + (j == 0 ? borde : j == ny ? -borde : 0)));
                plano(g, circulo(rx, ry, remache), oscuro(color, 0.6));
                plano(g, circulo(rx - remache * 0.25, ry - remache * 0.3, remache * 0.6), claro(color, 0.6));
            }
        }
        trazo(g, forma, TINTA, 2.4);
    }

    private static void junta(Graphics2D g, Mundo mundo, double x1, double y1, double x2, double y2) {
        trazo(g, linea(x1 + 1, y1 + 1, x2 + 1, y2 + 1), new Color(255, 255, 255, 60), 1.2);
        trazo(g, linea(x1, y1, x2, y2), alfa(TINTA, 0.6), 1.4);
        if (mundo == Mundo.VOLCAN) {
            trazo(g, linea(x1, y1, x2, y2), new Color(255, 130, 40), 1.1);
        }
    }

    private static void adornoSolido(Graphics2D g, Mundo mundo, double w, double h, int nx, int ny) {
        switch (mundo) {
            case PLAYA -> {
                for (int i = 0; i < 3; i++) {
                    double y = h * (i + 1) / 4;
                    trazo(g, linea(0, y, w * 0.4, y + 1, w, y - 1), new Color(110, 66, 36, 90), 1);
                }
            }
            case BOSQUE -> {
                int n = (int) Math.max(3, w / 7);
                double[] musgo = new double[2 * n + 4];
                musgo[0] = -2;
                musgo[1] = -3;
                for (int i = 0; i < n; i++) {
                    musgo[2 * i + 2] = (w + 4) * i / (n - 1) - 2;
                    musgo[2 * i + 3] = Math.min(h * 0.5, 3 + 4 * azar(i * 3 + (int) w));
                }
                musgo[2 * n + 2] = w + 2;
                musgo[2 * n + 3] = -3;
                plano(g, mancha(musgo), new Color(112, 196, 80));
            }
            case CIUDAD -> {
                for (int i = 0; i < nx; i++) {
                    for (int j = 0; j < ny; j++) {
                        double x0 = w * i / nx;
                        double y0 = h * j / ny;
                        Path2D aspa = linea(x0, y0, x0 + w / nx, y0 + h / ny);
                        aspa.append(linea(x0, y0 + h / ny, x0 + w / nx, y0), false);
                        trazo(g, aspa, alfa(TINTA, 0.28), 1.6);
                    }
                }
            }
            case VOLCAN -> {
                for (int i = 0; i < nx * ny * 2; i++) {
                    plano(g, circulo(w * azar(i * 5 + 1), h * azar(i * 5 + 2), 1 + azar(i)), alfa(TINTA, 0.3));
                }
            }
            case GLACIAR -> plano(g, mancha(-2, -3, w * 0.25, 4, w * 0.5, 2.4, w * 0.75, 4.4, w + 2, -3),
                    new Color(244, 252, 255));
            case ESPACIO -> {
                for (int i = 0; i < nx; i++) {
                    for (int j = 0; j < ny; j++) {
                        plano(g, circulo(w * (i + 0.5) / nx, h * (j + 0.5) / ny, Math.min(2.4, h * 0.12)),
                                new Color(110, 240, 255));
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------ frágil

    private static Color colorFragil(Mundo mundo) {
        return switch (mundo) {
            case PLAYA -> new Color(250, 214, 140);
            case BOSQUE -> new Color(220, 164, 98);
            case CIUDAD -> new Color(160, 226, 255, 200);
            case VOLCAN -> new Color(176, 84, 60);
            case GLACIAR -> new Color(206, 242, 255, 215);
            case ESPACIO -> new Color(196, 150, 255, 215);
        };
    }

    /** Color de las grietas: claras en lo transparente, de lava en el volcán y oscuras en lo demás. */
    private static Color colorGrieta(Mundo mundo) {
        return switch (mundo) {
            case CIUDAD, GLACIAR, ESPACIO -> new Color(255, 255, 255, 235);
            case VOLCAN -> new Color(255, 170, 50);
            default -> alfa(TINTA, 0.75);
        };
    }

    private static void fragil(Graphics2D g, Mundo mundo, double w, double h) {
        Color color = colorFragil(mundo);
        double corta = Math.min(w, h);
        double m = Math.min(5, corta * 0.3);
        Shape forma = poligono(m, 0, w - m * 1.4, 0, w - m * 0.5, m * 0.6, w, m * 1.2, w, h - m, w - m, h, m * 1.5, h,
                m * 0.6, h - m * 0.5, 0, h - m * 1.3, 0, m);
        pieza(g, forma, claro(color, 0.3), oscuro(color, 0.16), 0);
        Graphics2D dentro = (Graphics2D) g.create();
        dentro.clip(forma);
        adornoFragil(dentro, mundo, w, h);
        Color grieta = colorGrieta(mundo);
        int nx = tramos(w, corta);
        int ny = tramos(h, corta);
        for (int i = 0; i < nx * ny; i++) {
            double x0 = w * (i % nx) / nx;
            double y0 = h * (i / nx) / ny;
            double cw = w / nx;
            double ch = h / ny;
            double xm = x0 + cw * (0.35 + 0.3 * azar(i * 7 + 1));
            double ym = y0 + ch * (0.4 + 0.2 * azar(i * 7 + 2));
            Path2D raja = linea(x0 + cw * (0.2 + 0.2 * azar(i * 7 + 3)), y0, xm - cw * 0.08, y0 + ch * 0.3, xm, ym,
                    xm + cw * 0.14, y0 + ch * 0.72, x0 + cw * (0.5 + 0.2 * azar(i * 7 + 4)), y0 + ch);
            raja.append(linea(xm, ym, xm + cw * 0.22, ym - ch * 0.12, x0 + cw * 0.92, ym + ch * 0.05), false);
            trazo(dentro, raja, grieta, 1.3);
        }
        dentro.dispose();
        trazo(g, forma, TINTA, 1.7);
    }

    private static void adornoFragil(Graphics2D g, Mundo mundo, double w, double h) {
        switch (mundo) {
            case PLAYA -> {
                for (int i = 0; i < w * h / 40; i++) {
                    plano(g, circulo(w * azar(i * 3 + 5), h * azar(i * 3 + 6), 0.8), new Color(190, 140, 80, 150));
                }
            }
            case BOSQUE -> {
                for (int i = 1; i < 3; i++) {
                    trazo(g, linea(0, h * i / 3, w, h * i / 3), new Color(140, 90, 50, 150), 1.2);
                }
            }
            case VOLCAN -> plano(g, caja(0, h * 0.55, w, h * 0.45, 0), new Color(255, 110, 40, 70));
            case CIUDAD, GLACIAR, ESPACIO -> {
                for (double x = -h; x < w; x += Math.max(14, h * 1.3)) {
                    plano(g, poligono(x, h, x + h, 0, x + h + 5, 0, x + 5, h), new Color(255, 255, 255, 90));
                }
            }
        }
    }
}
