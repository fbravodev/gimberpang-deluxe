package gimberpang.juego;

import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;

/** Mueve todo lo que hay en la partida: héroe, arpones, esferas, naves y objetos. */
final class Fisica {

    private static final double ACELERACION_HIELO = 700;
    private static final double ALCANCE_IMAN = 220;
    private static final double VELOCIDAD_IMAN = 260;
    private static final double TIEMPO_APLASTADA = 0.15;
    private static final double VIDA_DORADA = 10;

    private final Partida p;

    Fisica(Partida p) {
        this.p = p;
    }

    /** Mueve todo un paso. Las esferas llevan su propio tiempo porque el reloj y la cámara lenta las frenan. */
    void mover(double dt, double dtEsferas, Controles c) {
        heroe(dt, c);
        disparar(c);
        for (int i = 0; i < p.arpones.size(); i++) {
            arpon(p.arpones.get(i), dt);
        }
        for (int i = 0; i < p.esferas.size(); i++) {
            esfera(p.esferas.get(i), dtEsferas);
        }
        for (int i = 0; i < p.naves.size(); i++) {
            nave(p.naves.get(i), dt);
        }
        for (int i = 0; i < p.objetos.size(); i++) {
            objeto(p.objetos.get(i), dt);
        }
    }

    /** Mueve al héroe. En el glaciar acelera y frena poco a poco. */
    void heroe(double dt, Controles c) {
        Heroe h = p.heroe;
        h.invulnerable = Math.max(0, h.invulnerable - dt);
        h.golpeado = Math.max(0, h.golpeado - dt);
        h.disparando = Math.max(0, h.disparando - dt);
        double deseada = ((c.derecha ? 1 : 0) - (c.izquierda ? 1 : 0)) * Heroe.VELOCIDAD;
        if (deseada != 0) {
            h.derecha = deseada > 0;
        }
        if (p.mundo == Mundo.GLACIAR) {
            double cambio = ACELERACION_HIELO * dt;
            h.vx += Math.max(-cambio, Math.min(cambio, deseada - h.vx));
        } else {
            h.vx = deseada;
        }
        h.x += h.vx * dt;
        if (h.x < Heroe.MEDIO_ANCHO) {
            h.x = Heroe.MEDIO_ANCHO;
            h.vx = 0;
        }
        if (h.x > Medidas.ANCHO - Heroe.MEDIO_ANCHO) {
            h.x = Medidas.ANCHO - Heroe.MEDIO_ANCHO;
            h.vx = 0;
        }
        h.estado = h.golpeado > 0 ? EstadoHeroe.GOLPEADO : h.disparando > 0 ? EstadoHeroe.DISPARANDO
                : Math.abs(h.vx) > 20 ? EstadoHeroe.CORRIENDO : EstadoHeroe.QUIETO;
    }

    /** Lanza un arpón si se ha pedido y cabe otro en pantalla. */
    private void disparar(Controles c) {
        int maximo = p.poderes.activo(TipoObjeto.DOBLE_ARPON) ? 2 : 1;
        if (!c.disparar || p.arpones.size() >= maximo) {
            return;
        }
        p.arpones.add(new Arpon(p.heroe.x, Medidas.SUELO - 24, p.poderes.activo(TipoObjeto.DISPARO_RAPIDO),
                p.poderes.activo(TipoObjeto.ARPON_ANCLA)));
        p.disparos++;
        p.heroe.disparando = 0.2;
        Sonido.efecto(Efecto.DISPARO);
    }

    private void arpon(Arpon a, double dt) {
        if (a.clavado >= 0) {
            a.clavado -= dt;
            a.vivo = a.clavado > 0;
            return;
        }
        a.yPunta -= a.velocidad * dt;
        if (a.yPunta <= Medidas.TECHO) {
            a.yPunta = Medidas.TECHO;
            a.clavado = a.ancla ? Arpon.TIEMPO_CLAVADO : 0;
            Sonido.efecto(Efecto.ARPON_TECHO);
            p.efectos.estallido(a.x, Medidas.TECHO, Color.WHITE, 4, 80);
        }
    }

