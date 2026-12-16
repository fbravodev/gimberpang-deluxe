package gimberpang.pantallas;

import gimberpang.comun.Medidas;
import gimberpang.datos.Archivo;
import gimberpang.datos.Records;
import gimberpang.juego.Modo;
import gimberpang.motor.Motor;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Prueba sin ventana de los datos guardados y de todas las pantallas: carga
 * archivos rotos, recorre los menús con teclas y ratón simulados, juega una
 * contrarreloj hasta el final, guarda un récord y borra los datos. Falla
 * (código de salida 1) si salta una excepción o si algo no queda como debe.
 *
 * <p>Se ejecuta con
 * {@code java -Djava.awt.headless=true -cp out gimberpang.pantallas.PruebaPantallas}.</p>
 */
public final class PruebaPantallas {

    private static final BufferedImage IMAGEN = new BufferedImage(Medidas.ANCHO, Medidas.ALTO,
            BufferedImage.TYPE_INT_RGB);
    private static final Motor MOTOR = new Motor();

    private PruebaPantallas() {
    }

    /**
     * Lanza la prueba.
     *
     * @param args no se usan
     * @throws IOException si no se puede preparar la carpeta temporal
     */
    public static void main(String[] args) throws IOException {
        Path carpeta = Files.createTempDirectory("gimberpang-prueba");
        Archivo.usarCarpeta(carpeta);
        probarDatosRotos(carpeta);
        Files.delete(carpeta.resolve("records.txt"));
        Sesion sesion = new Sesion(MOTOR);
        MOTOR.cambiar(new PantallaPrincipal(sesion));
        avanzar(30);
        probarMenusDeJugar();
        probarPartidaYPausa();
        probarPantallasDeConsulta();
        probarOpciones(sesion);
        probarContrarrelojEntera(sesion, carpeta);
        probarBorrarYSalir(sesion);
        System.out.println("PRUEBA SUPERADA: datos y pantallas");
    }

    /** Con todos los archivos rotos, la sesión arranca con los valores por defecto y lo poco que valga. */
    private static void probarDatosRotos(Path carpeta) throws IOException {
        Files.write(carpeta.resolve("opciones.txt"), new byte[] {(byte) 0xFF, (byte) 0xFE, 0, 12, (byte) 0xC3});
        Files.write(carpeta.resolve("records.txt"), List.of("basura", "AVENTURA;ANA;mil;2;NORMAL;2026-01-01",
                "AVENTURA;ANA;500;2;NORMAL;2026-01-01", "NADA;ANA;500;2;NORMAL;2026-01-01", ";;;;;",
                "AVENTURA;ANA;-5;2;NORMAL;2026-01-01", "RETO_DEL_DIA;ANA;900;2;NORMAL;1999-01-01"));
        Files.write(carpeta.resolve("historial.txt"), List.of("x;y;z", "2026-01-01;AVENTURA;FACIL;10;1;30",
                "2026-01-01;AVENTURA;IMPOSIBLE;10;1;30"));
        Files.write(carpeta.resolve("totales.txt"), List.of("partidas=-4", "segundos=muchos", "esferas=12"));
        Files.write(carpeta.resolve("progreso.txt"), List.of("mundo=99"));
        Sesion rota = new Sesion(new Motor());
        exigir(rota.opciones.nombre.equals("JUGADOR") && rota.opciones.volumenMusica == 0.6, "opciones rotas");
        exigir(rota.records.lista(Modo.AVENTURA).size() == 1 && rota.records.mejor(Modo.AVENTURA) == 500,
                "récords rotos");
        exigir(rota.records.lista(Modo.RETO_DEL_DIA).isEmpty(), "el reto de otro día sigue en la tabla");
        exigir(rota.historial.lista().size() == 1, "historial roto");
        exigir(rota.historial.totalPartidas == 0 && rota.historial.totalEsferas == 12, "totales rotos");
        exigir(rota.progreso.mundo == 5, "progreso roto");
        Files.write(carpeta.resolve("opciones.txt"), List.of("musica=7", "efectos=NaN", "nombre=;;;"));
        rota.opciones.cargar();
        exigir(rota.opciones.volumenMusica == 0.6 && rota.opciones.volumenEfectos == 0.8, "volumen imposible");
        exigir(rota.opciones.nombre.equals("JUGADOR"), "nombre vacío");
        for (String archivo : List.of("opciones.txt", "historial.txt", "totales.txt", "progreso.txt")) {
            Files.delete(carpeta.resolve(archivo));
        }
    }

