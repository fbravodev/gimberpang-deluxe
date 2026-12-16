package gimberpang.audio;

/** Formas de onda del sintetizador. Todas dan valores alrededor de cero. */
enum Onda {
    /** Cuadrada: el sonido «chiptune» de siempre, lleno. */
    CUADRADA,
    /** Pulso al 25 %: más nasal, bueno para melodías. */
    PULSO,
    /** Pulso al 12,5 %: fino y penetrante. */
    PULSO_FINO,
    /** Triangular: suave, buena para bajos. */
    TRIANGULO,
    /** Diente de sierra: áspera y brillante. */
    SIERRA,
    /** Senoidal: pura, para golpes graves y campanas. */
    SENO,
    /** Ruido: un valor al azar que cambia tantas veces por segundo como diga la frecuencia. */
    RUIDO;

    /**
     * Valor de la onda en un punto de su ciclo.
     *
     * @param fase   punto del ciclo, de 0 a 1
     * @param avance lo que avanza la fase en cada muestra
     * @param suerte valor al azar del ciclo actual (solo lo usa el ruido)
     * @return el valor de la onda
     */
    double valor(double fase, double avance, double suerte) {
        return switch (this) {
            case CUADRADA -> pulso(fase, avance, 0.5);
            case PULSO -> pulso(fase, avance, 0.25);
            case PULSO_FINO -> pulso(fase, avance, 0.125);
            case TRIANGULO -> 1 - 4 * Math.abs((fase + 0.25) % 1 - 0.5);
            case SIERRA -> 2 * fase - 1 - escalon(fase, avance);
            case SENO -> Math.sin(2 * Math.PI * fase);
            case RUIDO -> suerte;
        };
    }

    /** Pulso que está arriba la parte {@code ancho} del ciclo, centrado en cero. */
    private static double pulso(double fase, double avance, double ancho) {
        double salto = escalon(fase, avance) - escalon((fase + 1 - ancho) % 1, avance);
        return (fase < ancho ? 1 : -1) + salto - (2 * ancho - 1);
    }

    /**
     * Corrección que redondea un salto brusco de la onda durante una muestra,
     * para que las notas agudas no suenen sucias.
     */
    private static double escalon(double fase, double avance) {
        if (fase < avance) {
            double t = fase / avance;
            return t + t - t * t - 1;
        }
        if (fase > 1 - avance) {
            double t = (fase - 1) / avance;
            return t * t + t + t + 1;
        }
        return 0;
    }
}
