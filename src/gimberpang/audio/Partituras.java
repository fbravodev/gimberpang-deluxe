package gimberpang.audio;

import static gimberpang.audio.Onda.CUADRADA;
import static gimberpang.audio.Onda.PULSO;
import static gimberpang.audio.Onda.PULSO_FINO;
import static gimberpang.audio.Onda.RUIDO;
import static gimberpang.audio.Onda.TRIANGULO;
import static gimberpang.audio.Toque.GOLPE;
import static gimberpang.audio.Toque.NOTA;
import static gimberpang.audio.Toque.SUAVE;

import gimberpang.comun.Musica;

/**
 * Las músicas del juego, compuestas para él. Todas se escriben igual: cada
 * voz es un texto con la notación de {@link Frase}, un compás por línea, y
 * las partes que se repiten se guardan en una variable y se vuelven a usar.
 * Cada voz se añade con (onda, toque, volumen, eco, texto).
 */
final class Partituras {

    private Partituras() {
    }

    /**
     * Da la partitura de una música.
     *
     * @param musica la música (no vale {@link Musica#NINGUNA})
     * @return su partitura
     */
    static Partitura crear(Musica musica) {
        return switch (musica) {
            case MENU -> menu();
            case JUEGO_ALEGRE -> juegoAlegre();
            case JUEGO_INTENSO -> juegoIntenso();
            case JUEGO_MISTERIO -> juegoMisterio();
            case JEFE -> jefe();
            case FIN -> fin();
            case NINGUNA -> throw new IllegalArgumentException("El silencio no tiene partitura");
        };
    }

    /**
     * Menú: do mayor, tranquila y pegadiza. 16 compases: A, A', B y A''.
     * Acordes: Do Lam Fa Sol | Do Lam Fa Sol | Fa Mim Rem Sol | Do Lam Fa-Sol Do.
     */
    private static Partitura menu() {
        String melodiaInicio =
                  "mi5:3 sol5:3 do6:2 si5:2 la5:2 sol5:4 | "
                + "la5:3 do6:3 mi6:2 re6:2 do6:2 la5:4 | ";
        String melodiaA = melodiaInicio
                + "fa5:3 la5:3 do6:2 re6:2 do6:2 la5:4 | "
                + "sol5:3 si5:3 re6:2 mi6:2 re6:2 si5:2 sol5:2 | ";
        String melodiaA2 =
                  "mi5:3 sol5:3 do6:2 mi6:4 re6:2 do6:2 | "
                + "do6:3 la5:3 mi5:2 la5:4 do6:2 mi6:2 | "
                + "fa6:3 mi6:3 re6:2 do6:2 la5:2 fa5:2 la5:2 | "
                + "sol5:4 si5:4 re6:6 -:2 | ";
        String melodiaB =
                  "la5:6 do6:2 fa6:6 mi6:2 | "
                + "sol5:6 si5:2 mi6:6 re6:2 | "
                + "fa5:6 la5:2 re6:4 do6:2 la5:2 | "
                + "si5:4 re6:4 sol6:4 fa6:2 re6:2 | ";
        String melodiaA3 = melodiaInicio
                + "fa5:2 la5:2 do6:2 fa6:2 sol6:2 fa6:2 re6:2 si5:2 | "
                + "do6:6 sol5:2 mi5:2 sol5:2 do6:4 | ";

        String arpegioDo = "do4+mi4+sol4+mi4:16 | ";
        String arpegioLam = "la3+do4+mi4+do4:16 | ";
        String arpegioFa = "fa3+la3+do4+la3:16 | ";
        String arpegioSol = "sol3+si3+re4+si3:16 | ";
        String arpegioMim = "mi3+sol3+si3+sol3:16 | ";
        String arpegioRem = "re3+fa3+la3+fa3:16 | ";
        String arpegioFaSol = "fa3+la3+do4+la3:8 sol3+si3+re4+si3:8 | ";
        String arpegioA = arpegioDo + arpegioLam + arpegioFa + arpegioSol;

        String bajoDo = "do2:3 do2:1 do3:2 sol2:2 do2:3 do2:1 sol2:2 do3:2 | ";
        String bajoLam = "la2:3 la2:1 la3:2 mi3:2 la2:3 la2:1 mi3:2 la3:2 | ";
        String bajoFa = "fa2:3 fa2:1 fa3:2 do3:2 fa2:3 fa2:1 do3:2 fa3:2 | ";
        String bajoSol = "sol2:3 sol2:1 sol3:2 re3:2 sol2:3 sol2:1 re3:2 sol3:2 | ";
        String bajoMim = "mi2:3 mi2:1 mi3:2 si2:2 mi2:3 mi2:1 si2:2 mi3:2 | ";
        String bajoRem = "re2:3 re2:1 re3:2 la2:2 re2:3 re2:1 la2:2 re3:2 | ";
        String bajoFaSol = "fa2:3 fa2:1 fa3:2 do3:2 sol2:3 sol2:1 re3:2 sol3:2 | ";
        String bajoA = bajoDo + bajoLam + bajoFa + bajoSol;

        String ritmo = "b:2 h:2 c:2 h:2 b:2 b:2 c:2 h:2 | ";
        String redoble = "b:2 h:2 c:2 h:2 b:2 c:1 c:1 c:2 c:1 c:1 | ";
        String bateria = ritmo.repeat(7) + redoble;

        return new Partitura(112, "do re mi fa sol la si")
                .voz(PULSO, NOTA, 0.50, 0.30, melodiaA + melodiaA2 + melodiaB + melodiaA3)
                .voz(CUADRADA, GOLPE, 0.28, 0.00, arpegioA + arpegioA
                        + arpegioFa + arpegioMim + arpegioRem + arpegioSol
                        + arpegioDo + arpegioLam + arpegioFaSol + arpegioDo)
                .voz(TRIANGULO, NOTA, 0.60, 0.00, bajoA + bajoA
                        + bajoFa + bajoMim + bajoRem + bajoSol
                        + bajoDo + bajoLam + bajoFaSol + bajoDo)
                .voz(RUIDO, GOLPE, 0.40, 0.00, bateria + bateria);
    }

