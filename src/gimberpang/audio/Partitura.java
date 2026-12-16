package gimberpang.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Una música: un tempo, una escala y varias voces que suenan a la vez, cada
 * una escrita como una {@link Frase}. Sabe convertirse en sonido.
 *
 * <p>Todas van en compás de 4 por 4 y el paso es la semicorchea: 16 pasos por
 * compás. Al añadir una voz se comprueba que está bien escrita, así que una
 * partitura que se llega a crear cuadra.</p>
 */
final class Partitura {

    /** Pasos (semicorcheas) de un compás. */
    static final int PASOS_POR_COMPAS = 16;

    /** Nivel del punto más fuerte de la música ya hecha sonido. */
    private static final double NIVEL = 0.8;

    /**
     * Una voz de la música.
     *
     * @param onda    forma de onda ({@link Onda#RUIDO} es la batería)
     * @param toque   manera de tocar las notas
     * @param volumen volumen, de 0 a 1
     * @param eco     cantidad de eco, de 0 a 1
     * @param texto   lo que toca, con la notación de {@link Frase}
     */
    record Voz(Onda onda, Toque toque, double volumen, double eco, String texto) {
    }

    /** Negras por minuto. */
    final int tempo;
    /** Las voces, en el orden en que se añadieron. */
    final List<Voz> voces = new ArrayList<>();
    /** Pasos que dura la música (los mismos en todas las voces). */
    int pasos;

    private final Set<String> escala;

    /**
     * Crea una partitura sin voces.
     *
     * @param tempo  negras por minuto
     * @param escala nombres de las notas que se pueden usar, separados por espacios
     */
    Partitura(int tempo, String escala) {
        this.tempo = tempo;
        this.escala = Set.of(escala.split(" "));
    }

    /**
     * Añade una voz, después de comprobar que sus compases están completos,
     * que dura lo mismo que las demás y que sus notas son de la escala.
     *
     * @param onda    forma de onda ({@link Onda#RUIDO} es la batería)
     * @param toque   manera de tocar las notas
     * @param volumen volumen, de 0 a 1
     * @param eco     cantidad de eco, de 0 a 1
     * @param texto   lo que toca, con la notación de {@link Frase}
     * @return esta partitura
     */
    Partitura voz(Onda onda, Toque toque, double volumen, double eco, String texto) {
        Frase frase = new Frase(texto);
        int numero = voces.size() + 1;
        for (int i = 0; i < frase.compases.size(); i++) {
            if (frase.compases.get(i) != PASOS_POR_COMPAS) {
                throw new IllegalArgumentException("Voz " + numero + ": el compás " + (i + 1)
                        + " tiene " + frase.compases.get(i) + " pasos");
            }
        }
        if (frase.pasos != frase.compases.size() * PASOS_POR_COMPAS) {
            throw new IllegalArgumentException("Voz " + numero + ": el último compás no está cerrado");
        }
        if (!voces.isEmpty() && frase.pasos != pasos) {
            throw new IllegalArgumentException("Voz " + numero + ": dura " + frase.pasos
                    + " pasos y las demás " + pasos);
        }
        for (Frase.Evento evento : frase.eventos) {
            for (String nota : evento.notas()) {
                if (onda != Onda.RUIDO && !escala.contains(Frase.nombre(nota))) {
                    throw new IllegalArgumentException("Voz " + numero + ": la nota " + nota
                            + " no es de la escala");
                }
            }
        }
        pasos = frase.pasos;
        voces.add(new Voz(onda, toque, volumen, eco, texto));
        return this;
    }

    /**
     * Segundos que dura la música.
     *
     * @return la duración de una vuelta entera
     */
    double segundos() {
        return pasos * 15.0 / tempo;
    }

    /**
     * Convierte la partitura en sonido, preparado para repetirse en bucle.
     *
     * @return las muestras de una vuelta entera
     */
    float[] renderizar() {
        double paso = 15.0 / tempo;
        Pista mezcla = new Pista(segundos()).enBucle();
        for (Voz voz : voces) {
            mezcla.sumar(new Pista(segundos()).enBucle()
                    .frase(voz.toque(), voz.onda(), 0, paso, voz.texto(), voz.volumen())
                    .eco(3 * paso, voz.eco()));
        }
        return mezcla.nivel(NIVEL).muestras;
    }
}
