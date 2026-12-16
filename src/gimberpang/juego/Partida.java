package gimberpang.juego;

import gimberpang.arte.Arte;
import gimberpang.audio.Sonido;
import gimberpang.comun.Efecto;
import gimberpang.comun.EstadoHeroe;
import gimberpang.comun.Medidas;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoObjeto;

import java.awt.Color;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Una partida entera: lo que hay en el campo, las reglas de cada modo, los
 * puntos y el paso de una fase a otra. No sabe nada de ventanas ni de teclas:
 * recibe los {@link Controles} de cada paso, así que también la puede jugar
 * el jugador automático de las pruebas.
 */
public final class Partida {

    /** Momentos por los que pasa una partida. */
    enum Fase {
        /** Cartel de entrada del nivel. */
        CARTEL,
        /** Cuenta atrás 3-2-1. */
        CUENTA_ATRAS,
        /** Se juega. */
        JUGANDO,
        /** Recuento del bonus de tiempo. */
        NIVEL_SUPERADO,
        /** Cartel final antes de salir. */
        FINAL,
        /** Ya no pasa nada más. */
        TERMINADA
    }

    static final int VIDAS_MAXIMAS = 6;
    static final double TIEMPO_COMBO = 2;
    static final int MULTIPLICADOR_MAXIMO = 8;
    static final double DURACION_CARTEL = 1.6;
    static final double PASO_CUENTA = 0.6;
    static final double TIEMPO_BAJO = 10;

    private static final double DURACION_FINAL = 2.2;
    /** Hueco que el héroe tumbado necesita hasta cada pared para no salirse de la pantalla. */
    private static final double MARGEN_CAIDO = 64;
    private static final double TIEMPO_CONTRARRELOJ = 90;
    private static final double TIEMPO_DE_REGALO = 30;
    private static final double GRAVEDAD = 900;
    private static final double GRAVEDAD_ESPACIO = 500;
    private static final double VELOCIDAD_ESFERAS = 140;
    private static final double VELOCIDAD_COMETA = 134;
    private static final int[] PUNTOS_POR_TAMANO = {200, 150, 100, 50};
    private static final int PUNTOS_POR_SEGUNDO = 10;
    private static final Color AMARILLO = new Color(255, 220, 80);
    private static final Color ROJO = new Color(255, 90, 90);
    private static final Color VERDE = new Color(120, 240, 140);

    final Eleccion eleccion;
    final Random azar;
    final int record;
    final Heroe heroe = new Heroe();
    final List<Esfera> esferas = new ArrayList<>();
    final List<Arpon> arpones = new ArrayList<>();
    final List<Nave> naves = new ArrayList<>();
    final List<Objeto> objetos = new ArrayList<>();
    final List<Bloque> bloques = new ArrayList<>();
    final Poderes poderes = new Poderes();
    final Efectos efectos = new Efectos();
    final Choques choques = new Choques(this);
    private final Fisica fisica = new Fisica(this);
    private final Generador generador;

    Fase fase = Fase.CARTEL;
    double tiempoFase;
    Mundo mundo;
    int nivel;
    int vidas;
    int puntos;
    int combo;
    double tiempoCombo;
    /** Segundos que quedan (Aventura y Contrarreloj). */
    double tiempo;
    /** Segundos desde que se creó la partida; anima los dibujos. */
    double reloj;
    /** Segundos jugados de verdad. */
    double duracion;
    int esferasRotas;
    int mejorCombo;
    int disparos;
    int aciertos;
    int navesDerribadas;
    boolean recordBatido;
    boolean victoria;
    String aviso = "";
    double tiempoAviso;
    int bonusSegundos;
    int bonusContado;
    private int cuenta;

    /**
     * Crea una partida lista para empezar.
     *
     * @param eleccion lo que ha elegido el jugador
     * @param semilla  semilla del azar; con la misma, salen las mismas cosas
     * @param record   mejor puntuación guardada en ese modo (0 si no hay)
     */
    public Partida(Eleccion eleccion, long semilla, int record) {
        this.eleccion = eleccion;
        this.azar = new Random(semilla);
        this.record = record;
        this.generador = new Generador(this);
        mundo = eleccion.mundo();
        nivel = eleccion.nivel();
        vidas = eleccion.modo() == Modo.CONTRARRELOJ ? 0 : eleccion.dificultad().vidas;
        tiempo = eleccion.modo() == Modo.CONTRARRELOJ ? TIEMPO_CONTRARRELOJ : 0;
        prepararNivel();
    }

