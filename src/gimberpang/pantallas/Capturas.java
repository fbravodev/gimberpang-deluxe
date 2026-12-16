package gimberpang.pantallas;

import gimberpang.comun.Aspecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.datos.Archivo;
import gimberpang.datos.Puntuacion;
import gimberpang.juego.Dificultad;
import gimberpang.juego.Eleccion;
import gimberpang.juego.Escenas;
import gimberpang.juego.Modo;
import gimberpang.juego.Partida;
import gimberpang.juego.PintorPartida;
import gimberpang.juego.Resumen;
import gimberpang.motor.Motor;
import gimberpang.motor.Pantalla;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import javax.imageio.ImageIO;

/**
 * Herramienta sin ventana que pinta cada pantalla y varias situaciones de
 * partida en PNG dentro de {@code out/capturas/}, para revisarlas a
 * ojo. Usa una carpeta de datos temporal con récords e historial de ejemplo.
 *
 * <p>Se ejecuta con
 * {@code java -Djava.awt.headless=true -cp out gimberpang.pantallas.Capturas}.</p>
 */
public final class Capturas {

    private static final File CARPETA = new File("out/capturas");
    private static final Motor MOTOR = new Motor();

    private Capturas() {
    }

    /**
     * Genera todas las capturas.
     *
     * @param args no se usan
     * @throws IOException si no se puede escribir alguna imagen
     */
    public static void main(String[] args) throws IOException {
        Archivo.usarCarpeta(Files.createTempDirectory("gimberpang-capturas"));
        Files.createDirectories(CARPETA.toPath());
        Sesion sesion = new Sesion(MOTOR);
        ponerDatosDeEjemplo(sesion);
        pantallas(sesion);
        partidas();
        System.out.println("Capturas en " + CARPETA.getPath());
    }

    private static void ponerDatosDeEjemplo(Sesion sesion) {
        String hoy = LocalDate.now().toString();
        for (int i = 0; i < 10; i++) {
            sesion.records.agregar(Modo.AVENTURA, new Puntuacion(i % 2 == 0 ? "FERRAN" : "WWWWWWWWWWWW", 987650 - i * 91230,
                    30 - i * 3, Dificultad.values()[i % 4], hoy));
        }
        sesion.records.agregar(Modo.SUPERVIVENCIA, new Puntuacion("NOVA", 45200, 7, Dificultad.NORMAL, hoy));
        for (int i = 0; i < 23; i++) {
            sesion.historial.agregar(new Resumen(Modo.values()[i % 4], Dificultad.values()[i % 4], 1000 + i * 7350,
                    1 + i, 40 + i, 5 + i, 100, 60, i % 3, 45 + i * 17, false));
        }
        sesion.progreso.mundo = 3;
    }

