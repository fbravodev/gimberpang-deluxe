package gimberpang.juego;

import gimberpang.comun.Aspecto;
import gimberpang.comun.Mundo;
import gimberpang.comun.TipoEsfera;
import gimberpang.comun.TipoNave;
import gimberpang.comun.TipoObjeto;

/** Nombres y explicaciones de las cosas del juego, para los menús y la ayuda. */
public final class Textos {

    private Textos() {
    }

    /**
     * Nombre de un mundo.
     *
     * @param mundo el mundo
     * @return el nombre
     */
    public static String nombre(Mundo mundo) {
        return switch (mundo) {
            case PLAYA -> "Playa";
            case BOSQUE -> "Bosque";
            case CIUDAD -> "Ciudad";
            case VOLCAN -> "Volcán";
            case GLACIAR -> "Glaciar";
            case ESPACIO -> "Espacio";
        };
    }

    /**
     * Qué tiene de especial un mundo.
     *
     * @param mundo el mundo
     * @return la explicación
     */
    public static String descripcion(Mundo mundo) {
        return switch (mundo) {
            case PLAYA -> "Para calentar: solo esferas normales.";
            case BOSQUE -> "Llegan las esferas de goma y las hidras.";
            case CIUDAD -> "Esferas de acero y bombas entre los neones.";
            case VOLCAN -> "Cometas que no caen y más bombas.";
            case GLACIAR -> "Hielo, fantasmas y un suelo que resbala.";
            case ESPACIO -> "Poca gravedad y todas las esferas mezcladas.";
        };
    }

    /**
     * Nombre de un personaje.
     *
     * @param aspecto el personaje
     * @return el nombre
     */
    public static String nombre(Aspecto aspecto) {
        return switch (aspecto) {
            case GIMBER -> "Gimber";
            case NOVA -> "Nova";
            case BOLT -> "Bolt";
        };
    }

    /**
     * Presentación de un personaje.
     *
     * @param aspecto el personaje
     * @return la presentación
     */
    public static String descripcion(Aspecto aspecto) {
        return switch (aspecto) {
            case GIMBER -> "El de siempre: sudadera naranja y gafas de aviador.";
            case NOVA -> "Astronauta de traje violeta. No le da miedo ninguna esfera.";
            case BOLT -> "Un robot turquesa con muy buena puntería.";
        };
    }

    /**
     * Nombre de un tipo de esfera.
     *
     * @param tipo el tipo
     * @return el nombre
     */
    public static String nombre(TipoEsfera tipo) {
        return switch (tipo) {
            case NORMAL -> "Normal";
            case GOMA -> "Goma";
            case ACERO -> "Acero";
            case HIDRA -> "Hidra";
            case BOMBA -> "Bomba";
            case HIELO -> "Hielo";
            case FANTASMA -> "Fantasma";
            case COMETA -> "Cometa";
            case DORADA -> "Dorada";
            case REINA -> "Reina";
        };
    }

    /**
     * Cómo se comporta un tipo de esfera.
     *
     * @param tipo el tipo
     * @return la explicación
     */
    public static String descripcion(TipoEsfera tipo) {
        return switch (tipo) {
            case NORMAL -> "Bota y se parte en dos más pequeñas.";
            case GOMA -> "Bota más alto y va más rápida.";
            case ACERO -> "Aguanta dos impactos. Da el doble de puntos.";
            case HIDRA -> "Se parte en tres en vez de en dos.";
            case BOMBA -> "Explota y rompe las esferas cercanas, en cadena.";
            case HIELO -> "Al romperse congela un momento a las demás.";
            case FANTASMA -> "A ratos se vuelve transparente y no se puede tocar.";
            case COMETA -> "No cae: rebota en diagonal por toda la pantalla.";
            case DORADA -> "No hace daño. 2000 puntos y una lluvia de monedas.";
            case REINA -> "La jefa de cada mundo. Aguanta mucho y suelta esferas.";
        };
    }

