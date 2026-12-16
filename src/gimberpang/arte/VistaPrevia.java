package gimberpang.arte;

import gimberpang.comun.Aspecto;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoArpon;
import gimberpang.comun.TipoBloque;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

/**
 * Exporta láminas PNG con todos los dibujos del juego para revisarlos sin
 * abrir ninguna ventana, y mide cuánto tarda en pintarse un fotograma.
 *
 * <p>Uso, desde la raíz del repositorio:
 * {@code java -Djava.awt.headless=true -cp out gimberpang.arte.VistaPrevia}.
 * Sin argumentos exporta todo a {@code out/vista-previa/}; con
 * argumentos, solo las láminas que se nombren.</p>
 */
public final class VistaPrevia {

    private static final File CARPETA = new File("out/vista-previa");
    private static final Color AZUL = new Color(58, 66, 120);

    private VistaPrevia() {
    }

    /**
     * Exporta las láminas.
     *
     * @param args nombres de las láminas que se quieren; vacío para todas
     */
    public static void main(String[] args) {
        Map<String, Runnable> laminas = new LinkedHashMap<>();
        laminas.put("esferas", VistaPrevia::esferas);
        laminas.put("heroes", VistaPrevia::heroes);
        laminas.put("objetos", VistaPrevia::objetos);
        laminas.put("naves", VistaPrevia::naves);
        laminas.put("bloques", VistaPrevia::bloques);
        laminas.put("interfaz", VistaPrevia::interfaz);
        laminas.put("fondos", VistaPrevia::fondos);
        laminas.put("medir", VistaPrevia::medir);
        Arte.preparar();
        CARPETA.mkdirs();
        for (String nombre : args.length == 0 ? laminas.keySet().toArray(new String[0]) : args) {
            laminas.get(nombre).run();
        }
    }

