package gimberpang.juego;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.Medidas;
import gimberpang.comun.TipoBloque;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;

/** Resuelve los choques de la partida y lo que le pasa a una esfera al recibir un impacto. */
final class Choques {

    private static final double RADIO_BOMBA = 140;
    private static final double RETRASO_CADENA = 0.12;
    private static final double TIEMPO_CONGELADA = 2.5;
    private static final double SALTO_AL_DIVIDIR = 260;
    private static final double PODER_DE_NAVE = 0.35;

    private final Partida p;

    Choques(Partida p) {
        this.p = p;
    }

    /** Resuelve todos los choques de un paso. */
    void resolver(double dt) {
        for (int i = 0; i < p.esferas.size(); i++) {
            mecha(p.esferas.get(i), dt);
        }
        for (int i = 0; i < p.arpones.size(); i++) {
            arpon(p.arpones.get(i));
        }
        for (int i = 0; i < p.esferas.size(); i++) {
            heroeContraEsfera(p.esferas.get(i));
        }
        for (int i = 0; i < p.objetos.size(); i++) {
            heroeContraObjeto(p.objetos.get(i));
        }
    }

    /** Descuenta la gracia y la mecha de las bombas encendidas en cadena. */
    private void mecha(Esfera e, double dt) {
        e.gracia = Math.max(0, e.gracia - dt);
        if (e.rota || e.mecha < 0) {
            return;
        }
        e.mecha -= dt;
        if (e.mecha < 0) {
            romper(e);
        }
    }

    /** El arpón muere al tocar un bloque, una nave o una esfera. */
    private void arpon(Arpon a) {
        if (!a.vivo) {
            return;
        }
        for (Bloque b : p.bloques) {
            if (b.vivo && a.x >= b.x && a.x <= b.x + b.ancho && a.yPunta <= b.y + b.alto) {
                a.vivo = false;
                golpearBloque(b);
                return;
            }
        }
        for (Nave n : p.naves) {
            if (n.viva && Math.abs(n.x - a.x) < Nave.MEDIO_ANCHO && a.yPunta <= n.y + Nave.MEDIO_ALTO) {
                a.vivo = false;
                p.aciertos++;
                derribar(n);
                return;
            }
        }
        for (int i = 0; i < p.esferas.size(); i++) {
            Esfera e = p.esferas.get(i);
            if (!e.rota && e.tangible() && tocaCuerda(e, a)) {
                a.vivo = false;
                p.aciertos++;
                golpear(e);
                return;
            }
        }
    }

    /** La cuerda entera rompe: se mira la distancia de la esfera al tramo que va del suelo a la punta. */
    private boolean tocaCuerda(Esfera e, Arpon a) {
        double dx = e.x - a.x;
        double dy = Math.max(0, a.yPunta - e.y);
        return dx * dx + dy * dy < e.radio * e.radio;
    }

    private void golpearBloque(Bloque b) {
        if (b.tipo == TipoBloque.SOLIDO) {
            Sonido.efecto(Efecto.ARPON_TECHO);
            return;
        }
        b.vivo = false;
        Sonido.efecto(Efecto.BLOQUE_ROTO);
        p.efectos.estallido(b.x + b.ancho / 2, b.y + b.alto / 2, Arte.colorMundo(p.mundo), 14, 160);
    }

    private void derribar(Nave n) {
        n.viva = false;
        p.navesDerribadas++;
        p.sumarPuntos(n.puntos(), n.x, n.y);
        Sonido.efecto(Efecto.NAVE_DERRIBADA);
        p.efectos.estallido(n.x, n.y, Color.ORANGE, 24, 220);
        p.efectos.temblar(4);
        if (n.tipo == TipoNave.OVNI || p.azar.nextDouble() < PODER_DE_NAVE) {
            soltarPoder(n.x, n.y);
        }
    }

    private void heroeContraEsfera(Esfera e) {
        if (e.rota || !e.tangible() || !tocaHeroe(e)) {
            return;
        }
        if (p.poderes.activo(TipoObjeto.ESTRELLA)) {
            if (e.gracia <= 0) {
                golpear(e);
            }
        } else if (e.tipo != TipoEsfera.DORADA && p.heroe.invulnerable <= 0) {
            p.heroeGolpeado();
        }
    }

    /** Círculo de la esfera contra la caja de choque del héroe. */
    private boolean tocaHeroe(Esfera e) {
        double cercanoX = Math.max(p.heroe.x - Heroe.MEDIO_ANCHO, Math.min(p.heroe.x + Heroe.MEDIO_ANCHO, e.x));
        double cercanoY = Math.max(Medidas.SUELO - Heroe.ALTO, Math.min(Medidas.SUELO, e.y));
        double dx = e.x - cercanoX;
        double dy = e.y - cercanoY;
        return dx * dx + dy * dy < e.radio * e.radio;
    }

    private void heroeContraObjeto(Objeto o) {
        boolean cerca = Math.abs(o.x - p.heroe.x) < Heroe.MEDIO_ANCHO + Objeto.LADO / 2;
        if (o.vivo && cerca && o.y + Objeto.LADO / 2 > Medidas.SUELO - Heroe.ALTO) {
            o.vivo = false;
            p.recoger(o);
        }
    }

