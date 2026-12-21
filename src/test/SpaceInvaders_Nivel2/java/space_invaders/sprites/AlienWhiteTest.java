package space_invaders.sprites;

import main.Commons;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AlienWhiteTest {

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
    public void IT_01_InitAlien_CaminoA() {
        new Alien(Commons.ALIEN_INIT_X, Commons.ALIEN_INIT_Y);

        assertTrue(true);
    }

    @Test
    public void initAliens_CaminoB() {
        new Alien(Commons.BOARD_WIDTH+1, Commons.ALIEN_INIT_Y);

        assertTrue(true);
    }

    @Test
    public void initAliens_CaminoC() {
        new Alien(-1, Commons.ALIEN_INIT_Y);

        assertTrue(true);
    }

    @Test
    public void initAliens_CaminoD() {
        new Alien(Commons.ALIEN_INIT_X, Y_MAX_MAS);

        assertTrue(true);
    }

    @Test
    public void initAliens_CaminoE() {
        new Alien(Commons.ALIEN_INIT_X, Y_MIN_MENOS);

        assertTrue(true);
    }

}
