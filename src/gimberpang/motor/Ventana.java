package gimberpang.motor;

import gimberpang.comun.Medidas;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.VolatileImage;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;

/**
 * La ventana del juego. Escala la superficie lógica al tamaño real con bandas
 * negras, pasa el teclado y el ratón al motor y lleva el bucle a paso fijo.
 * Todo ocurre en el hilo de Swing, así que no hace falta sincronizar nada.
 */
public final class Ventana {

    /** Ancho máximo, en píxeles reales, al que se dibuja el juego. */
    private static final int ANCHO_MAXIMO = 1920;

    private final Motor motor;
    private final Runnable alCerrar;
    private final JFrame marco = new JFrame("GimberPang Deluxe");
    private final JPanel lienzo = new JPanel() {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            pintar((Graphics2D) g.create());
        }
    };
    private final Timer reloj = new Timer(4, e -> tic());
    private VolatileImage imagen;
    private long antes;
    private double acumulado;
    private boolean completa;

    /**
     * Crea la ventana, todavía sin mostrar.
     *
     * @param motor    el gestor de pantallas
     * @param alCerrar qué hacer justo antes de salir del juego
     */
    public Ventana(Motor motor, Runnable alCerrar) {
        this.motor = motor;
        this.alCerrar = alCerrar;
        lienzo.setPreferredSize(new Dimension(1280, 720));
        lienzo.setFocusable(true);
        lienzo.setFocusTraversalKeysEnabled(false);
        lienzo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                motor.entrada().teclaPulsada(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                motor.entrada().teclaSoltada(e.getKeyCode());
            }

            @Override
            public void keyTyped(KeyEvent e) {
                motor.entrada().caracterEscrito(e.getKeyChar());
            }
        });
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                motor.entrada().ratonMovido(xLogica(e.getX()), yLogica(e.getY()));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                motor.entrada().ratonMovido(xLogica(e.getX()), yLogica(e.getY()));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                motor.entrada().ratonPulsado(xLogica(e.getX()), yLogica(e.getY()));
            }
        };
        lienzo.addMouseListener(raton);
        lienzo.addMouseMotionListener(raton);
        marco.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        marco.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                motor.cerrar();
            }
        });
        marco.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                motor.focoPerdido();
            }
        });
        marco.setContentPane(lienzo);
        marco.setMinimumSize(new Dimension(480, 300));
        marco.pack();
        marco.setLocationRelativeTo(null);
    }

    /** Muestra la ventana y arranca el bucle del juego. */
    public void abrir() {
        marco.setVisible(true);
        lienzo.requestFocusInWindow();
        antes = System.nanoTime();
        reloj.start();
    }

    /** Un tic del reloj: avanza los pasos de lógica que tocan y pide repintar. */
    private void tic() {
        long ahora = System.nanoTime();
        acumulado = Math.min(0.1, acumulado + (ahora - antes) / 1e9);
        antes = ahora;
        boolean avanzado = false;
        while (acumulado >= Motor.PASO) {
            motor.paso();
            acumulado -= Motor.PASO;
            avanzado = true;
        }
        if (motor.cerrado()) {
            salir();
            return;
        }
        if (motor.pantallaCompleta() != completa) {
            cambiarPantallaCompleta();
        }
        if (avanzado) {
            lienzo.repaint();
        }
    }

    /**
     * Pinta el fondo negro y, centrada y escalada, la superficie lógica. El
     * juego se dibuja primero en una imagen de como mucho
     * {@link #ANCHO_MAXIMO} píxeles reales de ancho y luego se estampa
     * ampliada: así las pantallas de mucha densidad no bajan de 60 fotogramas
     * por segundo. La imagen vive en la tarjeta gráfica, que es quien la
     * amplía.
     */
    private void pintar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, lienzo.getWidth(), lienzo.getHeight());
        double escala = escala();
        double densidad = g.getTransform().getScaleX();
        int ancho = (int) Math.round(Math.min(Medidas.ANCHO * escala, ANCHO_MAXIMO / densidad));
        int alto = ancho * Medidas.ALTO / Medidas.ANCHO;
        if (imagen == null || imagen.getWidth() != ancho || imagen.getHeight() != alto
                || imagen.validate(lienzo.getGraphicsConfiguration()) == VolatileImage.IMAGE_INCOMPATIBLE) {
            imagen = lienzo.createVolatileImage(ancho, alto);
        }
        Graphics2D enImagen = imagen.createGraphics();
        enImagen.scale(ancho / (double) Medidas.ANCHO, alto / (double) Medidas.ALTO);
        motor.dibujar(enImagen);
        enImagen.dispose();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.translate((lienzo.getWidth() - Medidas.ANCHO * escala) / 2, (lienzo.getHeight() - Medidas.ALTO * escala) / 2);
        g.scale(Medidas.ANCHO * escala / ancho, Medidas.ALTO * escala / alto);
        g.drawImage(imagen, 0, 0, null);
        g.dispose();
    }

    private double escala() {
        return Math.min(lienzo.getWidth() / (double) Medidas.ANCHO, lienzo.getHeight() / (double) Medidas.ALTO);
    }

    private double xLogica(int x) {
        return (x - (lienzo.getWidth() - Medidas.ANCHO * escala()) / 2) / escala();
    }

    private double yLogica(int y) {
        return (y - (lienzo.getHeight() - Medidas.ALTO * escala()) / 2) / escala();
    }

    /** Pasa de ventana a pantalla completa o al revés. */
    private void cambiarPantallaCompleta() {
        completa = motor.pantallaCompleta();
        GraphicsDevice pantalla = marco.getGraphicsConfiguration().getDevice();
        marco.dispose();
        marco.setUndecorated(completa);
        pantalla.setFullScreenWindow(completa ? marco : null);
        marco.setVisible(true);
        lienzo.requestFocusInWindow();
    }

    private void salir() {
        reloj.stop();
        alCerrar.run();
        marco.dispose();
        System.exit(0);
    }
}