    /**
     * Calcula la semilla del reto del día: la misma para todos en una fecha.
     *
     * @return la fecha de hoy como número (año, mes y día seguidos)
     */
    public static long semillaDelDia() {
        LocalDate hoy = LocalDate.now();
        return hoy.getYear() * 10000L + hoy.getMonthValue() * 100L + hoy.getDayOfMonth();
    }

    /**
     * Avanza un paso.
     *
     * @param dt duración del paso en segundos
     * @param c  lo que quiere hacer el jugador
     */
    public void actualizar(double dt, Controles c) {
        reloj += dt;
        tiempoAviso = Math.max(0, tiempoAviso - dt);
        efectos.actualizar(dt);
        if (efectos.micropausa > 0) {
            return;
        }
        tiempoFase += dt;
        switch (fase) {
            case CARTEL -> {
                if (tiempoFase >= DURACION_CARTEL) {
                    cambiarFase(Fase.CUENTA_ATRAS);
                }
            }
            case CUENTA_ATRAS -> contarAtras(dt, c);
            case JUGANDO -> jugar(dt, c);
            case NIVEL_SUPERADO -> contarBonus(c);
            case FINAL -> {
                if (tiempoFase >= DURACION_FINAL) {
                    cambiarFase(Fase.TERMINADA);
                }
            }
            case TERMINADA -> {
            }
        }
    }

    /**
     * Dice si la partida ha terminado del todo.
     *
     * @return true si ya se puede pasar a la pantalla de fin
     */
    public boolean terminada() {
        return fase == Fase.TERMINADA;
    }

    /**
     * Devuelve el resultado de la partida.
     *
     * @return el resumen con puntos y estadísticas
     */
    public Resumen resumen() {
        int nivelTotal = eleccion.modo() == Modo.AVENTURA ? mundo.ordinal() * Niveles.POR_MUNDO + nivel : nivel;
        return new Resumen(eleccion.modo(), eleccion.dificultad(), puntos, nivelTotal, esferasRotas, mejorCombo,
                disparos, aciertos, navesDerribadas, (int) duracion, victoria);
    }

    /**
     * Devuelve el mundo en el que se está jugando.
     *
     * @return el mundo actual
     */
    public Mundo mundo() {
        return mundo;
    }

    /**
     * Dice si el nivel actual es el de un jefe.
     *
     * @return true en el quinto nivel de cada mundo de la aventura
     */
    public boolean jefe() {
        return eleccion.modo() == Modo.AVENTURA && nivel == Niveles.POR_MUNDO;
    }

    /**
     * Devuelve lo que eligió el jugador al empezar.
     *
     * @return la elección
     */
    public Eleccion eleccion() {
        return eleccion;
    }

    // ------------------------------------------------------------ fases

    private void cambiarFase(Fase nueva) {
        fase = nueva;
        tiempoFase = 0;
        cuenta = 0;
    }

    /** Vacía el campo y coloca lo que toca: el nivel de la aventura o la primera oleada. */
    private void prepararNivel() {
        esferas.clear();
        arpones.clear();
        naves.clear();
        objetos.clear();
        bloques.clear();
        switch (eleccion.modo()) {
            case AVENTURA -> {
                Nivel disposicion = Niveles.de(mundo, nivel);
                tiempo = disposicion.tiempo;
                for (Nivel.EsferaInicial e : disposicion.esferas) {
                    nueva(e.tipo(), e.tamano(), e.x(), e.y(), e.direccion());
                }
                for (Nivel.BloqueInicial b : disposicion.bloques) {
                    bloques.add(new Bloque(b.tipo(), b.x(), b.y(), b.ancho(), Nivel.ALTO_BLOQUE));
                }
            }
            case SUPERVIVENCIA, RETO_DEL_DIA -> generador.oleada(nivel);
            case CONTRARRELOJ -> generador.oleada(nivel + 2);
        }
    }

    /** Suenan el 3, el 2 y el 1; el héroe ya se puede mover, pero no disparar. */
    private void contarAtras(double dt, Controles c) {
        fisica.heroe(dt, c);
        if (cuenta < 3 && tiempoFase >= cuenta * PASO_CUENTA) {
            cuenta++;
            Sonido.efecto(Efecto.CUENTA_ATRAS);
        }
        if (tiempoFase >= 3 * PASO_CUENTA) {
            cambiarFase(Fase.JUGANDO);
            Sonido.efecto(Efecto.YA);
        }
    }

