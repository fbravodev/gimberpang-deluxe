package gimberpang.arte;

import static gimberpang.arte.Pincel.BLANCO;
import static gimberpang.arte.Pincel.TINTA;
import static gimberpang.arte.Pincel.alfa;
import static gimberpang.arte.Pincel.azar;
import static gimberpang.arte.Pincel.caja;
import static gimberpang.arte.Pincel.ciclo;
import static gimberpang.arte.Pincel.circulo;
import static gimberpang.arte.Pincel.claro;
import static gimberpang.arte.Pincel.copia;
import static gimberpang.arte.Pincel.curva;
import static gimberpang.arte.Pincel.estrella;
import static gimberpang.arte.Pincel.limitar;
import static gimberpang.arte.Pincel.linea;
import static gimberpang.arte.Pincel.mancha;
import static gimberpang.arte.Pincel.opacidad;
import static gimberpang.arte.Pincel.oscuro;
import static gimberpang.arte.Pincel.ovalo;
import static gimberpang.arte.Pincel.pieza;
import static gimberpang.arte.Pincel.plano;
import static gimberpang.arte.Pincel.poligono;
import static gimberpang.arte.Pincel.redondo;
import static gimberpang.arte.Pincel.trazo;

import gimberpang.arte.Lienzos.Sello;
import gimberpang.comun.TipoEsfera;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/**
 * Las esferas. Cada una se compone de dos sellos: la capa que gira (el
 * color y lo que lleva pintado en la superficie, con sus grietas) y la capa
 * fija (la luz, el brillo, el contorno y, en algunas, la cara o la corona).
 * Encima van los detalles vivos: chispas, destellos y llamas.
 */
final class Esferas {

    /** Radios para los que se dibujan los sellos; los demás se escalan del más cercano. */
    private static final double[] CLASES = {12, 20, 32, 48, 80};
    /** Número de grietas según el nivel de daño (de 0 a 3). */
    private static final int[] GRIETAS = {0, 1, 3, 5};
    private static final float[] DOS = {0f, 1f};

    private Esferas() {
    }

    /**
     * Color principal de un tipo de esfera.
     *
     * @param tipo tipo de esfera
     * @return el color
     */
    static Color color(TipoEsfera tipo) {
        return switch (tipo) {
            case NORMAL -> new Color(240, 62, 74);
            case GOMA -> new Color(255, 112, 196);
            case ACERO -> new Color(152, 164, 184);
            case HIDRA -> new Color(92, 204, 96);
            case BOMBA -> new Color(64, 66, 88);
            case HIELO -> new Color(132, 214, 255);
            case FANTASMA -> new Color(196, 174, 255);
            case COMETA -> new Color(255, 146, 44);
            case DORADA -> new Color(255, 206, 58);
            case REINA -> new Color(168, 66, 214);
        };
    }

    /**
     * Dibuja una esfera.
     *
     * @param g     dónde se dibuja
     * @param tipo  tipo de esfera
     * @param cx    centro en x
     * @param cy    centro en y
     * @param radio radio en píxeles
     * @param giro  ángulo de giro en radianes
     * @param dano  0.0 intacta; hasta 1.0, cada vez más agrietada
     * @param alfa  opacidad de 0.0 a 1.0
     */
    static void dibujar(Graphics2D g, TipoEsfera tipo, double cx, double cy, double radio, double giro,
                        double dano, double alfa) {
        Graphics2D c = copia(g);
        opacidad(c, alfa);
        int clase = clase(radio);
        double r = CLASES[clase];
        double k = radio / r;
        int nivel = (int) Math.ceil(limitar(dano, 0, 1) * 3);
        double lado = 2 * r * margen(tipo) + 6;
        if (tipo == TipoEsfera.COMETA) {
            Sello llamas = Lienzos.sello(Lienzos.clave(Lienzos.ESFERAS, tipo.ordinal(), clase, 2), lado, lado, false,
                    p -> llamas(p, r));
            double vivo = k * (1 + 0.06 * Math.sin(Reloj.t * 23));
            Lienzos.estampar(c, llamas, cx, cy, giro - Reloj.t * 2.2, vivo, vivo);
        }
        Sello gira = Lienzos.sello(Lienzos.clave(Lienzos.ESFERAS, tipo.ordinal(), clase * 4 + nivel, 0), lado, lado,
                false, p -> giratoria(p, tipo, r, nivel));
        Sello fija = Lienzos.sello(Lienzos.clave(Lienzos.ESFERAS, tipo.ordinal(), clase, 1), lado, lado, false,
                p -> fija(p, tipo, r));
        Lienzos.estampar(c, gira, cx, cy, giro, k, k);
        Lienzos.estampar(c, fija, cx, cy, k);
        viva(c, tipo, cx, cy, radio, giro);
        c.dispose();
    }