    /**
     * Mundos PLAYA y BOSQUE: sol mayor, saltarina. 24 compases: A, A', B (8), C y A'.
     * Acordes: Sol Re Mim Do | Sol Re Mim Do-Re | Do Re Sim Mim Do Re Sol Sol-Re | Mim Do Sol Re.
     */
    private static Partitura juegoAlegre() {
        String melodiaInicio = "re5:2 sol5:2 si5:2 sol5:1 la5:1 si5:4 re6:4 | ";
        String melodiaA = melodiaInicio
                + "la5:2 re6:2 fa#6:2 re6:1 mi6:1 fa#6:4 la5:4 | "
                + "sol5:2 si5:2 mi6:2 si5:2 sol6:3 fa#6:3 mi6:2 | "
                + "mi6:2 do6:2 sol5:2 do6:2 mi6:2 re6:2 do6:2 la5:2 | ";
        String melodiaA2 = melodiaInicio
                + "la5:2 re6:2 fa#6:2 la6:2 sol6:2 fa#6:2 mi6:2 re6:2 | "
                + "mi6:3 sol6:3 mi6:2 si5:4 sol5:2 si5:2 | "
                + "do6:2 mi6:2 sol6:4 fa#6:2 re6:2 la5:4 | ";
        String melodiaB =
                  "mi6:6 re6:2 do6:4 sol5:4 | "
                + "fa#5:2 la5:2 re6:6 mi6:2 fa#6:4 | "
                + "re6:6 do6:2 si5:4 fa#5:4 | "
                + "sol5:2 si5:2 mi6:6 re6:2 si5:4 | "
                + "do6:2 mi6:2 sol6:4 mi6:2 do6:2 mi6:4 | "
                + "re6:2 fa#6:2 la6:4 fa#6:2 re6:2 fa#6:4 | "
                + "sol6:3 re6:3 si5:2 sol5:3 si5:3 re6:2 | "
                + "sol6:4 -:2 re6:2 mi6:2 fa#6:2 sol6:2 la6:2 | ";
        String melodiaC =
                  "si5:1 si5:1 -:2 si5:2 sol5:2 mi5:4 sol5:2 si5:2 | "
                + "do6:1 do6:1 -:2 do6:2 sol5:2 mi5:4 sol5:2 do6:2 | "
                + "re6:1 re6:1 -:2 re6:2 si5:2 sol5:4 si5:2 re6:2 | "
                + "fa#6:2 mi6:2 re6:2 la5:2 fa#5:2 la5:2 re6:2 fa#6:2 | ";

        String arpegioSol = "sol3+si3+re4:16 | ";
        String arpegioRe = "fa#3+la3+re4:16 | ";
        String arpegioMim = "mi3+sol3+si3:16 | ";
        String arpegioDo = "mi3+sol3+do4:16 | ";
        String arpegioSim = "fa#3+si3+re4:16 | ";
        String arpegioDoRe = "mi3+sol3+do4:8 fa#3+la3+re4:8 | ";
        String arpegioSolRe = "sol3+si3+re4:8 fa#3+la3+re4:8 | ";
        String arpegioA = arpegioSol + arpegioRe + arpegioMim + arpegioDo;
        String arpegioA2 = arpegioSol + arpegioRe + arpegioMim + arpegioDoRe;

        String bajoSol = "sol2:2 sol3:2 sol2:2 sol3:2 sol2:2 sol3:2 re3:2 sol3:2 | ";
        String bajoRe = "re2:2 re3:2 re2:2 re3:2 re2:2 re3:2 la2:2 re3:2 | ";
        String bajoMim = "mi2:2 mi3:2 mi2:2 mi3:2 mi2:2 mi3:2 si2:2 mi3:2 | ";
        String bajoDo = "do2:2 do3:2 do2:2 do3:2 do2:2 do3:2 sol2:2 do3:2 | ";
        String bajoSim = "si2:2 si3:2 si2:2 si3:2 si2:2 si3:2 fa#3:2 si3:2 | ";
        String bajoDoRe = "do2:2 do3:2 do2:2 do3:2 re2:2 re3:2 re2:2 re3:2 | ";
        String bajoSolRe = "sol2:2 sol3:2 sol2:2 sol3:2 re2:2 re3:2 re2:2 re3:2 | ";
        String bajoA = bajoSol + bajoRe + bajoMim + bajoDo;
        String bajoA2 = bajoSol + bajoRe + bajoMim + bajoDoRe;

        String ritmo = "b:2 h:2 c:2 h:2 b:2 b:2 c:2 h:1 h:1 | ";
        String redoble = "b:2 h:2 c:2 h:2 b:1 b:1 c:2 c:1 c:1 c:1 c:1 | ";
        String bateria = ritmo.repeat(3) + redoble;

        return new Partitura(138, "sol la si do re mi fa#")
                .voz(PULSO, NOTA, 0.50, 0.25, melodiaA + melodiaA2 + melodiaB + melodiaC + melodiaA2)
                .voz(CUADRADA, GOLPE, 0.28, 0.00, arpegioA + arpegioA2
                        + arpegioDo + arpegioRe + arpegioSim + arpegioMim
                        + arpegioDo + arpegioRe + arpegioSol + arpegioSolRe
                        + arpegioMim + arpegioDo + arpegioSol + arpegioRe
                        + arpegioA2)
                .voz(TRIANGULO, NOTA, 0.60, 0.00, bajoA + bajoA2
                        + bajoDo + bajoRe + bajoSim + bajoMim
                        + bajoDo + bajoRe + bajoSol + bajoSolRe
                        + bajoMim + bajoDo + bajoSol + bajoRe
                        + bajoA2)
                .voz(RUIDO, GOLPE, 0.45, 0.00, bateria.repeat(6));
    }

