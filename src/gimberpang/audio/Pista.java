package gimberpang.audio;

import java.util.Random;

/**
 * Un trozo de sonido que se va construyendo a base de sumarle trazos. Con
 * esto se hacen tanto los efectos como las músicas.
 *
 * <p>Los métodos devuelven la propia pista para poder encadenarlos.</p>
 */
final class Pista {

    /** Muestras de sonido por segundo. */
    static final int MUESTRAS_POR_SEGUNDO = 44100;

    /** El sonido: una muestra por posición, entre -1 y 1. */
    final float[] muestras;

    private final Random azar = new Random(1);
    private boolean bucle;

    /**
     * Crea una pista en silencio.
     *
     * @param segundos lo que dura
     */
    Pista(double segundos) {
        muestras = new float[(int) Math.round(segundos * MUESTRAS_POR_SEGUNDO)];
    }

    /**
     * Hace que la pista sea un bucle: lo que se salga por el final continúa
     * por el principio, y así el final empalma con el principio.
     *
     * @return esta pista
     */
    Pista enBucle() {
        bucle = true;
        return this;
    }

    /**
     * Suma un trazo: una onda que va de una frecuencia a otra.
     *
     * @param toque    manera de tocarlo
     * @param onda     forma de onda
     * @param inicio   segundo en el que empieza
     * @param duracion segundos que dura
     * @param desdeHz  frecuencia al empezar
     * @param hastaHz  frecuencia al acabar
     * @param volumen  volumen, de 0 a 1
     * @return esta pista
     */
    Pista trazo(Toque toque, Onda onda, double inicio, double duracion,
                double desdeHz, double hastaHz, double volumen) {
        int total = (int) (duracion * MUESTRAS_POR_SEGUNDO);
        int primera = (int) (inicio * MUESTRAS_POR_SEGUNDO);
        double ataque = Math.max(1, Math.min(toque.ataque * MUESTRAS_POR_SEGUNDO, total / 3.0));
        double soltar = Math.max(1, Math.min(toque.soltar * MUESTRAS_POR_SEGUNDO, total / 3.0));
        double caida = Math.pow(toque.fin, 1.0 / total);
        double giro = Math.pow(hastaHz / desdeHz, 1.0 / total);
        double fase = 0;
        double hz = desdeHz;
        double nivel = volumen;
        double suerte = azar.nextDouble() * 2 - 1;
        for (int i = 0; i < total; i++) {
            double avance = Math.min(hz / MUESTRAS_POR_SEGUNDO, 1);
            double borde = Math.min(1, Math.min(i / ataque, (total - 1 - i) / soltar));
            sumar(primera + i, onda.valor(fase, avance, suerte) * nivel * borde);
            fase += avance;
            if (fase >= 1) {
                fase -= 1;
                suerte = azar.nextDouble() * 2 - 1;
            }
            hz *= giro;
            nivel *= caida;
        }
        return this;
    }

    /**
     * Suma una frase escrita con la notación de {@link Frase}. Con la onda
     * {@link Onda#RUIDO} la frase es de batería.
     *
     * @param toque   manera de tocar cada nota
     * @param onda    forma de onda
     * @param inicio  segundo en el que empieza
     * @param paso    segundos que dura un paso
     * @param texto   la frase
     * @param volumen volumen, de 0 a 1
     * @return esta pista
     */
    Pista frase(Toque toque, Onda onda, double inicio, double paso, String texto, double volumen) {
        for (Frase.Evento evento : new Frase(texto).eventos) {
            double momento = inicio + evento.paso() * paso;
            String[] notas = evento.notas();
            if (onda == Onda.RUIDO) {
                percusion(notas[0], momento, volumen);
                continue;
            }
            // Una nota sola dura todos sus pasos; un acorde se toca nota a nota.
            int partes = notas.length == 1 ? 1 : evento.pasos();
            double duracion = evento.pasos() * paso / partes;
            for (int i = 0; i < partes; i++) {
                double hz = Frase.hz(notas[i % notas.length]);
                trazo(toque, onda, momento + i * duracion, duracion, hz, hz, volumen);
            }
        }
        return this;
    }

    /** Suma un golpe de batería: bombo (b), caja (c) o charles (h). */
    private void percusion(String golpe, double inicio, double volumen) {
        switch (golpe) {
            case "b" -> trazo(Toque.GOLPE, Onda.SENO, inicio, 0.14, 150, 45, volumen);
            case "c" -> {
                trazo(Toque.GOLPE, Onda.RUIDO, inicio, 0.11, 8000, 2500, volumen * 0.8);
                trazo(Toque.GOLPE, Onda.TRIANGULO, inicio, 0.06, 240, 150, volumen * 0.5);
            }
            case "h" -> trazo(Toque.GOLPE, Onda.RUIDO, inicio, 0.035, 15000, 15000, volumen * 0.35);
            default -> throw new IllegalArgumentException("Golpe de batería desconocido: " + golpe);
        }
    }

    /**
     * Añade dos ecos de lo que ya hay en la pista, cada uno más flojo.
     *
     * @param retardo  segundos entre un eco y el siguiente
     * @param cantidad volumen del primer eco respecto al original, de 0 a 1
     * @return esta pista
     */
    Pista eco(double retardo, double cantidad) {
        float[] seco = muestras.clone();
        int salto = (int) (retardo * MUESTRAS_POR_SEGUNDO);
        for (int i = 0; i < seco.length; i++) {
            sumar(i + salto, seco[i] * cantidad);
            sumar(i + 2 * salto, seco[i] * cantidad * cantidad);
        }
        return this;
    }

    /**
     * Suma otra pista encima de esta.
     *
     * @param otra la otra pista
     * @return esta pista
     */
    Pista sumar(Pista otra) {
        for (int i = 0; i < otra.muestras.length; i++) {
            sumar(i, otra.muestras[i]);
        }
        return this;
    }

    /**
     * Ajusta el volumen de toda la pista para que su punto más fuerte quede
     * justo en el nivel pedido.
     *
     * @param pico nivel del punto más fuerte, de 0 a 1
     * @return esta pista
     */
    Pista nivel(double pico) {
        double maximo = 0;
        for (float muestra : muestras) {
            maximo = Math.max(maximo, Math.abs(muestra));
        }
        for (int i = 0; i < muestras.length; i++) {
            muestras[i] *= (float) (pico / maximo);
        }
        return this;
    }

    /** Suma un valor a una muestra; en un bucle, lo que se sale da la vuelta. */
    private void sumar(int posicion, double valor) {
        if (bucle) {
            muestras[posicion % muestras.length] += (float) valor;
        } else if (posicion < muestras.length) {
            muestras[posicion] += (float) valor;
        }
    }
}