    private void jugar(double dt, Controles c) {
        duracion += dt;
        poderes.actualizar(dt);
        double dtEsferas = poderes.activo(TipoObjeto.RELOJ) ? 0 : poderes.activo(TipoObjeto.CAMARA_LENTA) ? dt * 0.4 : dt;
        fisica.mover(dt, dtEsferas, c);
        choques.resolver(dt);
        generador.actualizar(dt);
        if (tiempoCombo > 0) {
            tiempoCombo -= dt;
            combo = tiempoCombo > 0 ? combo : 0;
        }
        esferas.removeIf(e -> e.rota);
        arpones.removeIf(a -> !a.vivo);
        naves.removeIf(n -> !n.viva);
        objetos.removeIf(o -> !o.vivo);
        bloques.removeIf(b -> !b.vivo);
        if (fase == Fase.JUGANDO) {
            aplicarReglas(dt);
        }
    }

    /** Lo propio de cada modo: el tiempo, las oleadas y cuándo se acaba el nivel. */
    private void aplicarReglas(double dt) {
        switch (eleccion.modo()) {
            case AVENTURA -> {
                descontarTiempo(dt);
                if (tiempo <= 0) {
                    tiempo = TIEMPO_DE_REGALO;
                    avisar("¡SE ACABÓ EL TIEMPO!");
                    danar();
                }
                if (fase == Fase.JUGANDO && hostiles() == 0) {
                    superarNivel();
                }
            }
            case SUPERVIVENCIA, RETO_DEL_DIA -> {
                if (hostiles() == 0) {
                    siguienteOleada(nivel + 1);
                }
            }
            case CONTRARRELOJ -> {
                descontarTiempo(dt);
                if (tiempo <= 0) {
                    tiempo = 0;
                    heroe.estado = EstadoHeroe.VICTORIA;
                    cambiarFase(Fase.FINAL);
                } else if (hostiles() == 0) {
                    siguienteOleada(nivel + 3);
                }
            }
        }
    }

    /** Baja el tiempo y avisa cada segundo cuando queda poco. */
    private void descontarTiempo(double dt) {
        boolean cambiaElSegundo = Math.ceil(tiempo) != Math.ceil(tiempo - dt);
        tiempo -= dt;
        if (tiempo > 0 && tiempo < TIEMPO_BAJO && cambiaElSegundo) {
            Sonido.efecto(Efecto.TIEMPO_BAJO);
        }
    }

    /** Sube de nivel en los modos por oleadas. El mundo cambia cada 3 oleadas. */
    private void siguienteOleada(int tamanoOleada) {
        nivel++;
        Mundo nuevo = Mundo.values()[(nivel - 1) / 3 % Mundo.values().length];
        if (nuevo != mundo) {
            mundo = nuevo;
            efectos.destello = 0.6;
        }
        generador.oleada(tamanoOleada);
        avisar("OLEADA " + nivel);
        Sonido.efecto(Efecto.NIVEL_SUPERADO);
    }

    private void superarNivel() {
        if (!jefe()) {
            Sonido.efecto(Efecto.NIVEL_SUPERADO);
        }
        esferas.clear();
        arpones.clear();
        heroe.vx = 0;
        heroe.estado = EstadoHeroe.VICTORIA;
        bonusSegundos = (int) tiempo;
        bonusContado = 0;
        cambiarFase(Fase.NIVEL_SUPERADO);
    }

    /** Recuento animado: cada segundo que sobra da puntos. Disparar lo salta. */
    private void contarBonus(Controles c) {
        if (tiempoFase < 0.8) {
            return;
        }
        if (bonusContado < bonusSegundos) {
            int ritmo = c.disparar ? bonusSegundos : Math.max(1, bonusSegundos / 60);
            int segundos = Math.min(ritmo, bonusSegundos - bonusContado);
            bonusContado += segundos;
            sumar(segundos * PUNTOS_POR_SEGUNDO);
            tiempoFase = 0.8;
            if (bonusContado % 3 == 0) {
                Sonido.efecto(Efecto.MENU_MOVER);
            }
        } else if (tiempoFase >= 2.4 || c.disparar) {
            pasarDeNivel();
        }
    }

    private void pasarDeNivel() {
        if (nivel < Niveles.POR_MUNDO) {
            nivel++;
        } else if (mundo.ordinal() < Mundo.values().length - 1) {
            mundo = Mundo.values()[mundo.ordinal() + 1];
            nivel = 1;
        } else {
            victoria = true;
            efectos.confeti();
            cambiarFase(Fase.FINAL);
            return;
        }
        prepararNivel();
        cambiarFase(Fase.CARTEL);
    }