    /**
     * Mundos CIUDAD y VOLCAN: mi menor, rápida y con empuje. 24 compases: A, A', B (8), C y A'.
     * Acordes: Mim Do Re Mim | Mim Do Re Sim | Do Re Mim Mim Do Re Sim Sim | Mim Mim Do Re.
     */
    private static Partitura juegoIntenso() {
        String melodiaInicio =
                  "mi4:2 mi4:1 sol4:1 si4:2 mi4:2 la4:2 sol4:2 fa#4:2 mi4:2 | "
                + "mi4:2 mi4:1 sol4:1 do5:2 mi4:2 si4:2 la4:2 sol4:2 mi4:2 | ";
        String melodiaA = melodiaInicio
                + "fa#4:2 fa#4:1 la4:1 re5:2 fa#4:2 do5:2 si4:2 la4:2 fa#4:2 | "
                + "sol4:2 si4:2 mi5:4 re5:2 si4:2 sol4:2 si4:2 | ";
        String melodiaA2 = melodiaInicio
                + "re5:2 re5:1 fa#5:1 la5:2 re5:2 sol5:2 fa#5:2 mi5:2 re5:2 | "
                + "si4:2 re5:2 fa#5:4 mi5:1 re5:1 si4:2 fa#4:4 | ";
        String melodiaB =
                  "sol5:6 mi5:2 do5:4 mi5:4 | "
                + "la5:6 fa#5:2 re5:4 fa#5:4 | "
                + "si5:4 sol5:2 mi5:2 si4:4 mi5:2 sol5:2 | "
                + "fa#5:2 sol5:2 fa#5:2 mi5:2 re5:2 mi5:2 si4:4 | "
                + "do5:2 mi5:2 sol5:2 mi5:2 do5:2 mi5:2 sol5:4 | "
                + "re5:2 fa#5:2 la5:2 fa#5:2 re5:2 fa#5:2 la5:4 | "
                + "si5:3 la5:3 fa#5:2 re5:3 fa#5:3 la5:2 | "
                + "si4:1 re5:1 fa#5:1 si5:1 fa#5:1 re5:1 si4:1 re5:1 fa#5:2 re5:2 si4:4 | ";
        String melodiaC =
                  "mi4:1 -:1 mi4:1 -:1 mi4:2 sol4:2 -:4 si4:2 la4:2 | "
                + "mi4:1 -:1 mi4:1 -:1 mi4:2 sol4:2 -:4 re5:2 si4:2 | "
                + "mi4:1 -:1 mi4:1 -:1 mi4:2 sol4:2 -:4 do5:2 si4:2 | "
                + "fa#4:2 la4:2 re5:2 fa#5:2 la5:2 fa#5:2 re5:2 la4:2 | ";

        String arpegioMim = "mi3+sol3+si3:16 | ";
        String arpegioDo = "mi3+sol3+do4:16 | ";
        String arpegioRe = "fa#3+la3+re4:16 | ";
        String arpegioSim = "fa#3+si3+re4:16 | ";
        String arpegioCalla = "-:16 | ";
        String arpegioA2 = arpegioMim + arpegioDo + arpegioRe + arpegioSim;

        String bajoMim = "mi2:1 mi2:1 mi3:2 mi2:1 mi2:1 mi3:2 mi2:1 mi2:1 mi3:2 mi2:2 mi3:2 | ";
        String bajoDo = "do2:1 do2:1 do3:2 do2:1 do2:1 do3:2 do2:1 do2:1 do3:2 do2:2 do3:2 | ";
        String bajoRe = "re2:1 re2:1 re3:2 re2:1 re2:1 re3:2 re2:1 re2:1 re3:2 re2:2 re3:2 | ";
        String bajoSim = "si2:1 si2:1 si3:2 si2:1 si2:1 si3:2 si2:1 si2:1 si3:2 si2:2 si3:2 | ";
        String bajoA2 = bajoMim + bajoDo + bajoRe + bajoSim;

        String ritmo = "b:2 h:1 h:1 c:2 h:2 b:1 b:1 h:2 c:2 h:1 h:1 | ";
        String redoble = "b:2 h:1 h:1 c:2 h:2 b:1 b:1 c:1 c:1 c:2 c:1 c:1 | ";
        String bateria = ritmo.repeat(3) + redoble;

        return new Partitura(152, "mi fa# sol la si do re")
                .voz(PULSO_FINO, NOTA, 0.50, 0.20, melodiaA + melodiaA2 + melodiaB + melodiaC + melodiaA2)
                .voz(PULSO, GOLPE, 0.28, 0.00, arpegioMim + arpegioDo + arpegioRe + arpegioMim
                        + arpegioA2
                        + arpegioDo + arpegioRe + arpegioMim + arpegioMim
                        + arpegioDo + arpegioRe + arpegioSim + arpegioSim
                        + arpegioCalla.repeat(3) + arpegioRe
                        + arpegioA2)
                .voz(CUADRADA, NOTA, 0.28, 0.00, bajoMim + bajoDo + bajoRe + bajoMim
                        + bajoA2
                        + bajoDo + bajoRe + bajoMim + bajoMim
                        + bajoDo + bajoRe + bajoSim + bajoSim
                        + bajoMim + bajoMim + bajoDo + bajoRe
                        + bajoA2)
                .voz(RUIDO, GOLPE, 0.50, 0.00, bateria.repeat(6));
    }

