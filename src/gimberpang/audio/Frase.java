package gimberpang.audio;

import java.util.ArrayList;
import java.util.List;

/**
 * Una frase musical escrita como texto, que es como se apuntan todas las
 * melodías del juego.
 *
 * <p>Las fichas van separadas por espacios y cada una es {@code nota:pasos}:</p>
 * <ul>
 *   <li>{@code sol5:2} es la nota sol de la octava 5 durante 2 pasos. Las notas
 *       son do, re, mi, fa, sol, la y si, con {@code #} (sostenido) o
 *       {@code b} (bemol) antes de la octava: {@code fa#4}, {@code sib3}.
 *       La nota {@code la4} son 440 Hz.</li>
 *   <li>{@code -:4} es un silencio de 4 pasos.</li>
 *   <li>{@code do4+mi4+sol4:8} es un acorde: se toca nota a nota, una por paso,
 *       dando vueltas durante 8 pasos.</li>
 *   <li>{@code |} cierra un compás (sirve para comprobar que está completo).</li>
 * </ul>
 * <p>En la voz de batería las notas son {@code b} (bombo), {@code c} (caja) y
 * {@code h} (charles).</p>
 */
final class Frase {

    /**
     * Una ficha que suena.
     *
     * @param paso  paso en el que empieza
     * @param pasos pasos que dura
     * @param notas la nota, o las notas del acorde
     */
    record Evento(int paso, int pasos, String[] notas) {
    }

    /** Las fichas que suenan, en orden. */
    final List<Evento> eventos = new ArrayList<>();
    /** Pasos que tiene cada compás cerrado con una barra. */
    final List<Integer> compases = new ArrayList<>();
    /** Pasos que dura la frase entera. */
    final int pasos;

    /**
     * Lee una frase.
     *
     * @param texto la frase, con la notación de esta clase
     */
    Frase(String texto) {
        int paso = 0;
        int inicioCompas = 0;
        for (String ficha : texto.trim().split("\\s+")) {
            if (ficha.equals("|")) {
                compases.add(paso - inicioCompas);
                inicioCompas = paso;
                continue;
            }
            String[] partes = ficha.split(":");
            int duracion = Integer.parseInt(partes[1]);
            if (!partes[0].equals("-")) {
                eventos.add(new Evento(paso, duracion, partes[0].split("\\+")));
            }
            paso += duracion;
        }
        pasos = paso;
    }

    /**
     * Nombre de una nota sin su octava: de {@code fa#4}, {@code fa#}.
     *
     * @param nota la nota con octava
     * @return el nombre
     */
    static String nombre(String nota) {
        return nota.substring(0, nota.length() - 1);
    }

    /**
     * Frecuencia de una nota.
     *
     * @param nota la nota con octava, como {@code sol#5}
     * @return la frecuencia en hercios
     */
    static double hz(String nota) {
        String nombre = nombre(nota);
        int octava = nota.charAt(nota.length() - 1) - '0';
        int alteracion = nombre.endsWith("#") ? 1 : nombre.length() > 2 && nombre.endsWith("b") ? -1 : 0;
        if (alteracion != 0) {
            nombre = nombre.substring(0, nombre.length() - 1);
        }
        int semitono = switch (nombre) {
            case "do" -> 0;
            case "re" -> 2;
            case "mi" -> 4;
            case "fa" -> 5;
            case "sol" -> 7;
            case "la" -> 9;
            case "si" -> 11;
            default -> throw new IllegalArgumentException("Nota desconocida: " + nota);
        };
        return 440 * Math.pow(2, octava - 4 + (semitono + alteracion - 9) / 12.0);
    }
}
