package space_invaders.sprites;

import main.Commons;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AliensWhiteTest {

    public static final int X_MIN = Commons.BORDER_LEFT;
    public static final int X_MIN_MENOS = X_MIN - 1;
    public static final int X_MIN_MAS = X_MIN + 1;
    public static final int X_NOMINAL = Commons.ALIEN_INIT_X;
    public static final int X_MAX = Commons.BOARD_WIDTH - Commons.BORDER_RIGHT;
    public static final int X_MAX_MENOS = X_MAX - 1;
    public static final int X_MAX_MAS = X_MAX + 1;

    public static final int Y_MIN = 0;
    public static final int Y_MIN_MENOS = Y_MIN - 1;
    public static final int Y_MIN_MAS = Y_MIN + 1;
    public static final int Y_NOMINAL = Commons.ALIEN_INIT_Y;
    public static final int Y_MAX = Commons.BOARD_HEIGHT;
    public static final int Y_MAX_MENOS = Y_MAX - 1;
    public static final int Y_MAX_MAS = Y_MAX + 1;
    public static final int MOV_DER = 1;
    public static final int MOV_IZQ = -MOV_DER;

    @Test
    public void initAliens_CaminoA() {
        Alien alien = new Alien(Commons.ALIEN_INIT_X, Commons.ALIEN_INIT_Y);

        assertEquals(alien.getBomb().getX(), alien.getX());
        assertEquals(alien.getBomb().getY(), alien.getY());
    }

    @Test
    public void initAliens_CaminoB() {
        Alien alien = new Alien(Commons.BOARD_WIDTH+1, Commons.ALIEN_INIT_Y);

        assertEquals(X_MAX, alien.getBomb().getX());
        assertEquals(alien.getBomb().getY(), alien.getY());
    }

    @Test
    public void initAliens_CaminoC() {
        Alien alien = new Alien(-1, Commons.ALIEN_INIT_Y);

        assertEquals(X_MIN, alien.getBomb().getX());
        assertEquals(alien.getBomb().getY(), alien.getY());
    }

    @Test
    public void initAliens_CaminoD() {
        Alien alien = new Alien(Commons.ALIEN_INIT_X, Y_MAX_MAS);

        assertEquals(alien.getBomb().getX(), alien.getX());
        assertEquals(Y_MAX, alien.getBomb().getY());
    }

    @Test
    public void initAliens_CaminoE() {
        Alien alien = new Alien(Commons.ALIEN_INIT_X, Y_MIN_MENOS);

        assertEquals(alien.getBomb().getX(), alien.getX());
        assertEquals(Y_MIN, alien.getBomb().getY());
    }

}