    // ------------------------------------------------------------ lo que pasa en el campo

    /**
     * Crea una esfera y la mete en el campo, siempre dentro de la zona de juego.
     * El sentido es 1 (derecha), -1 (izquierda) o 0 (recta).
     */
    Esfera nueva(TipoEsfera tipo, int tamano, double x, double y, int direccion) {
        Esfera e = new Esfera(tipo, tamano, x, y);
        e.x = Math.max(e.radio, Math.min(Medidas.ANCHO - e.radio, x));
        e.y = Math.max(Medidas.TECHO + e.radio, Math.min(Medidas.SUELO - e.radio, y));
        e.vida = switch (tipo) {
            case ACERO -> 2;
            case REINA -> 6 + 2 * (mundo.ordinal() + 1);
            default -> 1;
        };
        e.vidaInicial = e.vida;
        switch (tipo) {
            case COMETA -> {
                e.vx = direccion * VELOCIDAD_COMETA * factorVelocidad();
                e.vy = VELOCIDAD_COMETA * factorVelocidad();
            }
            case GOMA -> e.vx = direccion * velocidadEsferas() * 1.3;
            case REINA -> e.vx = direccion * velocidadEsferas() * 0.65;
            default -> e.vx = direccion * velocidadEsferas();
        }
        esferas.add(e);
        return e;
    }

    /** Apunta una esfera rota: combo, puntos, tiempo extra en contrarreloj, sonido y partículas. */
    void esferaRota(Esfera e) {
        esferasRotas++;
        combo++;
        tiempoCombo = TIEMPO_COMBO;
        mejorCombo = Math.max(mejorCombo, combo);
        int base = switch (e.tipo) {
            case DORADA -> 2000;
            case REINA -> 5000;
            case ACERO -> PUNTOS_POR_TAMANO[e.tamano] * 2;
            default -> PUNTOS_POR_TAMANO[e.tamano];
        };
        sumarPuntos(base, e.x, e.y);
        if (eleccion.modo() == Modo.CONTRARRELOJ) {
            tiempo += e.tamano == 0 ? 1 : 0.5;
        }
        Sonido.efecto(e.tamano >= 2 ? Efecto.POP_GRANDE : e.tamano == 1 ? Efecto.POP_MEDIANA : Efecto.POP_PEQUENA);
        if (combo >= 2) {
            Sonido.efecto(Efecto.COMBO, Math.min(2.0, 1 + (combo - 1) * 0.07));
        }
        efectos.estallido(e.x, e.y, Arte.color(e.tipo), 8 + e.tamano * 6, 120 + e.tamano * 50);
        if (e.tamano >= 2) {
            efectos.pausar(0.04);
        }
        if (e.tipo == TipoEsfera.REINA) {
            Sonido.efecto(Efecto.JEFE_DERROTADO);
            efectos.estallido(e.x, e.y, Color.WHITE, 60, 400);
            efectos.temblar(14);
            efectos.pausar(0.2);
            efectos.destello = 0.8;
        }
    }

    /** Suma puntos con el combo, el poder de puntos dobles y la dificultad, y los enseña flotando. */
    void sumarPuntos(int base, double x, double y) {
        int doble = poderes.activo(TipoObjeto.PUNTOS_X2) ? 2 : 1;
        int total = (int) Math.round(base * multiplicador() * doble * eleccion.dificultad().puntos);
        sumar(total);
        efectos.texto("+" + total, x, y, 14f + Math.min(10, total / 200f), AMARILLO);
    }

    /** Suma puntos tal cual y celebra si se bate el récord. */
    private void sumar(int cantidad) {
        puntos += cantidad;
        if (!recordBatido && record > 0 && puntos > record) {
            recordBatido = true;
            efectos.confeti();
            avisar("¡NUEVO RÉCORD!");
            Sonido.efecto(Efecto.RECORD);
        }
    }

    /** El héroe ha tocado una esfera: el escudo aguanta un golpe; si no, daño. */
    void heroeGolpeado() {
        if (!poderes.activo(TipoObjeto.ESCUDO)) {
            danar();
            return;
        }
        poderes.quitar(TipoObjeto.ESCUDO);
        heroe.invulnerable = 1;
        Sonido.efecto(Efecto.ESCUDO_ROTO);
        efectos.estallido(heroe.x, Medidas.SUELO - Heroe.ALTO / 2, Color.CYAN, 16, 200);
    }