    private static int clase(double radio) {
        int mejor = 0;
        for (int i = 1; i < CLASES.length; i++) {
            if (Math.abs(Math.log(radio / CLASES[i])) < Math.abs(Math.log(radio / CLASES[mejor]))) {
                mejor = i;
            }
        }
        return mejor;
    }

    /** Cuánto sitio necesita el dibujo alrededor de la esfera, en radios. */
    private static double margen(TipoEsfera tipo) {
        return switch (tipo) {
            case BOMBA, COMETA -> 1.55;
            case FANTASMA -> 1.3;
            case REINA -> 1.7;
            default -> 1.0;
        };
    }

    private static double contorno(double r) {
        return r <= 12 ? 1.8 : r >= 80 ? 3.2 : 2.3;
    }

    // ------------------------------------------------------------ capa que gira

    private static void giratoria(Graphics2D g, TipoEsfera tipo, double r, int nivel) {
        switch (tipo) {
            case NORMAL -> giraNormal(g, r);
            case GOMA -> giraGoma(g, r);
            case ACERO -> giraAcero(g, r);
            case HIDRA -> giraHidra(g, r);
            case BOMBA -> giraBomba(g, r);
            case HIELO -> giraHielo(g, r);
            case FANTASMA -> giraFantasma(g, r);
            case COMETA -> giraCometa(g, r);
            case DORADA -> giraDorada(g, r);
            case REINA -> giraReina(g, r);
        }
        grietas(g, r, nivel);
    }

    /** Pinta el disco de la esfera y deja recortado el lienzo a su interior. */
    private static void disco(Graphics2D g, double r, Color centro, Color borde) {
        redondo(g, circulo(0, 0, r), 0, 0, r, DOS, new Color[] {centro, borde});
        g.clip(circulo(0, 0, r));
    }

