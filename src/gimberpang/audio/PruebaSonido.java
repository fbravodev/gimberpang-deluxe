package gimberpang.audio;

import gimberpang.comun.Efecto;
import gimberpang.comun.Musica;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/**
 * Pruebas del sonido. Como un programa no puede oír, lo mide.
 *
 * <ul>
 *   <li>Sin argumentos: no usa la tarjeta de sonido. Guarda cada efecto y una
 *       vuelta entera de cada música en {@code out/audio/} (WAV), mide
 *       cada uno y prueba el mezclador calculando su salida.</li>
 *   <li>{@code oir}: reproduce por los altavoces cada efecto y unos segundos
 *       de cada música.</li>
 *   <li>{@code uso}: usa el sonido de verdad como lo usará el juego, desde
 *       varios hilos a la vez, flojito.</li>
 * </ul>
 */
public final class PruebaSonido {

    private static final int FRECUENCIA = Pista.MUESTRAS_POR_SEGUNDO;
    private static final File CARPETA = new File("out/audio");
    /** Muestras de las ventanas con las que se mira cómo sube y baja el volumen (5 ms). */
    private static final int VENTANA = FRECUENCIA / 200;

    private static int fallos;

    private PruebaSonido() {
    }

    /**
     * Arranca las pruebas.
     *
     * @param args nada para medir, {@code oir} para escuchar o {@code uso} para la prueba de uso real
     * @throws IOException          si no se pueden guardar los WAV
     * @throws InterruptedException si interrumpen la prueba
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        String modo = args.length == 0 ? "medir" : args[0];
        switch (modo) {
            case "oir" -> oir();
            case "uso" -> usoReal();
            default -> {
                CARPETA.mkdirs();
                medirEfectos();
                medirMusicas();
                probarMezclador();
            }
        }
        System.out.println(fallos == 0 ? "\nTODO BIEN" : "\nFALLOS: " + fallos);
        if (fallos > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------
    // Medir efectos y músicas
    // ---------------------------------------------------------------

    private static void medirEfectos() throws IOException {
        System.out.println("EFECTOS (pico por debajo de -1 dB, medio por encima de -40 dB, empiezan en cero y suben"
                + " poco a poco, acaban en cero)");
        for (Efecto efecto : Efecto.values()) {
            float[] sonido = Efectos.crear(efecto);
            guardar("efecto-" + efecto.name().toLowerCase(), sonido);
            boolean melodia = efecto == Efecto.NIVEL_SUPERADO || efecto == Efecto.JEFE_DERROTADO
                    || efecto == Efecto.FIN_PARTIDA;
            double segundos = (double) sonido.length / FRECUENCIA;
            double inicio = pico(sonido, 0, 5);
            double fin = pico(sonido, sonido.length - FRECUENCIA / 1000, sonido.length);
            boolean bien = segundos >= (melodia ? 1 : 0.03) && segundos <= (melodia ? 3 : 1.5)
                    && nivelesBien(sonido) && sonido[0] == 0 && inicio <= 0.05 && fin <= 0.02;
            System.out.printf("  %-15s %5.2f s  pico %5.1f dB  medio %5.1f dB  inicio %.3f  final %.3f  altura %5.0f Hz  %s%n",
                    efecto, segundos, decibelios(pico(sonido, 0, sonido.length)), decibelios(medio(sonido)),
                    inicio, fin, altura(sonido), veredicto(bien));
        }
        float[] grande = Efectos.crear(Efecto.POP_GRANDE);
        float[] mediana = Efectos.crear(Efecto.POP_MEDIANA);
        float[] pequena = Efectos.crear(Efecto.POP_PEQUENA);
        comprobar("los POP son más agudos y más cortos cuanto más pequeña es la esfera",
                altura(grande) < altura(mediana) && altura(mediana) < altura(pequena)
                        && grande.length > mediana.length && mediana.length > pequena.length);
        comprobar("RECOGER_PODER dura más del doble que RECOGER_FRUTA",
                Efectos.crear(Efecto.RECOGER_PODER).length > 2 * Efectos.crear(Efecto.RECOGER_FRUTA).length);
    }

    private static void medirMusicas() throws IOException {
        System.out.println("\nMÚSICAS (de 30 a 60 s, pico por debajo de -1 dB, el final empalma con el principio)");
        for (Musica musica : Musica.values()) {
            if (musica == Musica.NINGUNA) {
                continue;
            }
            Partitura partitura = Partituras.crear(musica);
            long antes = System.nanoTime();
            float[] sonido = partitura.renderizar();
            long milisegundos = (System.nanoTime() - antes) / 1_000_000;
            guardar("musica-" + musica.name().toLowerCase(), sonido);
            double segundos = (double) sonido.length / FRECUENCIA;
            double empalme = Math.abs(sonido[0] - sonido[sonido.length - 1]);
            boolean bien = segundos >= 30 && segundos <= 60 && nivelesBien(sonido) && empalme <= 0.02
                    && partitura.pasos % Partitura.PASOS_POR_COMPAS == 0 && partitura.voces.size() >= 4;
            System.out.printf("  %-15s %5.2f s  %2d compases a %3d  %d voces  pico %5.1f dB  medio %5.1f dB  "
                            + "empalme %.4f  (hecha en %d ms)  %s%n",
                    musica, segundos, partitura.pasos / Partitura.PASOS_POR_COMPAS, partitura.tempo,
                    partitura.voces.size(), decibelios(pico(sonido, 0, sonido.length)), decibelios(medio(sonido)),
                    empalme, milisegundos, veredicto(bien));
        }
    }

    // ---------------------------------------------------------------
    // Probar el mezclador sin tarjeta de sonido
    // ---------------------------------------------------------------

    private static void probarMezclador() {
        System.out.println("\nMEZCLADOR (calculando su salida, sin tarjeta de sonido)");
        Mezclador mezclador = new Mezclador();
        mezclador.prepararEfectos();
        mezclador.prepararMusicas();

        mezclador.musica(Musica.JUEGO_INTENSO);
        float[] sola = mezclar(mezclador, 2.0);
        comprobar("la música suena", medio(sola) > 0.01);
        int llevaba = mezclador.posicion;
        mezclador.musica(Musica.JUEGO_INTENSO);
        mezclar(mezclador, 0.1);
        comprobar("pedir la música que ya suena no la reinicia", mezclador.posicion > llevaba);

        mezclador.pausarMusica(true);
        double[] bajada = ventanas(mezclar(mezclador, 0.4));
        int ultima = ultimaQueSuena(bajada);
        comprobar("la pausa baja la música poco a poco hasta el silencio",
                ultima < bajada.length - 1 && bajada[ultima] < 0.25 * maximo(bajada));
        int parada = mezclador.posicion;
        float[] callada = mezclar(mezclador, 0.5);
        comprobar("en pausa hay silencio y la música no avanza",
                pico(callada, 0, callada.length) == 0 && mezclador.posicion == parada);
        mezclador.efecto(Efecto.POP_GRANDE, 1);
        float[] conEfecto = mezclar(mezclador, 0.5);
        comprobar("con la música en pausa los efectos siguen sonando", medio(conEfecto) > 0.01);
        mezclador.pausarMusica(false);
        float[] vuelta = mezclar(mezclador, 0.4);
        comprobar("al quitar la pausa sigue justo donde estaba y entra sin golpe",
                mezclador.posicion == parada + vuelta.length && ventanas(vuelta)[0] < 0.5 * maximo(ventanas(vuelta)));

        mezclador.musica(Musica.JEFE);
        double[] cambio = ventanas(mezclar(mezclador, 0.5));
        comprobar("cambiar de música pasa por el silencio (fundido) y empieza la nueva desde el principio",
                mezclador.actual == Musica.JEFE && minimo(cambio) < 0.05 * maximo(cambio)
                        && mezclador.posicion < FRECUENCIA / 2);
        mezclador.musica(Musica.MENU);
        mezclar(mezclador, 0.02);
        mezclador.musica(Musica.JEFE);
        mezclar(mezclador, 0.3);
        comprobar("arrepentirse a mitad de un cambio no reinicia la que sonaba",
                mezclador.actual == Musica.JEFE && mezclador.posicion > FRECUENCIA / 2);

        mezclador.volumenMusica(0);
        mezclar(mezclador, 0.3);
        float[] muda = mezclar(mezclador, 0.2);
        comprobar("el volumen de la música a 0 la calla enseguida", pico(muda, 0, muda.length) < 0.0001);
        mezclador.volumenMusica(1);
        mezclador.musica(Musica.NINGUNA);
        mezclar(mezclador, 0.3);
        float[] ninguna = mezclar(mezclador, 0.2);
        comprobar("NINGUNA deja la música en silencio",
                mezclador.actual == Musica.NINGUNA && pico(ninguna, 0, ninguna.length) == 0);

        for (int i = 0; i < 200; i++) {
            mezclador.efecto(Efecto.BOMBA, 1);
        }
        float[] unaBomba = mezclar(mezclador, 0.01);
        int vocesDeGolpe = mezclador.vocesOcupadas();
        unaBomba = unir(unaBomba, mezclar(mezclador, 1.5));
        comprobar("200 bombas pedidas en el mismo instante suenan como una sola",
                vocesDeGolpe == 1 && pico(unaBomba, 0, unaBomba.length) <= 0.86);
        int vocesEnCadena = 0;
        for (int i = 0; i < 30; i++) {
            mezclador.efecto(Efecto.BOMBA, 1);
            mezclar(mezclador, 0.05);
            vocesEnCadena = Math.max(vocesEnCadena, mezclador.vocesOcupadas());
        }
        comprobar("una cadena de 30 bombas no acumula más de 4 a la vez (" + vocesEnCadena + ")", vocesEnCadena <= 4);
        mezclar(mezclador, 1.5);

        mezclador.efecto(Efecto.CUENTA_ATRAS, 1);
        float[] normal = mezclar(mezclador, 0.5);
        mezclador.efecto(Efecto.CUENTA_ATRAS, 2);
        float[] agudo = mezclar(mezclador, 0.5);
        double razon = altura(agudo) / altura(normal);
        System.out.printf("  CUENTA_ATRAS: %.0f Hz con tono 1 y %.0f Hz con tono 2%n", altura(normal), altura(agudo));
        comprobar("el tono 2 suena una octava más agudo", razon > 1.9 && razon < 2.1);
        mezclador.efecto(Efecto.CUENTA_ATRAS, 1);
        float[] flojo = mezclar(mezclador, 0.01);
        mezclador.volumenEfectos(0);
        flojo = mezclar(mezclador, 0.2);
        comprobar("el volumen de los efectos a 0 los calla enseguida",
                pico(flojo, flojo.length / 2, flojo.length) < 0.0001);
        mezclador.volumenEfectos(1);
        mezclar(mezclador, 0.5);

        mezclador.musica(Musica.JUEGO_INTENSO);
        mezclar(mezclador, 0.5);
        Random azar = new Random(7);
        Efecto[] todos = Efecto.values();
        float[] jaleo = new float[0];
        int vocesMaximas = 0;
        for (int i = 0; i < 300; i++) {
            for (int j = 0; j < 8; j++) {
                mezclador.efecto(todos[azar.nextInt(todos.length)], 0.5 + azar.nextDouble() * 1.5);
            }
            mezclador.efecto(Efecto.DINAMITA, 1);
            mezclador.efecto(Efecto.BOMBA, 1);
            jaleo = unir(jaleo, mezclar(mezclador, 0.01));
            vocesMaximas = Math.max(vocesMaximas, mezclador.vocesOcupadas());
        }
        double picoJaleo = pico(jaleo, 0, jaleo.length);
        System.out.printf("  3 s con música y 10 efectos pedidos cada 12 ms: pico %.3f (%.1f dB), %d voces a la vez como mucho%n",
                picoJaleo, decibelios(picoJaleo), vocesMaximas);
        comprobar("con todo sonando a la vez la mezcla no satura ni pasa de " + Mezclador.VOCES + " voces",
                picoJaleo <= Mezclador.TECHO + 0.0001 && vocesMaximas <= Mezclador.VOCES && medio(jaleo) > 0.05);
    }

    /** Hace trabajar al mezclador unos segundos y devuelve lo que habría sonado. */
    private static float[] mezclar(Mezclador mezclador, double segundos) {
        int bloques = (int) Math.ceil(segundos * FRECUENCIA / Mezclador.BLOQUE);
        float[] salida = new float[bloques * Mezclador.BLOQUE];
        float[] bloque = new float[Mezclador.BLOQUE];
        for (int i = 0; i < bloques; i++) {
            mezclador.mezclar(bloque);
            System.arraycopy(bloque, 0, salida, i * Mezclador.BLOQUE, Mezclador.BLOQUE);
        }
        return salida;
    }