    private static void probarMenusDeJugar() {
        pulsar(KeyEvent.VK_ENTER);
        estoyEn(PantallaModo.class);
        pulsar(KeyEvent.VK_ESCAPE);
        estoyEn(PantallaPrincipal.class);
        pulsar(KeyEvent.VK_ENTER);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        estoyEn(PantallaPersonaje.class);
        pulsar(KeyEvent.VK_ESCAPE);
        estoyEn(PantallaModo.class);
        pulsar(KeyEvent.VK_ENTER);
        estoyEn(PantallaDificultad.class);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        estoyEn(PantallaPersonaje.class);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaMundo.class);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaMundo.class);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        estoyEn(PantallaPartida.class);
    }

    private static void probarPartidaYPausa() {
        MOTOR.entrada().teclaPulsada(KeyEvent.VK_RIGHT);
        for (int i = 0; i < 20; i++) {
            pulsar(KeyEvent.VK_SPACE);
        }
        MOTOR.entrada().teclaSoltada(KeyEvent.VK_RIGHT);
        estoyEn(PantallaPartida.class);
        pulsar(KeyEvent.VK_P);
        estoyEn(PantallaPausa.class);
        pulsar(KeyEvent.VK_ENTER);
        estoyEn(PantallaPartida.class);
        MOTOR.focoPerdido();
        avanzar(5);
        estoyEn(PantallaPausa.class);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaOpciones.class);
        pulsar(KeyEvent.VK_ESCAPE);
        estoyEn(PantallaPausa.class);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        estoyEn(PantallaPartida.class);
        pulsar(KeyEvent.VK_ESCAPE);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        estoyEn(PantallaPrincipal.class);
    }

    private static void probarPantallasDeConsulta() {
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaRecords.class);
        pulsar(KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT);
        clic(600, 110);
        pulsar(KeyEvent.VK_ESCAPE);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaHistorial.class);
        pulsar(KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, KeyEvent.VK_ENTER);
        estoyEn(PantallaPrincipal.class);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaAyuda.class);
        pulsar(KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT);
        clic(100, 505);
        estoyEn(PantallaPrincipal.class);
    }

    private static void probarOpciones(Sesion sesion) {
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaOpciones.class);
        pulsar(KeyEvent.VK_LEFT, KeyEvent.VK_DOWN, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT, KeyEvent.VK_RIGHT);
        exigir(Math.abs(sesion.opciones.volumenMusica - 0.5) < 1e-9, "la música no baja");
        exigir(sesion.opciones.volumenEfectos == 0, "los efectos no dan la vuelta");
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        exigir(MOTOR.pantallaCompleta(), "no se pide pantalla completa");
        pulsar(KeyEvent.VK_F11);
        exigir(!MOTOR.pantallaCompleta(), "F11 no quita la pantalla completa");
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        escribir("\b\b\b\b\b\b\b\bmía 2!");
        pulsar(KeyEvent.VK_M, KeyEvent.VK_ENTER);
        exigir(sesion.opciones.nombre.equals("MÍA 2"), "nombre mal escrito: " + sesion.opciones.nombre);
        pulsar(KeyEvent.VK_ESCAPE);
        estoyEn(PantallaPrincipal.class);
        exigir(new Sesion(new Motor()).opciones.nombre.equals("MÍA 2"), "las opciones no se guardan");
    }

    /** Juega una contrarreloj sin parar de moverse y disparar hasta que se acaba el tiempo. */
    private static void probarContrarrelojEntera(Sesion sesion, Path carpeta) {
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_ENTER);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        pulsar(KeyEvent.VK_ENTER);
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaPartida.class);
        for (int i = 0; MOTOR.pantalla() instanceof PantallaPartida && i < 60 * 60 * 20; i++) {
            int rumbo = i / 8 % 2 == 0 ? KeyEvent.VK_D : KeyEvent.VK_A;
            MOTOR.entrada().teclaPulsada(rumbo);
            pulsar(KeyEvent.VK_W);
            MOTOR.entrada().teclaSoltada(rumbo);
        }
        estoyEn(PantallaFin.class);
        exigir(sesion.historial.lista().size() == 1 && sesion.historial.totalPartidas == 1, "la partida no se apunta");
        int puntos = sesion.historial.lista().get(0).puntos();
        exigir(puntos > 0, "una contrarreloj entera disparando no da puntos");
        escribir("\b\b\b\b\bANA");
        pulsar(KeyEvent.VK_ENTER);
        exigir(sesion.records.mejor(Modo.CONTRARRELOJ) == puntos, "el récord no se apunta");
        exigir(sesion.records.lista(Modo.CONTRARRELOJ).get(0).nombre().equals("ANA"), "el nombre del récord no es ANA");
        exigir(Files.exists(carpeta.resolve("records.txt")), "los récords no se guardan");
        Records guardados = new Records();
        guardados.cargar();
        exigir(guardados.mejor(Modo.CONTRARRELOJ) == puntos, "los récords no se leen igual que se guardan");
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaPrincipal.class);
    }

    private static void probarBorrarYSalir(Sesion sesion) {
        pulsar(KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        estoyEn(PantallaOpciones.class);
        pulsar(KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_ENTER, KeyEvent.VK_ENTER);
        exigir(sesion.records.mejor(Modo.CONTRARRELOJ) > 0, "«No, volver» ha borrado los datos");
        pulsar(KeyEvent.VK_ENTER, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER);
        exigir(sesion.records.mejor(Modo.CONTRARRELOJ) == 0 && sesion.historial.lista().isEmpty(), "no se borra");
        exigir(sesion.opciones.nombre.equals("JUGADOR"), "las opciones no vuelven a su valor");
        pulsar(KeyEvent.VK_ESCAPE);
        estoyEn(PantallaPrincipal.class);
        clic(480, 474);
        exigir(MOTOR.cerrado(), "el botón Salir no cierra");
    }

    // ------------------------------------------------------------ utilidades

    /** Pulsa y suelta cada tecla, deja pasar los fundidos y dibuja la pantalla. */
    private static void pulsar(int... teclas) {
        for (int tecla : teclas) {
            MOTOR.entrada().teclaPulsada(tecla);
            MOTOR.paso();
            MOTOR.entrada().teclaSoltada(tecla);
            avanzar(1);
        }
    }

    private static void escribir(String texto) {
        for (char c : texto.toCharArray()) {
            MOTOR.entrada().caracterEscrito(c);
        }
        avanzar(1);
    }

    private static void clic(double x, double y) {
        MOTOR.entrada().ratonMovido(x, y);
        MOTOR.paso();
        MOTOR.entrada().ratonPulsado(x, y);
        avanzar(1);
    }

    /** Avanza los pasos pedidos y, además, los que dure el fundido a la pantalla siguiente. */
    private static void avanzar(int pasos) {
        Graphics2D g = IMAGEN.createGraphics();
        for (int i = 0; i < pasos; i++) {
            MOTOR.paso();
        }
        Object antes = MOTOR.pantalla();
        for (int i = 0; i < 16 && MOTOR.pantalla() == antes; i++) {
            MOTOR.paso();
        }
        MOTOR.dibujar(g);
        g.dispose();
    }

    private static void estoyEn(Class<?> pantalla) {
        exigir(pantalla.isInstance(MOTOR.pantalla()),
                "debería estar en " + pantalla.getSimpleName() + " y estoy en " + MOTOR.pantalla().getClass().getSimpleName());
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            System.err.println("PRUEBA FALLIDA: " + mensaje);
            System.exit(1);
        }
    }
}