    private static void pantallas(Sesion sesion) throws IOException {
        Eleccion aventura = new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.GIMBER, Mundo.CIUDAD, 2);
        capturar("01-menu-principal", new PantallaPrincipal(sesion));
        capturar("02-elegir-modo", new PantallaModo(sesion));
        capturar("03-elegir-dificultad", new PantallaDificultad(sesion, Modo.AVENTURA));
        capturar("04-elegir-personaje", new PantallaPersonaje(sesion, Modo.AVENTURA, Dificultad.NORMAL));
        capturar("05-elegir-mundo", new PantallaMundo(sesion, Dificultad.NORMAL, Aspecto.NOVA), KeyEvent.VK_DOWN,
                KeyEvent.VK_DOWN);
        capturar("06-elegir-mundo-bloqueado", new PantallaMundo(sesion, Dificultad.NORMAL, Aspecto.NOVA), KeyEvent.VK_UP,
                KeyEvent.VK_UP);
        PantallaPartida partida = new PantallaPartida(sesion, aventura);
        capturar("07-partida-cartel", partida);
        capturar("08-pausa", partida, KeyEvent.VK_P);
        capturar("09-fin-con-nombre", new PantallaFin(sesion,
                new Resumen(Modo.AVENTURA, Dificultad.DIFICIL, 1234560, 14, 321, 27, 400, 262, 9, 754, false), aventura));
        capturar("10-fin-sin-record", new PantallaFin(sesion,
                new Resumen(Modo.AVENTURA, Dificultad.NORMAL, 1200, 2, 9, 3, 40, 12, 0, 48, false), aventura));
        capturar("11-fin-victoria", new PantallaFin(sesion,
                new Resumen(Modo.AVENTURA, Dificultad.FACIL, 54320, 30, 800, 40, 900, 700, 20, 1500, true), aventura));
        capturar("12-records", new PantallaRecords(sesion));
        capturar("13-records-reto-vacio", new PantallaRecords(sesion), KeyEvent.VK_LEFT);
        capturar("14-historial", new PantallaHistorial(sesion));
        capturar("15-historial-ultima-pagina", new PantallaHistorial(sesion), KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT);
        capturar("16-ayuda-controles", new PantallaAyuda(sesion));
        capturar("17-ayuda-esferas", new PantallaAyuda(sesion), KeyEvent.VK_RIGHT);
        capturar("18-ayuda-fruta", new PantallaAyuda(sesion), KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT);
        capturar("19-ayuda-poderes", new PantallaAyuda(sesion), KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT);
        capturar("20-ayuda-naves", new PantallaAyuda(sesion), KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT,
                KeyEvent.VK_RIGHT);
        PantallaOpciones opciones = new PantallaOpciones(sesion, new PantallaPrincipal(sesion));
        capturar("21-opciones", opciones, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN);
        capturar("22-opciones-borrar", opciones, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
    }

    private static void partidas() throws IOException {
        Eleccion playa = new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.GIMBER, Mundo.PLAYA, 1);
        capturar("30-cuenta-atras", Escenas.jugada(playa, 2.2));
        capturar("31-ya", Escenas.jugada(playa, 3.6));
        for (Mundo mundo : Mundo.values()) {
            Eleccion eleccion = new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.values()[mundo.ordinal() % 3], mundo,
                    4);
            capturar("4" + mundo.ordinal() + "-nivel-4-" + mundo.name().toLowerCase(), Escenas.jugada(eleccion, 8));
        }
        capturar("50-jefe", Escenas.jugada(new Eleccion(Modo.AVENTURA, Dificultad.NORMAL, Aspecto.NOVA, Mundo.VOLCAN, 5), 9));
        capturar("51-supervivencia", Escenas.jugada(
                new Eleccion(Modo.SUPERVIVENCIA, Dificultad.NORMAL, Aspecto.BOLT, Mundo.PLAYA, 1), 14));
        capturar("52-nivel-superado", Escenas.nivelSuperado());
        capturar("53-tiempo-bajo", Escenas.tiempoBajo());
        capturar("54-game-over", Escenas.gameOver());
        capturar("55-muestrario-ciudad", Escenas.muestrario(Mundo.CIUDAD));
        capturar("56-muestrario-glaciar", Escenas.muestrario(Mundo.GLACIAR));
    }

    /** Abre una pantalla, pulsa las teclas que se digan y guarda cómo queda. */
    private static void capturar(String nombre, Pantalla pantalla, int... teclas) throws IOException {
        MOTOR.cambiarYa(pantalla);
        avanzar(30);
        for (int tecla : teclas) {
            MOTOR.entrada().teclaPulsada(tecla);
            MOTOR.paso();
            MOTOR.entrada().teclaSoltada(tecla);
            avanzar(5);
        }
        BufferedImage imagen = new BufferedImage(Medidas.ANCHO, Medidas.ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        MOTOR.dibujar(g);
        g.dispose();
        ImageIO.write(imagen, "png", new File(CARPETA, nombre + ".png"));
    }

    /** Guarda cómo se ve una partida. */
    private static void capturar(String nombre, Partida partida) throws IOException {
        capturar(nombre, new Pantalla() {
            @Override
            public void actualizar(double dt) {
            }

            @Override
            public void dibujar(Graphics2D g) {
                PintorPartida.dibujar(g, partida);
            }

            @Override
            public void alPerderFoco() {
            }
        });
    }

    private static void avanzar(int pasos) {
        for (int i = 0; i < pasos; i++) {
            MOTOR.paso();
        }
    }
}
