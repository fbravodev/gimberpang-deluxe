package gimberpang.juego;

import gimberpang.arte.Arte;
import gimberpang.comun.Medidas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lo que solo se ve y no cambia el juego: partículas, textos flotantes,
 * temblor de pantalla, micropausa, destello y confeti.
 */
public final class Efectos {

    private static final int MAXIMO_PARTICULAS = 500;
    private static final Color[] COLORES_CONFETI = {new Color(255, 90, 90), new Color(255, 210, 60),
        new Color(90, 220, 120), new Color(90, 170, 255), new Color(220, 120, 255)};

    /** Un punto de color que se mueve y se apaga. */
    private static final class Particula {
        double x;
        double y;
        double vx;
        double vy;
        double gravedad;
        double radio;
        double vida;
        double vidaInicial;
        Color color;
    }

    /** Un texto que sube y se apaga. */
    private static final class TextoFlotante {
        String texto;
        double x;
        double y;
        double vida;
        float tamano;
        Color color;
    }

    private final List<Particula> particulas = new ArrayList<>();
    private final List<TextoFlotante> textos = new ArrayList<>();
    private final Random azar = new Random();
    /** Fuerza del temblor de pantalla, en píxeles. */
    double temblor;
    /** Segundos que le quedan a la micropausa. */
    double micropausa;
    /** Opacidad del destello blanco de pantalla. */
    double destello;

    /** Crea los efectos vacíos. */
    public Efectos() {
    }

    /**
     * Avanza un paso.
     *
     * @param dt duración del paso en segundos
     */
    public void actualizar(double dt) {
        micropausa = Math.max(0, micropausa - dt);
        temblor = Math.max(0, temblor - 30 * dt);
        destello = Math.max(0, destello - 2.5 * dt);
        for (Particula p : particulas) {
            p.vy += p.gravedad * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vida -= dt;
        }
        particulas.removeIf(p -> p.vida <= 0);
        for (TextoFlotante f : textos) {
            f.y -= 40 * dt;
            f.vida -= dt;
        }
        textos.removeIf(f -> f.vida <= 0);
    }

    /**
     * Dibuja las partículas y los textos flotantes.
     *
     * @param g dónde se dibuja
     */
    public void dibujar(Graphics2D g) {
        for (Particula p : particulas) {
            Arte.destello(g, p.x, p.y, p.radio, p.color, p.vida / p.vidaInicial);
        }
        for (TextoFlotante f : textos) {
            Arte.texto(g, f.texto, f.x, f.y, f.tamano, f.color, Arte.CENTRO);
        }
    }

    /** Lanza confeti desde arriba por toda la pantalla. */
    public void confeti() {
        for (int i = 0; i < 140; i++) {
            Particula p = particula(azar.nextDouble() * Medidas.ANCHO, -azar.nextDouble() * 200,
                    COLORES_CONFETI[i % COLORES_CONFETI.length], 2 + azar.nextDouble() * 2);
            p.vx = (azar.nextDouble() - 0.5) * 80;
            p.vy = 80 + azar.nextDouble() * 120;
            p.radio = 3 + azar.nextDouble() * 3;
        }
    }

    /** Suelta partículas en todas direcciones desde un punto. */
    void estallido(double x, double y, Color color, int cantidad, double velocidad) {
        for (int i = 0; i < cantidad; i++) {
            double angulo = azar.nextDouble() * Math.PI * 2;
            double fuerza = velocidad * (0.3 + azar.nextDouble() * 0.7);
            Particula p = particula(x, y, color, 0.3 + azar.nextDouble() * 0.4);
            p.vx = Math.cos(angulo) * fuerza;
            p.vy = Math.sin(angulo) * fuerza;
            p.gravedad = 400;
            p.radio = 2 + azar.nextDouble() * 3;
        }
    }

    /** Añade un texto que sube y se apaga. */
    void texto(String texto, double x, double y, float tamano, Color color) {
        TextoFlotante f = new TextoFlotante();
        f.texto = texto;
        f.x = Math.max(60, Math.min(Medidas.ANCHO - 60, x));
        f.y = y;
        f.tamano = tamano;
        f.color = color;
        f.vida = 1;
        textos.add(f);
    }

    /** Hace temblar la pantalla. */
    void temblar(double fuerza) {
        temblor = Math.max(temblor, fuerza);
    }

    /** Para el juego un instante. */
    void pausar(double segundos) {
        micropausa = Math.max(micropausa, segundos);
    }

    /** Número de partículas vivas (para las pruebas). */
    int particulas() {
        return particulas.size();
    }

    private Particula particula(double x, double y, Color color, double vida) {
        Particula p = new Particula();
        p.x = x;
        p.y = y;
        p.color = color;
        p.vida = vida;
        p.vidaInicial = vida;
        if (particulas.size() < MAXIMO_PARTICULAS) {
            particulas.add(p);
        }
        return p;
    }
}