    /**
     * Mundos GLACIAR y ESPACIO: re dórico, lenta y con mucho eco. 16 compases: A, A', B y A''.
     * Acordes: Rem Sol Rem Sol | Rem Sol Fa Lam | Fa Do Sol Rem | Rem Sol Do Lam.
     */
    private static Partitura juegoMisterio() {
        String melodiaInicio =
                  "re5:4 la5:4 fa5:2 mi5:2 re5:4 | "
                + "si4:4 sol5:4 re5:2 mi5:2 re5:4 | ";
        String melodia = melodiaInicio
                + "re5:4 la5:4 do6:2 la5:2 fa5:4 | "
                + "si5:6 la5:2 sol5:4 -:4 | "
                + "fa5:4 la5:4 re6:2 do6:2 la5:4 | "
                + "si5:4 re6:4 sol5:2 la5:2 si5:4 | "
                + "do6:6 la5:2 fa5:4 la5:4 | "
                + "mi5:4 la5:4 do6:2 si5:2 la5:4 | "
                + "la5:2 do6:2 fa6:4 mi6:2 do6:2 la5:4 | "
                + "sol5:2 do6:2 mi6:4 re6:2 do6:2 sol5:4 | "
                + "si5:2 re6:2 sol6:4 fa6:2 re6:2 si5:4 | "
                + "la5:4 fa5:4 re5:6 -:2 | "
                + melodiaInicio
                + "mi5:4 sol5:4 do6:2 si5:2 sol5:4 | "
                + "la5:6 mi5:2 do5:4 mi5:4 | ";

        String colchonAlto =
                  "la4:16 | si4:16 | la4:16 | si4:16 | "
                + "la4:16 | si4:16 | la4:16 | la4:16 | "
                + "la4:16 | sol4:16 | si4:16 | la4:16 | "
                + "la4:16 | si4:16 | sol4:16 | la4:16 | ";
        String colchonBajo =
                  "fa4:16 | sol4:16 | fa4:16 | sol4:16 | "
                + "fa4:16 | sol4:16 | fa4:16 | mi4:16 | "
                + "fa4:16 | mi4:16 | sol4:16 | fa4:16 | "
                + "fa4:16 | sol4:16 | mi4:16 | mi4:16 | ";

        String arpegioRem = "re4+fa4+la4+re5:16 | ";
        String arpegioSol = "re4+sol4+si4+re5:16 | ";
        String arpegioFa = "do4+fa4+la4+do5:16 | ";
        String arpegioLam = "do4+mi4+la4+do5:16 | ";
        String arpegioDo = "do4+mi4+sol4+do5:16 | ";
        String arpegioCalla = "-:16 | ";

        String bajoRem = "re2:8 re2:4 la2:4 | ";
        String bajoSol = "sol2:8 sol2:4 re3:4 | ";
        String bajoFa = "fa2:8 fa2:4 do3:4 | ";
        String bajoLam = "la2:8 la2:4 mi3:4 | ";
        String bajoDo = "do3:8 do3:4 sol2:4 | ";

        String ritmo = "b:6 h:2 c:4 h:2 h:2 | ";

        return new Partitura(96, "re mi fa sol la si do")
                .voz(TRIANGULO, GOLPE, 0.75, 0.45, melodia)
                .voz(PULSO, SUAVE, 0.12, 0.00, colchonAlto)
                .voz(PULSO, SUAVE, 0.12, 0.00, colchonBajo)
                .voz(CUADRADA, GOLPE, 0.14, 0.30, arpegioCalla.repeat(4)
                        + arpegioRem + arpegioSol + arpegioFa + arpegioLam
                        + arpegioFa + arpegioDo + arpegioSol + arpegioRem
                        + arpegioRem + arpegioSol + arpegioDo + arpegioLam)
                .voz(TRIANGULO, NOTA, 0.45, 0.00, bajoRem + bajoSol + bajoRem + bajoSol
                        + bajoRem + bajoSol + bajoFa + bajoLam
                        + bajoFa + bajoDo + bajoSol + bajoRem
                        + bajoRem + bajoSol + bajoDo + bajoLam)
                .voz(RUIDO, GOLPE, 0.30, 0.00, ritmo.repeat(16));
    }