    // ---------------------------------------------------------------
    // Escuchar y usar el sonido de verdad
    // ---------------------------------------------------------------

    private static void oir() throws InterruptedException {
        Sonido.iniciar();
        Thread.sleep(500);
        for (Efecto efecto : Efecto.values()) {
            System.out.println("Efecto " + efecto);
            Sonido.efecto(efecto);
            Thread.sleep(350 + 1000L * Efectos.crear(efecto).length / FRECUENCIA);
        }
        System.out.println("Efecto COMBO subiendo de tono");
        for (int i = 0; i <= 8; i++) {
            Sonido.efecto(Efecto.COMBO, 1 + i / 8.0);
            Thread.sleep(220);
        }
        for (Musica musica : Musica.values()) {
            if (musica != Musica.NINGUNA) {
                System.out.println("Música " + musica);
                Sonido.musica(musica);
                Thread.sleep(6000);
            }
        }
        Sonido.musica(Musica.NINGUNA);
        Thread.sleep(400);
        Sonido.cerrar();
        System.out.printf("Línea de audio de %d muestras (%.0f ms); se quedó vacía %d veces%n",
                Sonido.MEZCLADOR.muestrasEnLinea, 1000.0 * Sonido.MEZCLADOR.muestrasEnLinea / FRECUENCIA,
                Sonido.MEZCLADOR.vaciados);
    }

