package gimberpang.juego;

import gimberpang.arte.Arte;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.time.LocalDate;

/** Dibuja una partida entera usando solo {@link Arte}: campo, efectos, marcador y carteles. */
public final class PintorPartida {

    private static final Color BLANCO = Color.WHITE;
    private static final Color AMARILLO = new Color(255, 220, 80);
    private static final Color CIAN = new Color(140, 230, 255);
    private static final Color ROJO = new Color(255, 90, 90);
    private static final Color HIELO = new Color(170, 230, 255);
    private static final double CENTRO_X = Medidas.ANCHO / 2.0;
    private static final double X_RELOJ = 468;

    private PintorPartida() {
    }

    /**
     * Dibuja la partida.
     *
     * @param g dónde se dibuja
     * @param p la partida
     */
    public static void dibujar(Graphics2D g, Partida p) {
        double t = p.reloj;
        AffineTransform sinTemblor = g.getTransform();
        temblar(g, p.efectos.temblor, t);
        Arte.fondo(g, p.mundo, t);
        for (Bloque b : p.bloques) {
            Arte.bloque(g, b.tipo, p.mundo, b.x, b.y, b.ancho, b.alto);
        }
        sombras(g, p);
        for (Objeto o : p.objetos) {
            objeto(g, o, t);
        }
        for (Nave n : p.naves) {
            Arte.nave(g, n.tipo, n.direccion > 0, n.x, n.y, t);
        }
        for (Arpon a : p.arpones) {
            Arte.arpon(g, a.tipo, a.x, a.yPunta, Medidas.SUELO, t);
        }
        for (Esfera e : p.esferas) {
            esfera(g, e, t);
        }
        heroe(g, p, t);
        p.efectos.dibujar(g);
        g.setTransform(sinTemblor);
        if (p.efectos.destello > 0) {
            Arte.destello(g, CENTRO_X, Medidas.ALTO / 2.0, Medidas.ANCHO, BLANCO, p.efectos.destello);
        }
        marcador(g, p, t);
        carteles(g, p);
    }

    // ------------------------------------------------------------ campo

    /**
     * Mueve el lienzo para el temblor de pantalla. Lo amplía lo justo desde
     * el centro para que el fondo siga tapando los bordes mientras se mueve.
     */
    private static void temblar(Graphics2D g, double temblor, double t) {
        if (temblor <= 0) {
            return;
        }
        double centroY = Medidas.ALTO / 2.0;
        double ampliacion = 1 + 2 * temblor / Medidas.ALTO;
        g.translate(CENTRO_X + Math.sin(t * 90) * temblor, centroY + Math.cos(t * 70) * temblor);
        g.scale(ampliacion, ampliacion);
        g.translate(-CENTRO_X, -centroY);
    }

    private static void sombras(Graphics2D g, Partida p) {
        for (Esfera e : p.esferas) {
            sombra(g, e.x, e.radio, Medidas.SUELO - e.y - e.radio);
        }
        for (Objeto o : p.objetos) {
            sombra(g, o.x, Objeto.LADO / 2, Medidas.SUELO - o.y - Objeto.LADO / 2);
        }
        sombra(g, p.heroe.x, 20, 0);
    }

    /** Sombra aplastada en el suelo: más pequeña y más clara cuanto más alto está lo que la hace. */
    private static void sombra(Graphics2D g, double x, double radio, double altura) {
        double cercania = 1 - Math.min(1, altura / 400) * 0.6;
        AffineTransform vieja = g.getTransform();
        g.translate(x, Medidas.SUELO + 5);
        g.scale(1, 0.22);
        Arte.destello(g, 0, 0, radio * cercania, Color.BLACK, 0.35 * cercania);
        g.setTransform(vieja);
    }

    /** Los objetos parpadean cuando están a punto de desaparecer. */
    private static void objeto(Graphics2D g, Objeto o, double t) {
        boolean seVa = o.enSuelo > Objeto.TIEMPO_EN_SUELO - Objeto.TIEMPO_PARPADEO;
        if (!seVa || parpadeo(t)) {
            Arte.objeto(g, o.tipo, o.x, o.y, Objeto.LADO, t);
        }
    }

