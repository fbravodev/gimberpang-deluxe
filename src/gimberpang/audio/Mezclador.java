package gimberpang.audio;

import gimberpang.comun.Efecto;
import gimberpang.comun.Musica;

import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicReferenceArray;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Junta la música y los efectos que suenan a la vez y los manda a la tarjeta
 * de sonido, bloque a bloque, desde un hilo propio.
 *
 * <p>Los demás hilos solo dejan dicho lo que quieren (un efecto en una cola,
 * la música deseada, los volúmenes) y el hilo del mezclador lo atiende en el
 * siguiente bloque, así que pedir algo nunca hace esperar a nadie.</p>
 */
final class Mezclador {

    /** Muestras que se mezclan de cada vez: unas 6 milésimas de segundo. */
    static final int BLOQUE = 256;
    /** Efectos que pueden sonar a la vez. */
    static final int VOCES = 16;
    /** Nivel que la mezcla nunca supera, para no saturar. */
    static final double TECHO = 0.92;

    private static final int FRECUENCIA = Pista.MUESTRAS_POR_SEGUNDO;
    private static final AudioFormat FORMATO = new AudioFormat(FRECUENCIA, 16, 2, true, false);
    /** Muestras que caben en la línea de audio: pocas (23 ms), para que todo suene al instante. */
    private static final int MUESTRAS_EN_LINEA = 1024;
    /** Veces que puede sonar a la vez un mismo efecto. */
    private static final int IGUALES = 3;
    /** Muestras que tienen que pasar para que un mismo efecto vuelva a empezar. */
    private static final int SEPARACION = FRECUENCIA * 30 / 1000;
    /** Lo que se multiplica en cada muestra la voz que se está cortando. */
    private static final double CORTE = 0.97;
    /** Volumen de la música respecto a los efectos. */
    private static final double NIVEL_MUSICA = 0.5;
    /** Lo que sube la música en cada muestra al entrar (tarda 0,03 s). */
    private static final double SUBIDA = 1 / (0.03 * FRECUENCIA);
    /** Lo que baja la música en cada muestra al cambiar o pausar (tarda 0,15 s). */
    private static final double BAJADA = 1 / (0.15 * FRECUENCIA);
    /** Parte del camino que recorre un volumen en cada muestra hacia el que se ha pedido. */
    private static final double SUAVIZADO = 0.002;
    /** Parte que recupera el limitador en cada muestra después de haber bajado. */
    private static final double RECUPERACION = 0.0002;
    /** Milisegundos que se espera, como mucho, a que el hilo acabe al cerrar. */
    private static final int ESPERA_AL_CERRAR = 500;

    /**
     * Un efecto que alguien ha pedido.
     *
     * @param efecto el efecto
     * @param tono   velocidad a la que se reproduce
     */
    private record Peticion(Efecto efecto, double tono) {
    }

    /** Un efecto que está sonando. */
    private static final class Voz {
        float[] sonido;
        Efecto efecto;
        double posicion;
        double tono;
        double ganancia;
        boolean cortando;
        long nacimiento;
    }

    /** Música que está cargada ahora mismo (puede estar fundiéndose). */
    Musica actual = Musica.NINGUNA;
    /** Muestra de la música por la que va. */
    int posicion;
    /** Veces que la línea de audio se quedó sin nada que sonar (para las pruebas). */
    volatile int vaciados;
    /** Muestras que caben de verdad en la línea de audio abierta (para las pruebas). */
    volatile int muestrasEnLinea;

    private final ArrayBlockingQueue<Peticion> peticiones = new ArrayBlockingQueue<>(64);
    private final float[][] efectos = new float[Efecto.values().length][];
    private final AtomicReferenceArray<float[]> musicas = new AtomicReferenceArray<>(Musica.values().length);
    private final Voz[] voces = new Voz[VOCES];
    private final long[] ultimaVez = new long[Efecto.values().length];

    private volatile Musica deseada = Musica.NINGUNA;
    private volatile boolean enPausa;
    private volatile double volumenEfectos = 1;
    private volatile double volumenMusica = 1;
    private volatile boolean activo;
    private Thread hilo;

    private long reloj;
    private double nivelEfectos = 1;
    private double nivelMusica = NIVEL_MUSICA;
    private double fundido;
    private double limite = 1;