    /**
     * Jefes: re menor con el do sostenido que tira hacia el re, muy rápida y tensa.
     * 24 compases: A, A', B (8), C y A'.
     * Acordes: Rem Rem Sib La | Rem Rem Solm La | Sib Do Rem Rem Sib Do La La | Rem Rem Rem La.
     */
    private static Partitura jefe() {
        String melodiaInicio =
                  "re4:2 -:1 re4:1 fa4:2 re4:2 la4:3 sol4:3 fa4:2 | "
                + "re4:2 -:1 re4:1 fa4:2 re4:2 sib4:3 la4:3 fa4:2 | ";
        String melodiaA = melodiaInicio
                + "sib4:2 -:1 sib4:1 re5:2 sib4:2 fa5:3 mi5:3 re5:2 | "
                + "do#5:4 la4:2 mi4:2 do#5:2 mi5:2 la4:4 | ";
        String melodiaA2 = melodiaInicio
                + "sol4:2 -:1 sol4:1 sib4:2 sol4:2 re5:3 do5:3 sib4:2 | "
                + "la4:1 do#5:1 mi5:1 la5:1 mi5:1 do#5:1 la4:1 do#5:1 mi5:2 do#5:2 la4:4 | ";
        String melodiaB =
                  "re5:6 sib4:2 fa4:4 sib4:4 | "
                + "mi5:6 do5:2 sol4:4 do5:4 | "
                + "fa5:4 re5:2 la4:2 fa5:2 mi5:2 re5:4 | "
                + "la4:2 re5:2 fa5:2 la5:6 -:4 | "
                + "re5:6 sib4:2 fa4:4 sib4:4 | "
                + "mi5:6 do5:2 sol5:4 mi5:4 | "
                + "la5:3 sol5:3 mi5:2 do#5:3 mi5:3 sol5:2 | "
                + "la5:2 sol5:2 fa5:2 mi5:2 re5:2 do#5:2 la4:4 | ";
        String melodiaC =
                  "re4:1 -:3 re4:1 -:3 fa4:1 -:3 mi4:1 -:3 | "
                + "re4:1 -:3 re4:1 -:3 la4:1 -:3 sol4:1 -:3 | "
                + "re4:1 -:3 re4:1 -:3 fa4:1 -:3 mi4:1 -:3 | "
                + "la4:2 do#5:2 mi5:2 la5:2 sol5:2 mi5:2 do#5:2 mi5:2 | ";

        String arpegioRem = "re5+fa5+la5:16 | ";
        String arpegioSib = "re5+fa5+sib5:16 | ";
        String arpegioLa = "do#5+mi5+la5:16 | ";
        String arpegioSolm = "re5+sol5+sib5:16 | ";
        String arpegioDo = "mi5+sol5+do6:16 | ";
        String arpegioCalla = "-:16 | ";
        String arpegioA2 = arpegioRem + arpegioRem + arpegioSolm + arpegioLa;

        String bajoRem = "re2+re2+re3:16 | ";
        String bajoSib = "sib2+sib2+sib3:16 | ";
        String bajoLa = "la2+la2+la3:16 | ";
        String bajoSolm = "sol2+sol2+sol3:16 | ";
        String bajoDo = "do3+do3+do4:16 | ";
        String bajoA2 = bajoRem + bajoRem + bajoSolm + bajoLa;

        String ritmo = "b:1 h:1 h:1 b:1 c:2 h:1 b:1 b:1 h:1 h:1 b:1 c:2 h:1 h:1 | ";
        String redoble = "b:1 h:1 h:1 b:1 c:2 h:1 b:1 c:1 c:1 c:1 c:1 c:2 c:1 c:1 | ";
        String bateria = ritmo.repeat(3) + redoble;

        return new Partitura(160, "re mi fa sol la sib do do#")
                .voz(PULSO_FINO, NOTA, 0.50, 0.20, melodiaA + melodiaA2 + melodiaB + melodiaC + melodiaA2)
                .voz(PULSO, GOLPE, 0.20, 0.00, arpegioRem + arpegioRem + arpegioSib + arpegioLa
                        + arpegioA2
                        + arpegioSib + arpegioDo + arpegioRem + arpegioRem
                        + arpegioSib + arpegioDo + arpegioLa + arpegioLa
                        + arpegioCalla.repeat(3) + arpegioLa
                        + arpegioA2)
                .voz(CUADRADA, NOTA, 0.28, 0.00, bajoRem + bajoRem + bajoSib + bajoLa
                        + bajoA2
                        + bajoSib + bajoDo + bajoRem + bajoRem
                        + bajoSib + bajoDo + bajoLa + bajoLa
                        + bajoRem + bajoRem + bajoRem + bajoLa
                        + bajoA2)
                .voz(RUIDO, GOLPE, 0.50, 0.00, bateria.repeat(6));
    }

