package gimberpang.audio;

/** Maneras de tocar una nota: cómo entra, cómo se apaga y cómo acaba. */
enum Toque {
    /** Golpe seco: suena de inmediato y se apaga solo. */
    GOLPE(0.002, 0.01, 0.005),
    /** Nota sostenida, con un final corto que la separa de la siguiente. */
    NOTA(0.005, 0.6, 0.02),
    /** Nota que entra y sale despacio. */
    SUAVE(0.15, 0.8, 0.2);

    /** Segundos que tarda en llegar a todo su volumen. */
    final double ataque;
    /** Parte del volumen que le queda al acabar (se va apagando poco a poco). */
    final double fin;
    /** Segundos del final en los que baja hasta el silencio. */
    final double soltar;

    Toque(double ataque, double fin, double soltar) {
        this.ataque = ataque;
        this.fin = fin;
        this.soltar = soltar;
    }
}