    /** Crea el mezclador, parado y en silencio. */
    Mezclador() {
        for (int i = 0; i < VOCES; i++) {
            voces[i] = new Voz();
        }
        Arrays.fill(ultimaVez, -SEPARACION);
    }

    // ---------------------------------------------------------------
    // Lo que piden los demás hilos
    // ---------------------------------------------------------------

    /** Arranca el hilo del audio, si no está ya en marcha. */
    synchronized void arrancar() {
        if (hilo != null && hilo.isAlive()) {
            return;
        }
        activo = true;
        hilo = new Thread(this::sonar, "gimberpang-audio");
        hilo.setDaemon(true);
        hilo.setPriority(Thread.MAX_PRIORITY);
        hilo.start();
    }

    /** Para el hilo del audio con un fundido corto y espera un momento a que acabe. */
    synchronized void parar() {
        activo = false;
        if (hilo == null) {
            return;
        }
        try {
            hilo.join(ESPERA_AL_CERRAR);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        hilo = null;
    }

    /**
     * Pide un efecto. Si la cola está llena, se pierde.
     *
     * @param efecto el efecto
     * @param tono   1 es el tono normal; 2, una octava más agudo
     */
    void efecto(Efecto efecto, double tono) {
        // El tono se queda entre 0,25 y 4 (dos octavas arriba o abajo).
        peticiones.offer(new Peticion(efecto, tono > 0.25 ? Math.min(tono, 4) : 0.25));
    }

    /**
     * Pide una música.
     *
     * @param musica la música deseada
     */
    void musica(Musica musica) {
        deseada = musica;
    }

    /**
     * Pone o quita la pausa de la música.
     *
     * @param pausa true para pausarla
     */
    void pausarMusica(boolean pausa) {
        enPausa = pausa;
    }

    /**
     * Cambia el volumen de los efectos.
     *
     * @param volumen de 0 a 1
     */
    void volumenEfectos(double volumen) {
        volumenEfectos = Math.max(0, Math.min(1, volumen));
    }

    /**
     * Cambia el volumen de la música.
     *
     * @param volumen de 0 a 1
     */
    void volumenMusica(double volumen) {
        volumenMusica = Math.max(0, Math.min(1, volumen));
    }

    // ---------------------------------------------------------------
    // El hilo del audio
    // ---------------------------------------------------------------

    /** Lo que hace el hilo: abre la línea de audio y mezcla hasta que le digan que pare. */
    private void sonar() {
        try (SourceDataLine linea = AudioSystem.getSourceDataLine(FORMATO)) {
            linea.open(FORMATO, MUESTRAS_EN_LINEA * 4);
            muestrasEnLinea = linea.getBufferSize() / 4;
            peticiones.clear();
            prepararEfectos();
            Thread preparador = new Thread(this::prepararMusicas, "gimberpang-musicas");
            preparador.setDaemon(true);
            preparador.start();
            linea.start();
            float[] bloque = new float[BLOQUE];
            byte[] bytes = new byte[BLOQUE * 4];
            boolean ultimo;
            do {
                ultimo = !activo;
                mezclar(bloque);
                for (int i = 0; i < BLOQUE; i++) {
                    // El último bloque baja hasta el silencio para acabar sin chasquido.
                    double muestra = ultimo ? bloque[i] * (BLOQUE - 1 - i) / BLOQUE : bloque[i];
                    int valor = (int) Math.round(muestra * 32767);
                    bytes[4 * i] = bytes[4 * i + 2] = (byte) valor;
                    bytes[4 * i + 1] = bytes[4 * i + 3] = (byte) (valor >> 8);
                }
                if (reloj > FRECUENCIA && linea.available() >= linea.getBufferSize()) {
                    vaciados++;
                }
                linea.write(bytes, 0, bytes.length);
            } while (!ultimo);
            linea.drain();
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            // No hay tarjeta de sonido: el juego sigue en silencio.
        }
    }

    /** Fabrica todos los efectos. */
    void prepararEfectos() {
        for (Efecto efecto : Efecto.values()) {
            efectos[efecto.ordinal()] = Efectos.crear(efecto);
        }
    }

    /** Fabrica las músicas que falten, una a una (tarda un poco: va en su propio hilo). */
    void prepararMusicas() {
        for (Musica musica : Musica.values()) {
            if (musica != Musica.NINGUNA && musicas.get(musica.ordinal()) == null) {
                musicas.set(musica.ordinal(), Partituras.crear(musica).renderizar());
            }
        }
    }

    /**
     * Calcula el siguiente bloque de sonido: efectos, música y limitador.
     *
     * @param bloque donde se deja el sonido, una muestra por posición
     */
    void mezclar(float[] bloque) {
        atenderPeticiones();
        Arrays.fill(bloque, 0);
        sumarEfectos(bloque);

        double objetivoEfectos = volumenEfectos * volumenEfectos;
        double objetivoMusica = volumenMusica * volumenMusica * NIVEL_MUSICA;
        Musica pedida = deseada;
        boolean pausa = enPausa;
        float[] pista = musicas.get(actual.ordinal());
        for (int i = 0; i < bloque.length; i++) {
            nivelEfectos += (objetivoEfectos - nivelEfectos) * SUAVIZADO;
            nivelMusica += (objetivoMusica - nivelMusica) * SUAVIZADO;
            double muestra = bloque[i] * nivelEfectos;

            // La música sube si es la pedida y no hay pausa; si no, baja.
            if (pista == null) {
                fundido = 0;
            } else if (pedida == actual && !pausa) {
                fundido = Math.min(1, fundido + SUBIDA);
            } else {
                fundido = Math.max(0, fundido - BAJADA);
            }
            // Ya en silencio, se cambia a la música pedida, desde el principio.
            if (fundido == 0 && pedida != actual) {
                actual = pedida;
                posicion = 0;
                pista = musicas.get(actual.ordinal());
            }
            if (fundido > 0) {
                muestra += pista[posicion] * fundido * nivelMusica;
                posicion = (posicion + 1) % pista.length;
            }

            // Limitador: si la suma se pasa del techo, baja todo lo justo y luego se recupera.
            if (Math.abs(muestra) * limite > TECHO) {
                limite = TECHO / Math.abs(muestra);
            }
            bloque[i] = (float) (muestra * limite);
            limite += (1 - limite) * RECUPERACION;
        }
        reloj += bloque.length;
    }

    /** Pone a sonar los efectos pedidos desde el bloque anterior. */
    private void atenderPeticiones() {
        for (Peticion peticion = peticiones.poll(); peticion != null; peticion = peticiones.poll()) {
            int numero = peticion.efecto().ordinal();
            // El mismo efecto pedido muchas veces en el mismo instante suena una sola vez.
            if (reloj - ultimaVez[numero] < SEPARACION) {
                continue;
            }
            ultimaVez[numero] = reloj;
            Voz libre = null;
            Voz vieja = null;
            int iguales = 0;
            for (Voz voz : voces) {
                if (voz.sonido == null) {
                    libre = voz;
                } else if (voz.efecto == peticion.efecto() && !voz.cortando) {
                    iguales++;
                    if (vieja == null || voz.nacimiento < vieja.nacimiento) {
                        vieja = voz;
                    }
                }
            }
            // Si ya suena varias veces, la más vieja se apaga enseguida.
            if (iguales >= IGUALES) {
                vieja.cortando = true;
            }
            if (libre != null) {
                libre.sonido = efectos[numero];
                libre.efecto = peticion.efecto();
                libre.posicion = 0;
                libre.tono = peticion.tono();
                libre.ganancia = 1;
                libre.cortando = false;
                libre.nacimiento = reloj;
            }
        }
    }

    /** Suma al bloque todos los efectos que están sonando. */
    private void sumarEfectos(float[] bloque) {
        for (Voz voz : voces) {
            for (int i = 0; i < bloque.length && voz.sonido != null; i++) {
                int entera = (int) voz.posicion;
                if (entera >= voz.sonido.length - 1 || voz.ganancia < 0.001) {
                    voz.sonido = null;
                    break;
                }
                double resto = voz.posicion - entera;
                double muestra = voz.sonido[entera] + (voz.sonido[entera + 1] - voz.sonido[entera]) * resto;
                bloque[i] += (float) (muestra * voz.ganancia);
                voz.posicion += voz.tono;
                if (voz.cortando) {
                    voz.ganancia *= CORTE;
                }
            }
        }
    }

    /**
     * Cuenta los efectos que están sonando.
     *
     * @return el número de voces ocupadas
     */
    int vocesOcupadas() {
        int ocupadas = 0;
        for (Voz voz : voces) {
            if (voz.sonido != null) {
                ocupadas++;
            }
        }
        return ocupadas;
    }
}
