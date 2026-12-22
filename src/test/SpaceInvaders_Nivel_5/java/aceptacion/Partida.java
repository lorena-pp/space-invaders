package aceptacion;

import main.Board;
import main.Commons;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Maneja una partida real como lo haría un jugador: solo mediante el teclado.
 * Los ciclos del temporizador se lanzan a mano, sin ventana ni esperas, para que
 * las pruebas sean rápidas y no dependan de la velocidad de la máquina.
 */
class Partida {

    private final BufferedImage pantalla =
            new BufferedImage(Commons.BOARD_WIDTH, Commons.BOARD_HEIGHT, BufferedImage.TYPE_INT_RGB);
    private Board tablero;

    Partida() throws Exception {
        // En el hilo de Swing, para que no se cuele ningún ciclo antes de parar el temporizador
        SwingUtilities.invokeAndWait(() -> {
            tablero = new Board();
            tablero.getTimer().stop();
            tablero.setSize(Commons.BOARD_WIDTH, Commons.BOARD_HEIGHT);
        });
        avanzar();
    }

    Board tablero() {
        return tablero;
    }

    /** Un ciclo de juego: actualiza el estado y repinta la pantalla. */
    void avanzar() {
        if (tablero.isInGame()) {
            for (ActionListener ciclo : tablero.getTimer().getActionListeners()) {
                ciclo.actionPerformed(new ActionEvent(tablero.getTimer(), ActionEvent.ACTION_PERFORMED, null));
            }
        }
        Graphics2D g = pantalla.createGraphics();
        tablero.paint(g);
        g.dispose();
    }

    void avanzar(int ciclos) {
        for (int i = 0; i < ciclos; i++) {
            avanzar();
        }
    }

    void avanzarHasta(String descripcion, int maxCiclos, BooleanSupplier condicion) {
        for (int i = 0; i < maxCiclos && !condicion.getAsBoolean(); i++) {
            avanzar();
        }
        if (!condicion.getAsBoolean()) {
            fail("Tras " + maxCiclos + " ciclos no se cumple: " + descripcion);
        }
    }

    void pulsar(int tecla) {
        for (KeyListener oyente : tablero.getKeyListeners()) {
            oyente.keyPressed(evento(KeyEvent.KEY_PRESSED, tecla));
        }
    }

    void soltar(int tecla) {
        for (KeyListener oyente : tablero.getKeyListeners()) {
            oyente.keyReleased(evento(KeyEvent.KEY_RELEASED, tecla));
        }
    }

    private KeyEvent evento(int tipo, int tecla) {
        return new KeyEvent(tablero, tipo, System.currentTimeMillis(), 0, tecla, KeyEvent.CHAR_UNDEFINED);
    }
}