    /** La esfera se aplasta un poco al botar; el fantasma intangible casi no se ve y parpadea antes de volver. */
    private static void esfera(Graphics2D g, Esfera e, double t) {
        boolean seVa = e.tipo == TipoEsfera.DORADA && e.edad > 8 && !parpadeo(t);
        boolean vuelve = e.aPuntoDeVolver() && parpadeo(t);
        double alfa = seVa ? 0.3 : e.tangible() ? 1 : vuelve ? 0.6 : 0.25;
        double aplastamiento = 0.12 * e.aplastada / 0.15;
        AffineTransform vieja = g.getTransform();
        g.translate(e.x, e.y + e.radio);
        g.scale(1 + aplastamiento, 1 - aplastamiento);
        Arte.esfera(g, e.tipo, 0, -e.radio, e.radio, e.giro, e.dano(), alfa);
        g.setTransform(vieja);
        if (e.congelada > 0) {
            Arte.destello(g, e.x, e.y, e.radio * 1.1, HIELO, 0.45);
        }
        if (e.mecha >= 0) {
            Arte.destello(g, e.x, e.y, e.radio * 1.3, BLANCO, 0.6);
        }
    }

    /** El héroe parpadea mientras es invulnerable; el escudo y la estrella se ven alrededor. */
    private static void heroe(Graphics2D g, Partida p, double t) {
        Heroe h = p.heroe;
        double cy = Medidas.SUELO - Medidas.HEROE_ALTO / 2.0;
        if (p.poderes.activo(TipoObjeto.ESTRELLA)) {
            for (int i = 0; i < 6; i++) {
                double angulo = t * 5 + i * Math.PI / 3;
                Arte.destello(g, h.x + Math.cos(angulo) * 34, cy + Math.sin(angulo) * 38, 7, AMARILLO, 0.9);
            }
        }
        if (h.invulnerable <= 0 || h.estado == EstadoHeroe.CAIDO || parpadeo(t)) {
            Arte.heroe(g, p.eleccion.aspecto(), h.estado, h.derecha, h.x, Medidas.SUELO, t);
        }
        if (p.poderes.activo(TipoObjeto.ESCUDO)) {
            Arte.escudo(g, h.x, cy, 42, t);
        }
    }

    private static boolean parpadeo(double t) {
        return (int) (t * 12) % 2 == 0;
    }

    // ------------------------------------------------------------ marcador

    private static void marcador(Graphics2D g, Partida p, double t) {
        Arte.panel(g, 6, 4, Medidas.ANCHO - 12, 40);
        Arte.texto(g, String.valueOf(p.puntos), 20, 33, 24f, BLANCO, Arte.IZQUIERDA);
        Arte.texto(g, "RÉCORD " + Math.max(p.record, p.puntos), 150, 21, 12f, AMARILLO, Arte.IZQUIERDA);
        Arte.texto(g, textoNivel(p), 150, 37, 13f, CIAN, Arte.IZQUIERDA);
        int huecos = Math.max(p.vidas, p.eleccion.dificultad().vidas);
        for (int i = 0; i < huecos && p.eleccion.modo() != Modo.CONTRARRELOJ; i++) {
            Arte.corazon(g, 300 + i * 22, 24, 18, i < p.vidas);
        }
        reloj(g, p, t);
        if (p.combo >= 2) {
            Arte.texto(g, "COMBO " + p.combo + "  x" + p.multiplicador(), 516, 24, 15f, AMARILLO, Arte.IZQUIERDA);
            barra(g, 516, 30, 110, 7, p.tiempoCombo / Partida.TIEMPO_COMBO, t);
        }
        double x = Medidas.ANCHO - 28;
        for (TipoObjeto tipo : TipoObjeto.values()) {
            if (p.poderes.activo(tipo)) {
                Arte.objeto(g, tipo, x, 19, 22, t);
                barra(g, x - 14, 33, 28, 7, p.poderes.fraccion(tipo), t);
                x -= 33;
            }
        }
    }

    /** El tiempo que queda (o el jugado, en los modos sin límite), en rojo y latiendo si queda poco. */
    private static void reloj(Graphics2D g, Partida p, double t) {
        if (p.porOleadas()) {
            Arte.texto(g, Textos.tiempo((int) p.duracion), X_RELOJ, 33, 22f, BLANCO, Arte.CENTRO);
            return;
        }
        boolean bajo = p.tiempo < Partida.TIEMPO_BAJO;
        float tamano = bajo ? 24f + 4f * (float) Math.abs(Math.sin(t * 6)) : 22f;
        Arte.texto(g, Textos.tiempo((int) Math.ceil(p.tiempo)), X_RELOJ, 33, tamano, bajo ? ROJO : BLANCO, Arte.CENTRO);
    }