    private static void usoReal() throws InterruptedException {
        System.out.println("USO REAL (con la tarjeta de sonido, flojito)");
        AtomicInteger excepciones = new AtomicInteger();
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            excepciones.incrementAndGet();
            error.printStackTrace();
        });
        AtomicLong peorLlamada = new AtomicLong();

        Sonido.efecto(Efecto.POP_GRANDE);
        Sonido.musica(Musica.MENU);
        comprobar("pedir sonidos antes de iniciar no rompe nada", true);

        Sonido.iniciar();
        Sonido.iniciar();
        Sonido.volumenEfectos(0.25);
        Sonido.volumenMusica(0.4);
        Thread.sleep(1500);
        comprobar("la línea de audio se abre (" + Sonido.MEZCLADOR.muestrasEnLinea + " muestras)",
                Sonido.MEZCLADOR.muestrasEnLinea > 0);

        Thread[] hilos = new Thread[4];
        for (int i = 0; i < hilos.length; i++) {
            Random azar = new Random(i);
            hilos[i] = new Thread(() -> {
                Efecto[] todos = Efecto.values();
                for (int j = 0; j < 6000; j++) {
                    long antes = System.nanoTime();
                    Sonido.efecto(todos[azar.nextInt(todos.length)], 0.5 + azar.nextDouble() * 1.5);
                    peorLlamada.accumulateAndGet(System.nanoTime() - antes, Math::max);
                    if (j % 10 == 0) {
                        dormir(1);
                    }
                }
            });
            hilos[i].start();
        }
        Musica[] musicas = Musica.values();
        for (int i = 0; i < 60; i++) {
            long antes = System.nanoTime();
            Sonido.musica(musicas[i % musicas.length]);
            Sonido.pausarMusica(i % 5 == 0);
            Sonido.volumenMusica(0.1 + 0.1 * (i % 4));
            Sonido.volumenEfectos(0.1 + 0.05 * (i % 4));
            peorLlamada.accumulateAndGet(System.nanoTime() - antes, Math::max);
            Thread.sleep(50);
        }
        for (Thread hilo : hilos) {
            hilo.join();
        }
        System.out.printf("  24000 efectos desde 4 hilos y 60 cambios de música, pausa y volumen: "
                + "la llamada más lenta tardó %.3f ms%n", peorLlamada.get() / 1e6);
        comprobar("ninguna llamada se queda esperando (menos de 20 ms la peor)", peorLlamada.get() < 20_000_000);

        Sonido.pausarMusica(false);
        Sonido.volumenMusica(0.4);
        Sonido.musica(Musica.JUEGO_ALEGRE);
        Thread.sleep(2000);
        comprobar("la línea de audio no se quedó vacía ninguna vez (" + Sonido.MEZCLADOR.vaciados + ")",
                Sonido.MEZCLADOR.vaciados == 0);

        long antes = System.nanoTime();
        Sonido.cerrar();
        long cierre = (System.nanoTime() - antes) / 1_000_000;
        comprobar("cerrar() acaba enseguida (" + cierre + " ms) y el hilo del audio termina",
                cierre < 600 && !hayHilo("gimberpang-audio"));
        Sonido.efecto(Efecto.COMBO, Double.NaN);
        Sonido.efecto(null);
        Sonido.musica(null);
        Sonido.musica(Musica.FIN);
        Sonido.cerrar();
        comprobar("usar el sonido después de cerrar, o con valores raros, no rompe nada", true);

        Sonido.iniciar();
        Thread.sleep(700);
        Sonido.cerrar();
        comprobar("se puede volver a iniciar y cerrar", !hayHilo("gimberpang-audio"));
        comprobar("ningún hilo ha lanzado excepciones (" + excepciones.get() + ")", excepciones.get() == 0);
        System.out.println("  Si después de esta línea el programa termina solo, la JVM no se queda colgada.");
    }

    private static void dormir(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static boolean hayHilo(String nombre) {
        for (Thread hilo : Thread.getAllStackTraces().keySet()) {
            if (hilo.getName().equals(nombre) && hilo.isAlive()) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------
    // Medidas
    // ---------------------------------------------------------------

    /** Pico por debajo de -1 dB (sin saturar, con margen) y nivel medio por encima de -40 dB. */
    private static boolean nivelesBien(float[] sonido) {
        return decibelios(pico(sonido, 0, sonido.length)) <= -1 && decibelios(medio(sonido)) >= -40;
    }

    /** Valor más alto, sin signo, entre dos posiciones. */
    private static double pico(float[] sonido, int desde, int hasta) {
        double pico = 0;
        for (int i = desde; i < hasta; i++) {
            pico = Math.max(pico, Math.abs(sonido[i]));
        }
        return pico;
    }

    /** Nivel medio (raíz de la media de los cuadrados). */
    private static double medio(float[] sonido) {
        double suma = 0;
        for (float muestra : sonido) {
            suma += muestra * muestra;
        }
        return Math.sqrt(suma / sonido.length);
    }

    private static double decibelios(double nivel) {
        return 20 * Math.log10(nivel);
    }

    /** Altura aproximada: la mitad de los cruces por cero por segundo, mientras suena. */
    private static double altura(float[] sonido) {
        int primera = -1;
        int ultima = 0;
        int cruces = 0;
        float anterior = 0;
        for (int i = 0; i < sonido.length; i++) {
            if (Math.abs(sonido[i]) < 0.001) {
                continue;
            }
            if (primera < 0) {
                primera = i;
            }
            if (anterior * sonido[i] < 0) {
                cruces++;
            }
            anterior = sonido[i];
            ultima = i;
        }
        return cruces / 2.0 * FRECUENCIA / (ultima - primera);
    }

    /** Nivel medio de cada ventana de 5 ms. */
    private static double[] ventanas(float[] sonido) {
        double[] niveles = new double[sonido.length / VENTANA];
        for (int i = 0; i < niveles.length; i++) {
            double suma = 0;
            for (int j = 0; j < VENTANA; j++) {
                suma += sonido[i * VENTANA + j] * sonido[i * VENTANA + j];
            }
            niveles[i] = Math.sqrt(suma / VENTANA);
        }
        return niveles;
    }

    private static int ultimaQueSuena(double[] niveles) {
        int ultima = 0;
        for (int i = 0; i < niveles.length; i++) {
            if (niveles[i] > 0) {
                ultima = i;
            }
        }
        return ultima;
    }

    private static double maximo(double[] niveles) {
        double maximo = 0;
        for (double nivel : niveles) {
            maximo = Math.max(maximo, nivel);
        }
        return maximo;
    }

    private static double minimo(double[] niveles) {
        double minimo = Double.MAX_VALUE;
        for (double nivel : niveles) {
            minimo = Math.min(minimo, nivel);
        }
        return minimo;
    }

    private static float[] unir(float[] primero, float[] segundo) {
        float[] todo = new float[primero.length + segundo.length];
        System.arraycopy(primero, 0, todo, 0, primero.length);
        System.arraycopy(segundo, 0, todo, primero.length, segundo.length);
        return todo;
    }

    // ---------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------

    private static void guardar(String nombre, float[] sonido) throws IOException {
        byte[] bytes = new byte[sonido.length * 2];
        for (int i = 0; i < sonido.length; i++) {
            int valor = Math.round(sonido[i] * 32767);
            bytes[2 * i] = (byte) valor;
            bytes[2 * i + 1] = (byte) (valor >> 8);
        }
        AudioFormat formato = new AudioFormat(FRECUENCIA, 16, 1, true, false);
        AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(bytes), formato, sonido.length),
                AudioFileFormat.Type.WAVE, new File(CARPETA, nombre + ".wav"));
    }

    private static void comprobar(String que, boolean bien) {
        System.out.println("  " + veredicto(bien) + "  " + que);
    }

    private static String veredicto(boolean bien) {
        if (!bien) {
            fallos++;
        }
        return bien ? "OK   " : "FALLO";
    }
}