    /** Quita una vida (o 5 s en contrarreloj), corta el combo y da 2 s de invulnerabilidad. */
    private void danar() {
        combo = 0;
        tiempoCombo = 0;
        heroe.invulnerable = 2;
        heroe.golpeado = 0.5;
        efectos.temblar(8);
        efectos.pausar(0.12);
        efectos.estallido(heroe.x, Medidas.SUELO - Heroe.ALTO / 2, ROJO, 14, 180);
        if (eleccion.modo() == Modo.CONTRARRELOJ) {
            tiempo = Math.max(0, tiempo - 5);
            efectos.texto("-5 s", heroe.x, Medidas.SUELO - 80, 22f, ROJO);
            Sonido.efecto(Efecto.DANO);
            return;
        }
        vidas--;
        if (vidas > 0) {
            Sonido.efecto(Efecto.DANO);
            return;
        }
        Sonido.efecto(Efecto.MUERTE);
        heroe.estado = EstadoHeroe.CAIDO;
        heroe.x = Math.max(MARGEN_CAIDO, Math.min(Medidas.ANCHO - MARGEN_CAIDO, heroe.x));
        cambiarFase(Fase.FINAL);
    }

    /** El héroe recoge un objeto: puntos, vida o poder. */
    void recoger(Objeto o) {
        double y = Medidas.SUELO - 80;
        if (o.puntos() > 0) {
            sumarPuntos(o.puntos(), o.x, y);
            Sonido.efecto(Efecto.RECOGER_FRUTA);
        } else if (o.tipo == TipoObjeto.MANZANA) {
            recogerManzana(o.x, y);
        } else {
            poderes.activar(o.tipo);
            efectos.texto("¡" + Textos.nombre(o.tipo).toUpperCase() + "!", o.x, y, 18f, VERDE);
            Sonido.efecto(Efecto.RECOGER_PODER);
            usarPoderInstantaneo(o.tipo);
        }
    }

    /** La manzana da una vida; con las vidas llenas, 1000 puntos; en contrarreloj, 5 s. */
    private void recogerManzana(double x, double y) {
        Sonido.efecto(Efecto.VIDA_EXTRA);
        if (eleccion.modo() == Modo.CONTRARRELOJ) {
            tiempo += 5;
            efectos.texto("+5 s", x, y, 22f, VERDE);
        } else if (vidas < VIDAS_MAXIMAS) {
            vidas++;
            efectos.texto("+1 VIDA", x, y, 22f, VERDE);
        } else {
            sumarPuntos(1000, x, y);
        }
    }

    private void usarPoderInstantaneo(TipoObjeto tipo) {
        if (tipo == TipoObjeto.DINAMITA) {
            choques.dinamita();
        }
        if (tipo == TipoObjeto.RELOJ || tipo == TipoObjeto.CAMARA_LENTA) {
            Sonido.efecto(Efecto.RELOJ);
        }
    }

    // ------------------------------------------------------------ consultas

    /** Multiplicador del combo: sube uno cada 3 esferas seguidas, hasta 8. */
    int multiplicador() {
        return Math.min(MULTIPLICADOR_MAXIMO, 1 + combo / 3);
    }

    double gravedad() {
        return mundo == Mundo.ESPACIO ? GRAVEDAD_ESPACIO : GRAVEDAD;
    }

    double velocidadEsferas() {
        return VELOCIDAD_ESFERAS * factorVelocidad();
    }

    /** La dificultad y, en los modos por oleadas, un 2 % más por oleada hasta un 30 %. */
    private double factorVelocidad() {
        double porOleada = porOleadas() ? Math.min(0.3, 0.02 * (nivel - 1)) : 0;
        return eleccion.dificultad().velocidad * (1 + porOleada);
    }

    /** Dice si el modo va por oleadas sin fin (Supervivencia y Reto del día). */
    boolean porOleadas() {
        return eleccion.modo() == Modo.SUPERVIVENCIA || eleccion.modo() == Modo.RETO_DEL_DIA;
    }

    /** Esferas que hay que romper: todas menos la dorada. */
    int hostiles() {
        int cuenta = 0;
        for (Esfera e : esferas) {
            cuenta += e.tipo == TipoEsfera.DORADA ? 0 : 1;
        }
        return cuenta;
    }

    private void avisar(String texto) {
        aviso = texto;
        tiempoAviso = 1.8;
    }
}