    /**
     * Pinta una lámina y la guarda.
     *
     * @param nombre nombre del archivo, sin extensión
     * @param ancho  ancho lógico
     * @param alto   alto lógico
     * @param zoom   píxeles reales por píxel lógico
     * @param fondo  color de fondo
     * @param pintor quien pinta la lámina
     */
    private static void lamina(String nombre, int ancho, int alto, double zoom, Color fondo,
                               Consumer<Graphics2D> pintor) {
        BufferedImage imagen = new BufferedImage((int) (ancho * zoom), (int) (alto * zoom), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setColor(fondo);
        g.fillRect(0, 0, imagen.getWidth(), imagen.getHeight());
        g.scale(zoom, zoom);
        Lienzos.vaciar();
        Lienzos.mirar(g);
        pintor.accept(g);
        g.dispose();
        try {
            ImageIO.write(imagen, "png", new File(CARPETA, nombre + ".png"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("lámina " + nombre);
    }

    private static void rotulo(Graphics2D g, String texto, double x, double y) {
        Arte.texto(g, texto, x, y, 11, Color.WHITE, Arte.IZQUIERDA);
    }

    // ------------------------------------------------------------ láminas

    private static void esferas() {
        TipoEsfera[] tipos = TipoEsfera.values();
        for (int mitad = 0; mitad < 2; mitad++) {
            int desde = mitad * 5;
            lamina("esferas-" + (mitad + 1), 860, 590, 2, AZUL, g -> {
                Reloj.t = 0.3;
                for (int i = 0; i < 5; i++) {
                    TipoEsfera tipo = tipos[desde + i];
                    double y = 62 + i * 116;
                    rotulo(g, tipo.name(), 6, y - 46);
                    Arte.esfera(g, tipo, 30, y, 12, 0, 0, 1);
                    Arte.esfera(g, tipo, 84, y, 20, 0.6, 0, 1);
                    Arte.esfera(g, tipo, 158, y, 32, 1.2, 0, 1);
                    Arte.esfera(g, tipo, 262, y, 48, 0, 0, 1);
                    Arte.esfera(g, tipo, 376, y, 48, 2.1, 0.3, 1);
                    Arte.esfera(g, tipo, 490, y, 48, 4, 0.6, 1);
                    Arte.esfera(g, tipo, 604, y, 48, 5.2, 1, 1);
                    Arte.esfera(g, tipo, 706, y, 32, 0.4, 0, 0.3);
                    Arte.esfera(g, tipo, 790, y, 40, 0.4, 0, 1);
                }
            });
        }
        lamina("esferas-reina", 480, 270, 3, AZUL, g -> {
            Arte.esfera(g, TipoEsfera.REINA, 110, 150, 80, 0.5, 0, 1);
            Arte.esfera(g, TipoEsfera.REINA, 330, 150, 80, 2, 1, 1);
        });
        lamina("esferas-reales", 480, 90, 4.0 / 3, AZUL, g -> {
            TipoEsfera[] todos = TipoEsfera.values();
            for (int i = 0; i < todos.length; i++) {
                Arte.esfera(g, todos[i], 20 + i * 47, 22, 12, i, 0, 1);
                Arte.esfera(g, todos[i], 24 + i * 47, 62, 20, i, 0, 1);
            }
        });
    }

    private static void objetos() {
        TipoObjeto[] tipos = TipoObjeto.values();
        lamina("objetos", 460, 250, 4, AZUL, g -> {
            for (int i = 0; i < tipos.length; i++) {
                double x = 28 + (i % 9) * 50;
                double y = 34 + (i / 9) * 120;
                Arte.objeto(g, tipos[i], x, y, 32, 0.25);
                Arte.objeto(g, tipos[i], x, y + 40, 20, 0.9);
                Arte.texto(g, tipos[i].name().substring(0, Math.min(7, tipos[i].name().length())), x, y + 66, 7,
                        Color.WHITE, Arte.CENTRO);
            }
        });
        lamina("objetos-reales", 460, 110, 4.0 / 3, new Color(120, 190, 230), g -> {
            for (int i = 0; i < tipos.length; i++) {
                Arte.objeto(g, tipos[i], 16 + i * 26.5, 20, 32, 0.25);
                Arte.objeto(g, tipos[i], 16 + i * 26.5, 52, 20, 0.5);
                Arte.objeto(g, tipos[i], 16 + i * 26.5, 84, 26, 0.7);
            }
        });
    }

    private static void naves() {
        lamina("naves", 420, 300, 4, AZUL, g -> {
            TipoNave[] tipos = TipoNave.values();
            for (int i = 0; i < tipos.length; i++) {
                for (int j = 0; j < 4; j++) {
                    Arte.nave(g, tipos[i], j < 3, 56 + j * 100, 34 + i * 56, j * 0.13);
                }
            }
            TipoArpon[] arpones = TipoArpon.values();
            for (int i = 0; i < arpones.length; i++) {
                Arte.arpon(g, arpones[i], 30 + i * 60, 180, 300, 0.1);
                Arte.arpon(g, arpones[i], 50 + i * 60, 215, 300, 0.16);
            }
            Arte.escudo(g, 260, 240, 40, 0.3);
            Arte.escudo(g, 350, 240, 30, 1.1);
            for (int i = 0; i < 6; i++) {
                Arte.corazon(g, 215 + i * 22, 190, 20, i < 4);
            }
            Arte.corazon(g, 360, 190, 32, true);
            Arte.destello(g, 395, 190, 16, new Color(255, 210, 60), 1);
            Arte.destello(g, 395, 230, 8, new Color(240, 62, 74), 0.7);
        });
    }

    private static void bloques() {
        lamina("bloques", 480, 330, 3, AZUL, g -> {
            Mundo[] mundos = Mundo.values();
            for (int i = 0; i < mundos.length; i++) {
                double y = 8 + i * 54;
                rotulo(g, mundos[i].name(), 6, y + 10);
                Arte.bloque(g, TipoBloque.SOLIDO, mundos[i], 70, y, 120, 20);
                Arte.bloque(g, TipoBloque.FRAGIL, mundos[i], 200, y, 120, 20);
                Arte.bloque(g, TipoBloque.SOLIDO, mundos[i], 70, y + 24, 60, 24);
                Arte.bloque(g, TipoBloque.FRAGIL, mundos[i], 140, y + 24, 60, 24);
                Arte.bloque(g, TipoBloque.SOLIDO, mundos[i], 330, y, 24, 48);
                Arte.bloque(g, TipoBloque.FRAGIL, mundos[i], 362, y, 24, 48);
                Arte.bloque(g, TipoBloque.SOLIDO, mundos[i], 396, y, 32, 32);
                Arte.bloque(g, TipoBloque.FRAGIL, mundos[i], 436, y, 32, 32);
                Arte.bloque(g, TipoBloque.SOLIDO, mundos[i], 210, y + 28, 100, 12);
            }
        });
    }

    private static void interfaz() {
        lamina("interfaz", 960, 540, 4.0 / 3, new Color(70, 120, 170), g -> {
            g.setColor(new Color(240, 236, 200));
            g.fillRect(480, 0, 480, 540);
            Arte.logo(g, 480, 120, 1, 0.4);
            Arte.logo(g, 180, 300, 0.5, 2.9);
            Arte.panel(g, 330, 230, 300, 280);
            Arte.titulo(g, "¡Récord!", 480, 280, 40, new Color(255, 210, 60));
            String[] opciones = {"Jugar", "Récords", "Cómo jugar", "Opciones"};
            for (int i = 0; i < opciones.length; i++) {
                Arte.boton(g, opciones[i], 370, 300 + i * 50, 220, 40, i == 1, 0.2);
            }
            Arte.panel(g, 0, 0, 960, 48);
            Arte.texto(g, "PUNTOS 012 450", 16, 31, 22, Color.WHITE, Arte.IZQUIERDA);
            Arte.texto(g, "×3 ¡Combo!", 480, 31, 22, new Color(255, 220, 80), Arte.CENTRO);
            Arte.texto(g, "Tiempo 87", 944, 31, 22, Color.WHITE, Arte.DERECHA);
            Arte.texto(g, "Ñandú, pingüino, canción ¿qué? ¡YA! áéíóú ÁÉÍÓÚ ← → ↑", 660, 250, 16, Color.WHITE, Arte.IZQUIERDA);
            Arte.texto(g, "Texto oscuro sobre claro", 660, 280, 16, new Color(40, 30, 60), Arte.IZQUIERDA);
            Arte.texto(g, "Has conseguido 12 345 puntos", 660, 320, 20, new Color(120, 240, 255), Arte.IZQUIERDA);
            Arte.titulo(g, "GAME OVER", 780, 400, 44, new Color(240, 62, 74));
            Arte.titulo(g, "MUNDO 2 · NIVEL 3", 780, 450, 26, Color.WHITE);
            Arte.titulo(g, "3", 700, 520, 60, new Color(120, 240, 255));
            Arte.titulo(g, "¡YA!", 840, 520, 60, new Color(150, 240, 100));
            Arte.texto(g, "pequeño 10 px: Puntería 87 %", 20, 420, 10, Color.WHITE, Arte.IZQUIERDA);
            Arte.texto(g, "mediano 14 px: Esferas rotas 132", 20, 445, 14, Color.WHITE, Arte.IZQUIERDA);
            Arte.boton(g, "Reintentar", 20, 470, 140, 34, true, 0.8);
            Arte.boton(g, "Menú", 170, 470, 100, 34, false, 0.8);
        });
        lamina("logo", 560, 220, 3, new Color(40, 30, 90), g -> Arte.logo(g, 280, 110, 1, 1.3));
    }

    private static void heroes() {
        double[] instantes = {0, 0.065, 0.13, 0.195, 0.26, 0.325};
        for (Aspecto aspecto : Aspecto.values()) {
            lamina("heroe-" + aspecto.name().toLowerCase(), 520, 456, 3, new Color(92, 140, 190), g -> {
                EstadoHeroe[] estados = EstadoHeroe.values();
                for (int i = 0; i < estados.length; i++) {
                    double suelo = 70 + i * 76;
                    g.setColor(new Color(70, 110, 150));
                    g.fillRect(0, (int) suelo, 520, 4);
                    rotulo(g, estados[i].name(), 4, suelo - 62);
                    for (int j = 0; j < 8; j++) {
                        double x = 36 + j * 64;
                        g.setColor(new Color(255, 255, 255, 40));
                        g.drawRect((int) x - Medidas.HEROE_ANCHO / 2, (int) suelo - Medidas.HEROE_ALTO,
                                Medidas.HEROE_ANCHO, Medidas.HEROE_ALTO);
                        Arte.heroe(g, aspecto, estados[i], j < 6, x, suelo, j < 6 ? instantes[j] : 3.05 + j * 0.11);
                    }
                }
            });
        }
        lamina("heroes-reales", 480, 80, 4.0 / 3, new Color(92, 140, 190), g -> {
            int n = 0;
            for (Aspecto aspecto : Aspecto.values()) {
                for (EstadoHeroe estado : EstadoHeroe.values()) {
                    Arte.heroe(g, aspecto, estado, n % 2 == 0, 16 + n * 26.5, 72, 0.13);
                    n++;
                }
            }
        });
    }

    private static void fondos() {
        double[] instantes = {1.3, 7.9};
        for (Mundo mundo : Mundo.values()) {
            for (int i = 0; i < 2; i++) {
                double t = instantes[i];
                lamina("fondo-" + mundo.name().toLowerCase() + "-" + (i + 1), Medidas.ANCHO, Medidas.ALTO, 4.0 / 3,
                        Color.BLACK, g -> escena(g, mundo, t, 10));
            }
            lamina("fondo-" + mundo.name().toLowerCase() + "-solo", Medidas.ANCHO, Medidas.ALTO, 4.0 / 3,
                    Color.BLACK, g -> Arte.fondo(g, mundo, 4.2));
        }
        for (int i = 0; i < 2; i++) {
            double t = instantes[i];
            lamina("fondo-menu-" + (i + 1), Medidas.ANCHO, Medidas.ALTO, 4.0 / 3, Color.BLACK, g -> {
                Arte.fondoMenu(g, t);
                Arte.logo(g, 480, 130, 1, t);
                String[] opciones = {"Jugar", "Récords", "Cómo jugar", "Salir"};
                for (int k = 0; k < opciones.length; k++) {
                    Arte.boton(g, opciones[k], 370, 250 + k * 56, 220, 44, k == 0, t);
                }
            });
        }
    }

    /**
     * Pinta una escena de partida de muestra: fondo, bloques, esferas, nave,
     * arpón, héroe, objetos y marcador.
     */
    private static void escena(Graphics2D g, Mundo mundo, double t, int esferas) {
        Arte.fondo(g, mundo, t);
        Arte.bloque(g, TipoBloque.SOLIDO, mundo, 150, 310, 120, 24);
        Arte.bloque(g, TipoBloque.FRAGIL, mundo, 680, 270, 120, 24);
        TipoNave[] naves = TipoNave.values();
        Arte.nave(g, naves[mundo.ordinal() % naves.length], true, 300 + t * 20, 92, t);
        TipoEsfera[] tipos = TipoEsfera.values();
        for (int i = 0; i < esferas; i++) {
            double x = 50 + Pincel.azar(i * 3 + 1) * 860;
            double y = 110 + Pincel.azar(i * 3 + 2) * 300;
            Arte.esfera(g, tipos[i % 9], x, y, Medidas.RADIOS[(i + i / 4) % 4], t * 2 + i, i % 5 == 4 ? 0.7 : 0, 1);
        }
        Arte.arpon(g, TipoArpon.values()[mundo.ordinal() % 3], 500, 200, Medidas.SUELO, t);
        Aspecto[] aspectos = Aspecto.values();
        Arte.heroe(g, aspectos[mundo.ordinal() % 3], EstadoHeroe.DISPARANDO, true, 500, Medidas.SUELO, t);
        Arte.heroe(g, aspectos[(mundo.ordinal() + 1) % 3], EstadoHeroe.CORRIENDO, false, 250, Medidas.SUELO, t);
        TipoObjeto[] objetos = TipoObjeto.values();
        for (int i = 0; i < 10; i++) {
            double y = i % 2 == 0 ? Medidas.SUELO - 16 : 140 + i * 30;
            Arte.objeto(g, objetos[(i * 5 + mundo.ordinal()) % objetos.length], 60 + i * 92, y, 32, t);
        }
        Arte.panel(g, 0, 0, Medidas.ANCHO, Medidas.TECHO);
        Arte.texto(g, "012 450", 16, 32, 24, Color.WHITE, Arte.IZQUIERDA);
        for (int i = 0; i < 4; i++) {
            Arte.corazon(g, 190 + i * 28, 24, 22, i < 3);
        }
        Arte.texto(g, mundo.name() + " 2-3", 480, 31, 20, Arte.colorMundo(mundo), Arte.CENTRO);
        Arte.texto(g, "×3", 700, 31, 20, new Color(255, 220, 80), Arte.CENTRO);
        Arte.texto(g, "Tiempo 87", 944, 31, 22, Color.WHITE, Arte.DERECHA);
    }

    /**
     * Mide cuánto tarda en pintarse un fotograma completo (fondo, 30 esferas,
     * héroes, 10 objetos y marcador) a 1280 x 720 y a 1920 x 1080.
     */
    private static void medir() {
        int[] anchos = {1280, 1920};
        for (int ancho : anchos) {
            double zoom = (double) ancho / Medidas.ANCHO;
            BufferedImage imagen = new BufferedImage(ancho, (int) (Medidas.ALTO * zoom), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = imagen.createGraphics();
            g.scale(zoom, zoom);
            Lienzos.vaciar();
            for (Mundo mundo : Mundo.values()) {
                for (int i = 0; i < 200; i++) {
                    escena(g, mundo, i / 60.0, 30);
                }
                long inicio = System.nanoTime();
                for (int i = 0; i < 300; i++) {
                    escena(g, mundo, 4 + i / 60.0, 30);
                }
                double escenaMs = (System.nanoTime() - inicio) / 300 / 1e6;
                inicio = System.nanoTime();
                for (int i = 0; i < 300; i++) {
                    Arte.fondo(g, mundo, 4 + i / 60.0);
                }
                double fondoMs = (System.nanoTime() - inicio) / 300 / 1e6;
                System.out.printf("%d px  %-8s fotograma %.2f ms  (solo fondo %.2f ms)%n", ancho, mundo, escenaMs,
                        fondoMs);
            }
            g.dispose();
        }
    }
}