    /**
     * Nombre de un objeto.
     *
     * @param tipo el objeto
     * @return el nombre
     */
    public static String nombre(TipoObjeto tipo) {
        return switch (tipo) {
            case CEREZA -> "Cereza";
            case PLATANO -> "Plátano";
            case UVA -> "Uva";
            case SANDIA -> "Sandía";
            case GEMA -> "Gema";
            case MONEDA -> "Moneda";
            case MANZANA -> "Manzana";
            case DISPARO_RAPIDO -> "Disparo rápido";
            case DOBLE_ARPON -> "Doble arpón";
            case ARPON_ANCLA -> "Arpón ancla";
            case ESCUDO -> "Escudo";
            case RELOJ -> "Reloj";
            case CAMARA_LENTA -> "Cámara lenta";
            case DINAMITA -> "Dinamita";
            case IMAN -> "Imán";
            case PUNTOS_X2 -> "Puntos x2";
            case ESTRELLA -> "Estrella";
        };
    }

    /**
     * Qué hace un objeto al recogerlo.
     *
     * @param tipo el objeto
     * @return la explicación
     */
    public static String descripcion(TipoObjeto tipo) {
        return switch (tipo) {
            case CEREZA -> "100 puntos.";
            case PLATANO -> "200 puntos.";
            case UVA -> "300 puntos.";
            case SANDIA -> "500 puntos.";
            case GEMA -> "1000 puntos. Sale muy pocas veces.";
            case MONEDA -> "50 puntos. Solo la sueltan la dorada y la reina.";
            case MANZANA -> "Una vida más (hasta 6). Con las vidas llenas, 1000 puntos.";
            case DISPARO_RAPIDO -> "El arpón sube casi el doble de rápido. 12 s.";
            case DOBLE_ARPON -> "Dos arpones a la vez. 15 s.";
            case ARPON_ANCLA -> "El arpón se queda 3 s clavado en el techo. 15 s.";
            case ESCUDO -> "Aguanta un golpe por ti.";
            case RELOJ -> "Para las esferas. 4 s.";
            case CAMARA_LENTA -> "Las esferas van a menos de la mitad. 8 s.";
            case DINAMITA -> "Revienta todas las esferas hasta el tamaño más pequeño.";
            case IMAN -> "Atrae los objetos cercanos. 12 s.";
            case PUNTOS_X2 -> "Todos los puntos valen el doble. 15 s.";
            case ESTRELLA -> "Invencible, y rompes las esferas al tocarlas. 8 s.";
        };
    }

    /**
     * Nombre de una nave.
     *
     * @param tipo la nave
     * @return el nombre
     */
    public static String nombre(TipoNave tipo) {
        return switch (tipo) {
            case AVIONETA -> "Avioneta";
            case JET -> "Jet";
            case OVNI -> "Ovni";
        };
    }

    /**
     * Qué da una nave al derribarla.
     *
     * @param tipo la nave
     * @return la explicación
     */
    public static String descripcion(TipoNave tipo) {
        return switch (tipo) {
            case AVIONETA -> "Lenta. 500 puntos y a veces suelta un poder.";
            case JET -> "Muy rápido. 1000 puntos y a veces suelta un poder.";
            case OVNI -> "Vuela haciendo ondas. 1500 puntos y siempre suelta un poder.";
        };
    }

    /**
     * Escribe un nivel como se enseña al jugador.
     *
     * @param modo  modo de juego
     * @param nivel nivel (en Aventura, del 1 al 30)
     * @return en Aventura «mundo-nivel»; en los demás modos, el número
     */
    public static String nivel(Modo modo, int nivel) {
        if (modo != Modo.AVENTURA) {
            return String.valueOf(nivel);
        }
        return ((nivel - 1) / 5 + 1) + "-" + ((nivel - 1) % 5 + 1);
    }

    /**
     * Escribe una duración como minutos y segundos.
     *
     * @param segundos la duración
     * @return el texto, por ejemplo «2:05»
     */
    public static String tiempo(int segundos) {
        return segundos / 60 + ":" + (segundos % 60 < 10 ? "0" : "") + segundos % 60;
    }
}