    private static void giraNormal(Graphics2D g, double r) {
        disco(g, r, new Color(255, 104, 98), new Color(228, 44, 66));
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2 / 3;
            Path2D aspa = new Path2D.Double();
            aspa.moveTo(0, 0);
            aspa.quadTo(Math.cos(a - 0.9) * r * 0.6, Math.sin(a - 0.9) * r * 0.6, Math.cos(a) * r * 1.1,
                    Math.sin(a) * r * 1.1);
            aspa.lineTo(Math.cos(a + 0.75) * r * 1.1, Math.sin(a + 0.75) * r * 1.1);
            aspa.quadTo(Math.cos(a - 0.1) * r * 0.55, Math.sin(a - 0.1) * r * 0.55, 0, 0);
            plano(g, aspa, new Color(196, 26, 58, 215));
        }
        plano(g, circulo(0, 0, r * 0.16), new Color(255, 214, 190));
    }

    private static void giraGoma(Graphics2D g, double r) {
        disco(g, r, new Color(255, 140, 212), new Color(240, 78, 172));
        Path2D banda = new Path2D.Double();
        banda.moveTo(-r * 1.05, -r * 0.42);
        banda.curveTo(-r * 0.3, -r * 0.82, r * 0.3, r * 0.02, r * 1.05, -r * 0.4);
        banda.lineTo(r * 1.05, r * 0.3);
        banda.curveTo(r * 0.3, r * 0.74, -r * 0.3, -r * 0.08, -r * 1.05, r * 0.28);
        banda.closePath();
        plano(g, banda, new Color(255, 232, 120));
        trazo(g, banda, new Color(255, 250, 220), Math.max(1.2, r * 0.07));
        trazo(g, curva(-r * 1.05, -r * 0.07, -r * 0.3, -r * 0.42, r * 0.3, r * 0.34, r * 1.05, -r * 0.05),
                new Color(255, 120, 60), Math.max(1.4, r * 0.1));
    }

    private static void giraAcero(Graphics2D g, double r) {
        disco(g, r, new Color(188, 198, 214), new Color(118, 128, 150));
        trazo(g, circulo(0, 0, r * 0.52), new Color(236, 242, 250, 90), Math.max(1, r * 0.05));
        for (int i = 0; i < 2; i++) {
            double a = i * Math.PI / 2 + 0.4;
            double x = Math.cos(a) * r;
            double y = Math.sin(a) * r;
            trazo(g, linea(-x + 0.8, -y + 0.8, x + 0.8, y + 0.8), new Color(240, 245, 252, 130), Math.max(1, r * 0.04));
            trazo(g, linea(-x, -y, x, y), new Color(60, 66, 88, 200), Math.max(1, r * 0.04));
        }
        int remaches = r >= 20 ? 8 : 4;
        double tam = Math.max(1.5, r * 0.085);
        for (int i = 0; i < remaches; i++) {
            double a = i * Math.PI * 2 / remaches + 0.4 + Math.PI / remaches;
            double x = Math.cos(a) * r * 0.72;
            double y = Math.sin(a) * r * 0.72;
            plano(g, circulo(x, y, tam), new Color(70, 76, 98));
            plano(g, circulo(x - tam * 0.25, y - tam * 0.25, tam * 0.6), new Color(226, 232, 242));
        }
        plano(g, circulo(0, 0, r * 0.2), new Color(70, 76, 98));
        plano(g, circulo(0, 0, r * 0.14), new Color(206, 214, 228));
    }

    private static void giraHidra(Graphics2D g, double r) {
        disco(g, r, new Color(150, 232, 120), new Color(58, 176, 84));
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2 / 3 + Math.PI / 6;
            trazo(g, linea(0, 0, Math.cos(a) * r, Math.sin(a) * r), new Color(214, 255, 190, 170),
                    Math.max(1, r * 0.05));
        }
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2 / 3 - Math.PI / 2;
            double x = Math.cos(a) * r * 0.5;
            double y = Math.sin(a) * r * 0.5;
            plano(g, circulo(x, y, r * 0.3), new Color(196, 255, 170));
            plano(g, circulo(x, y, r * 0.23), new Color(26, 112, 70));
            plano(g, circulo(x - r * 0.07, y - r * 0.07, r * 0.08), new Color(226, 255, 200));
        }
    }

    private static void giraBomba(Graphics2D g, double r) {
        double grosor = Math.max(2, r * 0.1);
        Path2D mecha = curva(0, -r * 1.08, r * 0.02, -r * 1.3, r * 0.22, -r * 1.42, r * 0.42, -r * 1.36);
        trazo(g, mecha, TINTA, grosor + 2);
        trazo(g, mecha, new Color(214, 168, 108), grosor);
        pieza(g, caja(-r * 0.24, -r * 1.14, r * 0.48, r * 0.26, r * 0.07), new Color(196, 202, 222),
                new Color(108, 112, 140), contorno(r) * 0.8);
        disco(g, r, new Color(84, 88, 116), new Color(30, 30, 46));
        trazo(g, new Arc2D.Double(-r * 0.7, -r * 0.7, r * 1.4, r * 1.4, 200, 140, Arc2D.OPEN),
                new Color(255, 96, 70, 150), Math.max(1.2, r * 0.07));
    }

    private static void giraHielo(Graphics2D g, double r) {
        disco(g, r, new Color(214, 246, 255), new Color(104, 196, 250));
        Color[] tonos = {new Color(214, 244, 255), new Color(126, 208, 250), new Color(176, 230, 255),
            new Color(92, 180, 242), new Color(198, 238, 255), new Color(142, 216, 252)};
        double[] hx = new double[6];
        double[] hy = new double[6];
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + 0.26;
            hx[i] = Math.cos(a) * r * 0.5;
            hy[i] = Math.sin(a) * r * 0.5;
        }
        for (int i = 0; i < 6; i++) {
            int j = (i + 1) % 6;
            plano(g, poligono(hx[i], hy[i], hx[i] * 2.3, hy[i] * 2.3, hx[j] * 2.3, hy[j] * 2.3, hx[j], hy[j]),
                    tonos[i]);
            plano(g, poligono(0, 0, hx[i], hy[i], hx[j], hy[j]), tonos[(i + 3) % 6]);
        }
        for (int i = 0; i < 6; i++) {
            int j = (i + 1) % 6;
            trazo(g, linea(0, 0, hx[i], hy[i], hx[i] * 2.3, hy[i] * 2.3), new Color(255, 255, 255, 200),
                    Math.max(0.8, r * 0.03));
            trazo(g, linea(hx[i], hy[i], hx[j], hy[j]), new Color(255, 255, 255, 220), Math.max(0.8, r * 0.035));
        }
    }

    private static void giraFantasma(Graphics2D g, double r) {
        redondo(g, circulo(0, 0, r * 1.28), 0, 0, r * 1.28, new float[] {0f, 0.76f, 1f},
                new Color[] {new Color(206, 186, 255, 150), new Color(206, 186, 255, 110), new Color(206, 186, 255, 0)});
        redondo(g, circulo(0, 0, r), 0, 0, r, DOS, new Color[] {new Color(244, 238, 255, 235),
            new Color(168, 140, 244, 215)});
        g.clip(circulo(0, 0, r));
        double[] espiral = new double[26];
        for (int i = 0; i < 13; i++) {
            double a = i * 0.72;
            double d = r * (0.12 + i * 0.062);
            espiral[2 * i] = Math.cos(a) * d;
            espiral[2 * i + 1] = Math.sin(a) * d;
        }
        trazo(g, curva(espiral), new Color(255, 255, 255, 120), Math.max(1.2, r * 0.09));
    }

    private static void giraCometa(Graphics2D g, double r) {
        redondo(g, circulo(0, 0, r), 0, 0, r, new float[] {0f, 0.55f, 1f},
                new Color[] {new Color(255, 250, 176), new Color(255, 170, 48), new Color(226, 62, 30)});
        g.clip(circulo(0, 0, r));
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 + 0.5;
            double x = Math.cos(a) * r * 0.62;
            double y = Math.sin(a) * r * 0.62;
            double u = r * (0.2 + 0.08 * azar(i));
            plano(g, mancha(x - u, y - u * 0.6, x + u * 0.2, y - u, x + u, y - u * 0.1, x + u * 0.5, y + u, x - u * 0.7,
                    y + u * 0.7), new Color(120, 30, 30, 170));
            plano(g, circulo(x + u * 0.1, y + u * 0.1, u * 0.3), new Color(255, 200, 80, 190));
        }
    }

    /** Corona de llamas del cometa: va en un sello aparte, detrás de la esfera. */
    private static void llamas(Graphics2D g, double r) {
        for (int capa = 0; capa < 2; capa++) {
            double largo = capa == 0 ? 1.5 : 1.24;
            Color[] tonos = capa == 0
                    ? new Color[] {new Color(255, 214, 64), new Color(255, 120, 30), new Color(232, 50, 30, 210)}
                    : new Color[] {new Color(255, 255, 200), new Color(255, 232, 96), new Color(255, 160, 40)};
            for (int i = 0; i < 9; i++) {
                double a = i * Math.PI * 2 / 9 + capa * 0.35;
                Path2D lengua = new Path2D.Double();
                lengua.moveTo(Math.cos(a - 0.36) * r * 0.9, Math.sin(a - 0.36) * r * 0.9);
                lengua.quadTo(Math.cos(a - 0.05) * r * 1.2, Math.sin(a - 0.05) * r * 1.2, Math.cos(a + 0.5) * r * largo,
                        Math.sin(a + 0.5) * r * largo);
                lengua.quadTo(Math.cos(a + 0.4) * r * 1.08, Math.sin(a + 0.4) * r * 1.08, Math.cos(a + 0.36) * r * 0.9,
                        Math.sin(a + 0.36) * r * 0.9);
                lengua.closePath();
                redondo(g, lengua, 0, 0, r * largo, new float[] {0.6f, 0.8f, 1f}, tonos);
                if (capa == 0) {
                    trazo(g, lengua, new Color(150, 30, 24, 170), Math.max(1, r * 0.04));
                }
            }
        }
    }

    private static void giraDorada(Graphics2D g, double r) {
        disco(g, r, new Color(255, 236, 120), new Color(240, 164, 30));
        trazo(g, circulo(0, 0, r * 0.8), new Color(196, 112, 16, 200), Math.max(1.2, r * 0.07));
        trazo(g, circulo(0, 0, r * 0.72), new Color(255, 250, 200, 170), Math.max(0.8, r * 0.035));
        Path2D sol = estrella(0, 0, r * 0.56, r * 0.25, 5, 0);
        plano(g, sol, new Color(255, 250, 196));
        trazo(g, sol, new Color(190, 104, 12), Math.max(1.1, r * 0.05));
    }

    private static void giraReina(Graphics2D g, double r) {
        disco(g, r, new Color(204, 96, 236), new Color(124, 40, 176));
        for (int i = 0; i < 8; i += 2) {
            double a = i * Math.PI / 4;
            plano(g, poligono(0, 0, Math.cos(a) * r * 1.2, Math.sin(a) * r * 1.2, Math.cos(a + Math.PI / 4) * r * 1.2,
                    Math.sin(a + Math.PI / 4) * r * 1.2), new Color(70, 10, 120, 70));
        }
        trazo(g, circulo(0, 0, r * 0.76), new Color(90, 20, 140, 150), Math.max(1.5, r * 0.2));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            double x = Math.cos(a) * r * 0.76;
            double y = Math.sin(a) * r * 0.76;
            double u = Math.max(1.8, r * 0.085);
            Color gema = i % 2 == 0 ? new Color(255, 214, 80) : new Color(255, 120, 196);
            plano(g, poligono(x, y - u * 1.3, x + u, y, x, y + u * 1.3, x - u, y), gema);
            plano(g, poligono(x, y - u * 1.3, x + u, y, x, y), claro(gema, 0.55));
        }
    }

    /** Grietas: salen del centro hacia el borde; con más daño, más grietas y más largas. */
    private static void grietas(Graphics2D g, double r, int nivel) {
        g.clip(circulo(0, 0, r));
        double grosor = Math.max(1.1, r * 0.045);
        for (int i = 0; i < GRIETAS[nivel]; i++) {
            double a = azar(i * 7 + 1) * Math.PI * 2;
            int tramos = 4 + nivel;
            double[] xy = new double[tramos * 2 + 2];
            for (int j = 0; j <= tramos; j++) {
                double d = r * (0.12 + 0.95 * j / tramos);
                double desvio = (azar(i * 31 + j * 5) - 0.5) * 0.5;
                xy[2 * j] = Math.cos(a + desvio) * d;
                xy[2 * j + 1] = Math.sin(a + desvio) * d;
            }
            g.translate(grosor * 0.7, grosor * 0.7);
            trazo(g, linea(xy), new Color(255, 255, 255, 130), grosor * 0.8);
            g.translate(-grosor * 0.7, -grosor * 0.7);
            trazo(g, linea(xy), alfa(TINTA, 0.9), grosor);
            double rama = a + (azar(i * 13 + 3) > 0.5 ? 0.9 : -0.9);
            trazo(g, linea(xy[4], xy[5], xy[4] + Math.cos(rama) * r * 0.3, xy[5] + Math.sin(rama) * r * 0.3),
                    alfa(TINTA, 0.9), grosor * 0.8);
        }
    }

    // ------------------------------------------------------------ capa fija

    private static void fija(Graphics2D g, TipoEsfera tipo, double r) {
        Color color = color(tipo);
        switch (tipo) {
            case NORMAL, HIDRA -> luz(g, r, 1, oscuro(color, 0.72));
            case GOMA -> {
                luz(g, r, 0.9, oscuro(color, 0.72));
                trazo(g, new Arc2D.Double(-r * 0.78, -r * 0.78, r * 1.56, r * 1.56, 100, 70, Arc2D.OPEN),
                        new Color(255, 255, 255, 150), r * 0.1);
            }
            case ACERO, DORADA -> {
                Graphics2D dentro = (Graphics2D) g.create();
                dentro.clip(circulo(0, 0, r));
                plano(dentro, caja(-r, -r * 0.34, r * 2, r * 0.3, 0), new Color(255, 255, 255, 60));
                plano(dentro, caja(-r, r * 0.12, r * 2, r * 0.1, 0), new Color(255, 255, 255, 36));
                dentro.dispose();
                luz(g, r, 1.1, oscuro(color, tipo == TipoEsfera.ACERO ? 0.8 : 0.66));
            }
            case BOMBA -> {
                luz(g, r, 0.8, new Color(14, 12, 24));
                trazo(g, new Arc2D.Double(-r + 2.2, -r + 2.2, r * 2 - 4.4, r * 2 - 4.4, 95, 110, Arc2D.OPEN),
                        new Color(170, 184, 240, 120), Math.max(1, r * 0.05));
            }
            case HIELO -> {
                luz(g, r, 0.8, new Color(30, 84, 160));
                plano(g, estrella(r * 0.36, -r * 0.4, r * 0.3, r * 0.07, 4, 0), new Color(255, 255, 255, 235));
            }
            case FANTASMA -> {
                luz(g, r, 0.45, new Color(104, 78, 190));
                Color hueco = new Color(52, 30, 104);
                plano(g, ovalo(-r * 0.32, -r * 0.14, r * 0.16, r * 0.25), hueco);
                plano(g, ovalo(r * 0.32, -r * 0.14, r * 0.16, r * 0.25), hueco);
                plano(g, ovalo(0, r * 0.4, r * 0.13, r * 0.18), hueco);
                plano(g, circulo(-r * 0.27, -r * 0.24, r * 0.06), BLANCO);
                plano(g, circulo(r * 0.37, -r * 0.24, r * 0.06), BLANCO);
            }
            case COMETA -> luz(g, r, 0.55, new Color(120, 28, 20));
            case REINA -> {
                luz(g, r, 1, oscuro(color, 0.78));
                caraReina(g, r);
                corona(g, r);
            }
        }
    }

    /** La luz común: sombreado, brillo arriba a la izquierda, reflejo abajo y contorno. */
    private static void luz(Graphics2D g, double r, double fuerza, Color borde) {
        redondo(g, circulo(0, 0, r), -r * 0.35, -r * 0.4, r * 1.6, new float[] {0f, 0.34f, 0.6f, 1f},
                new Color[] {new Color(255, 255, 255, (int) (84 * fuerza)), new Color(255, 255, 255, 0),
                    new Color(20, 0, 40, 0), new Color(20, 0, 40, (int) (126 * fuerza))});
        trazo(g, new Arc2D.Double(-r * 0.84, -r * 0.84, r * 1.68, r * 1.68, 290, 50, Arc2D.OPEN),
                new Color(255, 255, 255, 34), r * 0.07);
        Graphics2D brillo = (Graphics2D) g.create();
        brillo.rotate(-0.66);
        pieza(brillo, ovalo(-r * 0.04, -r * 0.62, r * 0.36, r * 0.19), new Color(255, 255, 255, 236),
                new Color(255, 255, 255, 96), 0);
        brillo.dispose();
        plano(g, circulo(-r * 0.68, -r * 0.06, r * 0.07), new Color(255, 255, 255, 190));
        trazo(g, circulo(0, 0, r), borde, contorno(r));
    }

    private static void caraReina(Graphics2D g, double r) {
        double grosor = contorno(r) * 0.8;
        for (int lado = -1; lado <= 1; lado += 2) {
            pieza(g, ovalo(lado * r * 0.34, r * 0.02, r * 0.21, r * 0.23), BLANCO, new Color(226, 214, 240), grosor);
            plano(g, circulo(lado * r * 0.29, r * 0.08, r * 0.1), TINTA);
            plano(g, circulo(lado * r * 0.29 - r * 0.03, r * 0.04, r * 0.035), BLANCO);
            plano(g, poligono(lado * r * 0.68, -r * 0.42, lado * r * 0.08, -r * 0.12, lado * r * 0.1, r * 0.06,
                    lado * r * 0.66, -r * 0.2), TINTA);
        }
        Path2D boca = new Path2D.Double();
        boca.moveTo(-r * 0.3, r * 0.6);
        boca.quadTo(0, r * 0.36, r * 0.3, r * 0.6);
        trazo(g, boca, TINTA, Math.max(1.6, r * 0.09));
        plano(g, poligono(-r * 0.2, r * 0.52, -r * 0.08, r * 0.46, -r * 0.12, r * 0.64), BLANCO);
        plano(g, poligono(r * 0.2, r * 0.52, r * 0.08, r * 0.46, r * 0.12, r * 0.64), BLANCO);
    }

    private static void corona(Graphics2D g, double r) {
        double grosor = contorno(r);
        Path2D oro = new Path2D.Double();
        oro.moveTo(-r * 0.54, -r * 0.76);
        oro.lineTo(-r * 0.68, -r * 1.34);
        oro.lineTo(-r * 0.3, -r * 1.06);
        oro.lineTo(0, -r * 1.5);
        oro.lineTo(r * 0.3, -r * 1.06);
        oro.lineTo(r * 0.68, -r * 1.34);
        oro.lineTo(r * 0.54, -r * 0.76);
        oro.quadTo(0, -r * 0.6, -r * 0.54, -r * 0.76);
        oro.closePath();
        pieza(g, oro, new Color(255, 240, 130), new Color(240, 150, 24), grosor);
        Path2D cinta = new Path2D.Double();
        cinta.moveTo(-r * 0.56, -r * 0.9);
        cinta.quadTo(0, -r * 0.74, r * 0.56, -r * 0.9);
        trazo(g, cinta, new Color(190, 100, 10), Math.max(1, r * 0.04));
        double bola = Math.max(1.8, r * 0.09);
        pieza(g, circulo(-r * 0.68, -r * 1.36, bola), new Color(120, 220, 255), new Color(40, 130, 230), grosor * 0.7);
        pieza(g, circulo(r * 0.68, -r * 1.36, bola), new Color(120, 220, 255), new Color(40, 130, 230), grosor * 0.7);
        pieza(g, circulo(0, -r * 1.52, bola * 1.15), new Color(255, 150, 170), new Color(226, 40, 80), grosor * 0.7);
        pieza(g, poligono(0, -r * 1.0, r * 0.1, -r * 0.86, 0, -r * 0.72, -r * 0.1, -r * 0.86), new Color(255, 130, 160),
                new Color(214, 30, 80), grosor * 0.6);
    }

    // ------------------------------------------------------------ detalles vivos

    private static void viva(Graphics2D g, TipoEsfera tipo, double cx, double cy, double radio, double giro) {
        double t = Reloj.t;
        switch (tipo) {
            case BOMBA -> {
                double a = giro + Math.atan2(-1.36, 0.42);
                double x = cx + Math.cos(a) * radio * 1.43;
                double y = cy + Math.sin(a) * radio * 1.43;
                double vivo = 0.75 + 0.25 * Math.sin(t * 41) * Math.sin(t * 17);
                Interfaz.destello(g, x, y, radio * 0.6 * vivo, new Color(255, 140, 40), 0.9);
                plano(g, estrella(x, y, radio * 0.34 * vivo, radio * 0.09, 4, t * 9), new Color(255, 248, 200));
            }
            case DORADA -> {
                for (int i = 0; i < 3; i++) {
                    double fase = t * 0.9 + i / 3.0;
                    int vuelta = (int) Math.floor(fase);
                    double a = azar(vuelta * 3 + i) * Math.PI * 2;
                    double d = radio * (0.6 + 0.5 * azar(vuelta * 5 + i + 9));
                    double tam = Math.sin(ciclo(fase) * Math.PI) * radio * 0.3;
                    plano(g, estrella(cx + Math.cos(a) * d, cy + Math.sin(a) * d, tam, tam * 0.22, 4, 0), BLANCO);
                }
            }
            case HIELO -> {
                double tam = radio * 0.16 * (1 + Math.sin(t * 4.2));
                plano(g, estrella(cx - radio * 0.5, cy + radio * 0.36, tam, tam * 0.22, 4, 0),
                        new Color(255, 255, 255, 220));
            }
            default -> {
            }
        }
    }
}
