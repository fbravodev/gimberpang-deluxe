# GimberPang Deluxe

Juego arcade de romper esferas con un arpón. Las esferas botan por la pantalla y, cada vez que les das, se parten en otras más pequeñas. Rómpelas todas sin que te toquen.

Hecho en Java con Swing, sin librerías: todos los dibujos y toda la música se generan por código.

![Menú principal](capturas/menu.png)

| | |
|---|---|
| ![Partida en la playa](capturas/playa.png) | ![Todos los objetos en la ciudad](capturas/ciudad.png) |
| ![Jefe del volcán](capturas/jefe.png) | |

## Qué necesitas

Solo **Java 21 o más nuevo (JDK)**. Si no lo tienes, descárgalo gratis de [adoptium.net](https://adoptium.net/) e instálalo.

Para comprobar que lo tienes, abre una terminal y escribe:

```bash
javac -version
```

Tiene que responder `javac 21` o un número mayor.

## Cómo jugar

1. Descarga el juego: botón verde **Code → Download ZIP** de esta página y descomprímelo. O con git:

   ```bash
   git clone https://github.com/fbravodev/gimberpang-deluxe.git
   ```

2. Ábrelo según tu sistema:

   - **macOS:** doble clic en `jugar.command`. Si macOS dice que no puede abrirlo, haz clic derecho sobre el archivo → **Abrir** → **Abrir**.
   - **Windows:** doble clic en `jugar.bat`.
   - **Linux**, o si lo anterior no funciona: abre una terminal en la carpeta del juego y escribe estas dos líneas:

     ```bash
     javac -d out -sourcepath src src/gimberpang/Main.java
     ```

     ```bash
     java -cp out gimberpang.Main
     ```

La primera vez tarda unos segundos porque compila el juego.

## Controles

| Acción | Teclas |
|---|---|
| Mover | Flechas izquierda y derecha, o A y D |
| Disparar el arpón | Espacio, flecha arriba o W |
| Pausa / volver atrás | P o Esc |
| Aceptar en los menús | Enter o Espacio (también con el ratón) |
| Pantalla completa | F11, o en **Opciones** |
| Silenciar | M |

En macOS la tecla F11 suele estar ocupada por el sistema: la pantalla completa se cambia en **Opciones**.

## Modos de juego

- **Aventura:** 6 mundos (playa, bosque, ciudad, volcán, glaciar y espacio) con 5 niveles cada uno. El quinto nivel de cada mundo es una jefa. Cada nivel tiene tiempo límite.
- **Supervivencia:** oleadas sin fin, cada vez más rápidas. A ver hasta dónde llegas.
- **Contrarreloj:** 90 segundos. Cada esfera rota te da tiempo y cada golpe te lo quita.
- **Reto del día:** una supervivencia igual para todo el mundo ese día.

Hay cuatro dificultades:

| Dificultad | Vidas | Esferas | Puntos |
|---|---|---|---|
| Fácil | 5 | más lentas | ×0,75 |
| Normal | 3 | normales | ×1 |
| Difícil | 3 | más rápidas | ×1,5 |
| Extremo | 1 | muy rápidas | ×2 |

Y tres personajes para elegir: Gimber, Nova y Bolt.

## Qué te vas a encontrar

**Esferas.** Hay diez tipos. Dentro del juego, **Cómo jugar** enseña el dibujo de cada una.

| Esfera | Qué hace |
|---|---|
| Normal | Bota y se parte en dos más pequeñas |
| Goma | Bota más alto y va más rápida |
| Acero | Aguanta dos impactos y da el doble de puntos |
| Hidra | Se parte en tres |
| Bomba | Explota y rompe las esferas cercanas, en cadena |
| Hielo | Al romperse congela un momento a las demás |
| Fantasma | A ratos se vuelve transparente y no se puede tocar |
| Cometa | No cae: rebota en diagonal por toda la pantalla |
| Dorada | No hace daño; 2000 puntos y una lluvia de monedas |
| Reina | La jefa de cada mundo: aguanta mucho y suelta esferas |

**Fruta.** Va cayendo poco a poco y da puntos: cereza 100, plátano 200, uvas 300, sandía 500 y gema 1000.

**Manzana.** Cae cada cierto tiempo y da una vida.

**Naves.** Cruzan el cielo y no hacen daño. Si les das con el arpón: avioneta 500 puntos, jet 1000 y ovni 1500. A veces sueltan un poder.

**Poderes.** A veces, al romper una esfera, cae uno:

| Poder | Qué hace |
|---|---|
| Disparo rápido | El arpón sube mucho más deprisa |
| Doble arpón | Puedes tener dos arpones a la vez |
| Arpón ancla | El arpón se queda clavado en el techo unos segundos |
| Escudo | Aguanta un golpe |
| Reloj | Para las esferas |
| Cámara lenta | Las esferas van despacio |
| Dinamita | Revienta todas las esferas hasta el tamaño más pequeño |
| Imán | Atrae la fruta y los poderes cercanos |
| Puntos ×2 | Puntos dobles |
| Estrella | Eres invencible y rompes las esferas al tocarlas |

**Combo.** Si rompes esferas seguidas, sin dejar pasar dos segundos entre una y otra, los puntos se multiplican hasta ×8.

## Consejos

- El arpón rompe con toda la cuerda, no solo con la punta.
- Solo hay un arpón a la vez: si fallas, tienes que esperar a que llegue al techo.
- Las esferas pequeñas botan bajo y son las más peligrosas. No rompas todas las grandes de golpe.
- No rompas una bomba hasta que tenga otras esferas cerca: se las lleva por delante.

## Récords y datos guardados

El juego guarda tus récords (los 10 mejores de cada modo), el historial de tus últimas 50 partidas, tus opciones y los mundos desbloqueados en la carpeta `.gimberpang-deluxe` de tu carpeta de usuario.

Para empezar de cero: **Opciones → Borrar todos los datos**.

## Si algo falla

- **«javac: command not found» o «no se reconoce como un comando»:** falta instalar el JDK (mira «Qué necesitas») o hay que cerrar y volver a abrir la terminal después de instalarlo.
- **No se oye nada:** pulsa M por si está silenciado y revisa los volúmenes en **Opciones**.
- **Las teclas no responden:** haz clic una vez sobre la ventana del juego.

El juego está probado en macOS. En Windows y Linux debería funcionar igual, pero no se ha probado.

## Licencia

[MIT](LICENSE): puedes usar, copiar y modificar el juego libremente, manteniendo el aviso de autoría.