    private static String textoNivel(Partida p) {
        if (p.eleccion.modo() == Modo.AVENTURA) {
            return "MUNDO " + (p.mundo.ordinal() + 1) + " · NIVEL " + p.nivel;
        }
        return "OLEADA " + p.nivel;
    }

    /** Barra de tiempo: un panel de fondo y, encima, un botón encendido con la parte que queda. */
    private static void barra(Graphics2D g, double x, double y, double ancho, double alto, double fraccion, double t) {
        Arte.panel(g, x, y, ancho, alto);
        if (ancho * fraccion >= alto) {
            Arte.boton(g, "", x, y, ancho * fraccion, alto, true, t);
        }
    }

    // ------------------------------------------------------------ carteles

    private static void carteles(Graphics2D g, Partida p) {
        switch (p.fase) {
            case CARTEL -> {
                Arte.panel(g, 220, 190, 520, 120);
                Arte.titulo(g, tituloCartel(p), CENTRO_X, 245, 36f, AMARILLO);
                Arte.texto(g, subtituloCartel(p), CENTRO_X, 285, 20f, BLANCO, Arte.CENTRO);
            }
            case CUENTA_ATRAS -> {
                double parte = p.tiempoFase / Partida.PASO_CUENTA;
                float tamano = (float) (140 - 50 * (parte - Math.floor(parte)));
                Arte.titulo(g, String.valueOf(3 - (int) parte), CENTRO_X, 310, tamano, BLANCO);
            }
            case JUGANDO -> {
                if (p.tiempoFase < 0.6) {
                    Arte.titulo(g, "¡YA!", CENTRO_X, 310, 110f, AMARILLO);
                }
            }
            case NIVEL_SUPERADO -> {
                Arte.panel(g, 240, 150, 480, 210);
                Arte.titulo(g, p.jefe() ? "¡JEFE DERROTADO!" : "¡NIVEL SUPERADO!", CENTRO_X, 205, 36f, AMARILLO);
                Arte.texto(g, "Tiempo que sobra: " + (p.bonusSegundos - p.bonusContado) + " s", CENTRO_X, 250, 20f,
                        BLANCO, Arte.CENTRO);
                Arte.texto(g, "Bonus de tiempo: +" + p.bonusContado * 10, CENTRO_X, 285, 24f, CIAN, Arte.CENTRO);
                Arte.texto(g, "Puntos: " + p.puntos, CENTRO_X, 330, 24f, BLANCO, Arte.CENTRO);
            }
            case FINAL -> {
                Arte.panel(g, 200, 200, 560, 110);
                Arte.titulo(g, tituloFinal(p), CENTRO_X, 275, 60f, p.heroe.estado == EstadoHeroe.CAIDO ? ROJO : AMARILLO);
            }
            case TERMINADA -> {
            }
        }
        if (p.tiempoAviso > 0) {
            Arte.titulo(g, p.aviso, CENTRO_X, 140, 34f, AMARILLO);
        }
    }

    private static String tituloCartel(Partida p) {
        return switch (p.eleccion.modo()) {
            case AVENTURA -> "MUNDO " + (p.mundo.ordinal() + 1) + " · NIVEL " + p.nivel;
            case SUPERVIVENCIA -> "SUPERVIVENCIA";
            case CONTRARRELOJ -> "CONTRARRELOJ";
            case RETO_DEL_DIA -> "RETO DEL DÍA";
        };
    }

    private static String subtituloCartel(Partida p) {
        return switch (p.eleccion.modo()) {
            case AVENTURA -> p.jefe() ? "¡Jefe: la Reina!" : Textos.nombre(p.mundo);
            case SUPERVIVENCIA -> "Aguanta todo lo que puedas";
            case CONTRARRELOJ -> "Haz todos los puntos que puedas en 90 segundos";
            case RETO_DEL_DIA -> "La partida del " + LocalDate.now();
        };
    }

    private static String tituloFinal(Partida p) {
        if (p.victoria) {
            return "¡VICTORIA!";
        }
        return p.eleccion.modo() == Modo.CONTRARRELOJ ? "¡TIEMPO!" : "GAME OVER";
    }
}
