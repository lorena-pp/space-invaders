package space_invaders.sprites;

import main.Commons;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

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

    static Stream<Arguments> initAlien_casosDePrueba_CB() {
        return Stream.of(
                Arguments.of("CB-01", X_NOMINAL, Y_NOMINAL),
                Arguments.of("CB-02", X_NOMINAL, Y_MIN_MENOS),
                Arguments.of("CB-03", X_NOMINAL, Y_MAX_MAS),
                Arguments.of("CB-04", X_MIN_MENOS, Y_MAX_MENOS),
                Arguments.of("CB-05", X_MAX_MAS, Y_MAX)
        );
    }

    @ParameterizedTest(name = "{0}: entrada=({1}, {2})")
    @MethodSource("initAlien_casosDePrueba_CB")
    void initAlien_WhiteBoxTest(String id, int x, int y){
        new Alien(x, y);

        assertTrue(true);
    }

}