    private void esfera(Esfera e, double dt) {
        if (e.congelada > 0) {
            e.congelada -= dt;
            return;
        }
        e.edad += dt;
        e.aplastada = Math.max(0, e.aplastada - dt);
        if (e.tipo != TipoEsfera.COMETA) {
            e.vy += p.gravedad() * dt;
        }
        e.x += e.vx * dt;
        e.y += e.vy * dt;
        e.giro += e.vx / e.radio * dt;
        for (Bloque b : p.bloques) {
            if (b.vivo) {
                rebotarEnBloque(e, b);
            }
        }
        if (e.x < e.radio) {
            e.x = e.radio;
            e.vx = Math.abs(e.vx);
        }
        if (e.x > Medidas.ANCHO - e.radio) {
            e.x = Medidas.ANCHO - e.radio;
            e.vx = -Math.abs(e.vx);
        }
        if (e.y < Medidas.TECHO + e.radio) {
            e.y = Medidas.TECHO + e.radio;
            e.vy = Math.abs(e.vy);
        }
        if (e.y > Medidas.SUELO - e.radio) {
            botarEnSuelo(e);
        }
        if (e.tipo == TipoEsfera.DORADA && e.edad > VIDA_DORADA) {
            e.rota = true;
            p.efectos.estallido(e.x, e.y, Color.YELLOW, 12, 120);
        }
    }

    /** Bote en el suelo: siempre a la misma altura según el tamaño. Los cometas solo rebotan. */
    private void botarEnSuelo(Esfera e) {
        e.y = Medidas.SUELO - e.radio;
        e.aplastada = TIEMPO_APLASTADA;
        e.vy = e.tipo == TipoEsfera.COMETA ? -Math.abs(e.vy) : -Math.sqrt(2 * p.gravedad() * e.alturaBote());
        if (e.vx == 0) {
            e.vx = (p.azar.nextBoolean() ? 1 : -1) * p.velocidadEsferas();
        }
    }

    /** Si la esfera se ha metido en el bloque, la saca y la hace rebotar por el lado más cercano. */
    private void rebotarEnBloque(Esfera e, Bloque b) {
        double cercanoX = Math.max(b.x, Math.min(b.x + b.ancho, e.x));
        double cercanoY = Math.max(b.y, Math.min(b.y + b.alto, e.y));
        double dx = e.x - cercanoX;
        double dy = e.y - cercanoY;
        if (dx * dx + dy * dy >= e.radio * e.radio) {
            return;
        }
        if (Math.abs(dx) > Math.abs(dy)) {
            e.x = cercanoX + Math.signum(dx) * e.radio;
            e.vx = Math.signum(dx) * Math.abs(e.vx);
        } else if (dy > 0) {
            e.y = cercanoY + e.radio;
            e.vy = Math.abs(e.vy);
        } else {
            e.y = cercanoY - e.radio;
            e.vy = -Math.abs(e.vy);
            e.aplastada = TIEMPO_APLASTADA;
        }
    }

    private void nave(Nave n, double dt) {
        n.edad += dt;
        n.x += n.direccion * n.velocidad() * dt;
        if (n.tipo == TipoNave.OVNI) {
            n.y = n.yBase + 22 * Math.sin(n.edad * 3);
            soltarEsferaDelOvni(n, dt);
        }
        if (n.x < -80 || n.x > Medidas.ANCHO + 80) {
            n.viva = false;
        }
    }

    /** En Difícil y Extremo el ovni deja caer una esfera pequeña cada 4 s. */
    private void soltarEsferaDelOvni(Nave n, double dt) {
        Dificultad dificultad = p.eleccion.dificultad();
        if (dificultad != Dificultad.DIFICIL && dificultad != Dificultad.EXTREMO) {
            return;
        }
        n.tiempoEsfera -= dt;
        if (n.tiempoEsfera <= 0 && n.x > 40 && n.x < Medidas.ANCHO - 40) {
            n.tiempoEsfera = 4;
            p.nueva(TipoEsfera.NORMAL, 0, n.x, n.y + 24, n.direccion);
        }
    }

    private void objeto(Objeto o, double dt) {
        o.edad += dt;
        if (o.enSuelo < 0) {
            o.y += Objeto.VELOCIDAD * dt;
            o.x += Math.cos(o.edad * 3) * 25 * dt;
            if (o.y >= Medidas.SUELO - Objeto.LADO / 2) {
                o.y = Medidas.SUELO - Objeto.LADO / 2;
                o.enSuelo = 0;
            }
        } else {
            o.enSuelo += dt;
            o.vivo = o.enSuelo < Objeto.TIEMPO_EN_SUELO;
        }
        double haciaHeroe = p.heroe.x - o.x;
        double distancia = Math.hypot(haciaHeroe, Medidas.SUELO - Heroe.ALTO / 2 - o.y);
        if (p.poderes.activo(TipoObjeto.IMAN) && distancia < ALCANCE_IMAN) {
            o.x += Math.signum(haciaHeroe) * Math.min(Math.abs(haciaHeroe), VELOCIDAD_IMAN * dt);
        }
        o.x = Math.max(Objeto.LADO / 2, Math.min(Medidas.ANCHO - Objeto.LADO / 2, o.x));
    }
}