    /** Un impacto: le quita una vida a la esfera y, si era la última, la rompe. */
    void golpear(Esfera e) {
        e.vida--;
        e.gracia = 0.3;
        if (e.vida <= 0) {
            romper(e);
            return;
        }
        Sonido.efecto(Efecto.GOLPE_ACERO);
        p.efectos.estallido(e.x, e.y, Arte.color(e.tipo), 8, 140);
        boolean impactoPar = (e.vidaInicial - e.vida) % 2 == 0;
        if (e.tipo == TipoEsfera.REINA && impactoPar) {
            p.nueva(TipoEsfera.NORMAL, 1, e.x - e.radio / 2, e.y, -1).vy = -SALTO_AL_DIVIDIR;
            p.nueva(TipoEsfera.NORMAL, 1, e.x + e.radio / 2, e.y, 1).vy = -SALTO_AL_DIVIDIR;
        }
    }

    /** Rompe la esfera: puntos, lo propio de su tipo y, a veces, un poder. */
    private void romper(Esfera e) {
        e.rota = true;
        p.esferaRota(e);
        switch (e.tipo) {
            case BOMBA -> explotar(e);
            case DORADA -> monedas(e, 8);
            case REINA -> monedas(e, 12);
            case HIELO -> {
                congelar(e);
                dividir(e);
            }
            default -> dividir(e);
        }
        if (p.azar.nextDouble() < p.eleccion.dificultad().poder && poderesEnPantalla() < 2) {
            soltarPoder(e.x, e.y);
        }
    }

    /** Salen dos del tamaño inferior en sentidos opuestos; de la hidra, una tercera hacia arriba. */
    private void dividir(Esfera e) {
        if (e.tamano == 0) {
            return;
        }
        double separacion = Medidas.RADIOS[e.tamano - 1] / 2;
        p.nueva(e.tipo, e.tamano - 1, e.x - separacion, e.y, -1).vy = -SALTO_AL_DIVIDIR;
        p.nueva(e.tipo, e.tamano - 1, e.x + separacion, e.y, 1).vy = -SALTO_AL_DIVIDIR;
        if (e.tipo == TipoEsfera.HIDRA) {
            p.nueva(e.tipo, e.tamano - 1, e.x, e.y, 0).vy = -SALTO_AL_DIVIDIR * 1.5;
        }
    }

    /** La bomba da un impacto a las esferas cercanas y enciende las otras bombas. */
    private void explotar(Esfera bomba) {
        Sonido.efecto(Efecto.BOMBA);
        p.efectos.estallido(bomba.x, bomba.y, Color.ORANGE, 40, 320);
        p.efectos.temblar(10);
        p.efectos.pausar(0.08);
        int cantidad = p.esferas.size();
        for (int i = 0; i < cantidad; i++) {
            Esfera e = p.esferas.get(i);
            boolean alcanzada = Math.hypot(e.x - bomba.x, e.y - bomba.y) < RADIO_BOMBA + e.radio;
            if (e.rota || !e.tangible() || e.gracia > 0 || !alcanzada) {
                continue;
            }
            if (e.tipo == TipoEsfera.BOMBA) {
                e.mecha = e.mecha < 0 ? RETRASO_CADENA : e.mecha;
            } else {
                golpear(e);
            }
        }
    }

    private void congelar(Esfera hielo) {
        Sonido.efecto(Efecto.HIELO);
        for (Esfera e : p.esferas) {
            if (e != hielo) {
                e.congelada = TIEMPO_CONGELADA;
            }
        }
    }

    private void monedas(Esfera e, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            double x = Math.max(20, Math.min(Medidas.ANCHO - 20, e.x + (i - (cantidad - 1) / 2.0) * 30));
            p.objetos.add(new Objeto(TipoObjeto.MONEDA, x, e.y - p.azar.nextInt(50)));
        }
    }

    /** Dinamita: todas las esferas al tamaño 0; al acero y a la reina, un impacto. */
    void dinamita() {
        Sonido.efecto(Efecto.DINAMITA);
        p.efectos.temblar(12);
        p.efectos.destello = 0.8;
        int cantidad = p.esferas.size();
        for (int i = 0; i < cantidad; i++) {
            Esfera e = p.esferas.get(i);
            if (e.rota || e.tipo == TipoEsfera.DORADA) {
                continue;
            }
            if (e.tipo == TipoEsfera.ACERO || e.tipo == TipoEsfera.REINA) {
                golpear(e);
            } else {
                reventar(e);
            }
        }
    }

    /** Cambia una esfera por las pequeñas que saldrían de romperla del todo. */
    private void reventar(Esfera e) {
        if (e.tamano == 0) {
            return;
        }
        e.rota = true;
        p.efectos.estallido(e.x, e.y, Arte.color(e.tipo), 12, 200);
        int trozos = 1 << e.tamano;
        for (int i = 0; i < trozos; i++) {
            double x = e.x + (i - (trozos - 1) / 2.0) * e.radio / trozos * 2;
            p.nueva(e.tipo, 0, x, e.y, i % 2 == 0 ? -1 : 1).vy = -120 - 40 * i;
        }
    }

    private int poderesEnPantalla() {
        int cuenta = 0;
        for (Objeto o : p.objetos) {
            cuenta += o.vivo && o.esPoder() ? 1 : 0;
        }
        return cuenta;
    }

    private void soltarPoder(double x, double y) {
        int primero = TipoObjeto.MANZANA.ordinal() + 1;
        int elegido = primero + p.azar.nextInt(TipoObjeto.values().length - primero);
        p.objetos.add(new Objeto(TipoObjeto.values()[elegido], x, y));
    }
}