    /**
     * Fin de partida: la menor, lenta y triste. 12 compases.
     * Acordes: Lam Fa Do Sol | Lam Fa Rem Mim | Fa Sol Lam Mim.
     */
    private static Partitura fin() {
        String melodia =
                  "mi5:6 do5:2 la4:8 | "
                + "fa5:6 do5:2 la4:8 | "
                + "mi5:4 sol5:4 do6:6 si5:2 | "
                + "si5:4 sol5:4 re5:8 | "
                + "mi5:6 do5:2 la4:4 do5:2 mi5:2 | "
                + "fa5:6 la5:2 do6:8 | "
                + "re6:4 la5:4 fa5:4 re5:4 | "
                + "mi5:6 sol5:2 si5:8 | "
                + "la5:4 do6:4 la5:4 fa5:4 | "
                + "si5:4 re6:4 si5:4 sol5:4 | "
                + "do6:6 si5:2 la5:8 | "
                + "mi5:4 sol5:4 si4:6 -:2 | ";

        String acordeLam = "la3:2 do4:2 mi4:2 do4:2 la3:2 do4:2 mi4:2 do4:2 | ";
        String acordeFa = "la3:2 do4:2 fa4:2 do4:2 la3:2 do4:2 fa4:2 do4:2 | ";
        String acordeDo = "sol3:2 do4:2 mi4:2 do4:2 sol3:2 do4:2 mi4:2 do4:2 | ";
        String acordeSol = "sol3:2 si3:2 re4:2 si3:2 sol3:2 si3:2 re4:2 si3:2 | ";
        String acordeRem = "la3:2 re4:2 fa4:2 re4:2 la3:2 re4:2 fa4:2 re4:2 | ";
        String acordeMim = "sol3:2 si3:2 mi4:2 si3:2 sol3:2 si3:2 mi4:2 si3:2 | ";

        String bajoLam = "la2:12 mi3:4 | ";
        String bajoFa = "fa2:12 do3:4 | ";
        String bajoDo = "do3:12 sol2:4 | ";
        String bajoSol = "sol2:12 re3:4 | ";
        String bajoRem = "re3:12 la2:4 | ";
        String bajoMim = "mi2:12 si2:4 | ";

        String ritmo = "b:6 h:2 h:4 h:4 | ";

        return new Partitura(88, "la si do re mi fa sol")
                .voz(TRIANGULO, NOTA, 0.60, 0.40, melodia)
                .voz(PULSO, GOLPE, 0.16, 0.00, acordeLam + acordeFa + acordeDo + acordeSol
                        + acordeLam + acordeFa + acordeRem + acordeMim
                        + acordeFa + acordeSol + acordeLam + acordeMim)
                .voz(TRIANGULO, NOTA, 0.50, 0.00, bajoLam + bajoFa + bajoDo + bajoSol
                        + bajoLam + bajoFa + bajoRem + bajoMim
                        + bajoFa + bajoSol + bajoLam + bajoMim)
                .voz(RUIDO, GOLPE, 0.25, 0.00, ritmo.repeat(12));
    }
}
