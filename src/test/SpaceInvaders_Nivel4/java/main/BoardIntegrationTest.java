package main;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import space_invaders.sprites.Alien;
import space_invaders.sprites.Player;
import space_invaders.sprites.Shot;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockConstruction;

public class BoardIntegrationTest {

    public static final int TOTAL_ALIENS = Commons.ALIEN_ROWS * Commons.ALIEN_COLUMNS;

    Board board;

    @Mock
    Player playerMock;

    @Mock
    Shot shotMock;

    @BeforeEach
    void setUp(){
        board = null;
    }

    @Test
    void gameInit_IT_initAlienReal() {
        try (MockedConstruction<Player> mockedPlayer = mockConstruction(Player.class);
             MockedConstruction<Shot> mockedShot = mockConstruction(Shot.class)) {

            board = new Board();

            assertEquals(1, mockedPlayer.constructed().size(), "Debe crearse exactamente 1 Player");
            assertEquals(1, mockedShot.constructed().size(), "Debe crearse exactamente 1 Shot");

            List<Alien> alienList = board.getAliens();
            assertEquals(TOTAL_ALIENS, alienList.size());

            int index = 0;
            for (int i = 0; i < Commons.ALIEN_ROWS; i++) {
                for (int j = 0; j < Commons.ALIEN_COLUMNS; j++) {
                    Alien alien = alienList.get(index);
                    int xEsperada = Commons.ALIEN_INIT_X + Commons.ALIEN_SEPARATOR * j; // revisa nota abajo
                    int yEsperada = Commons.ALIEN_INIT_Y + Commons.ALIEN_SEPARATOR * i; // revisa nota abajo

                    int finalIdx = index;
                    assertAll("Alien #" + finalIdx + " en fila " + i + ", col " + j,
                            () -> assertEquals(xEsperada, alien.getX(), "X incorrecta en alien #" + finalIdx),
                            () -> assertEquals(yEsperada, alien.getY(), "Y incorrecta en alien #" + finalIdx),
                            () -> assertEquals(xEsperada, alien.getBomb().getX(), "X de bomba incorrecta #" + finalIdx),
                            () -> assertEquals(yEsperada, alien.getBomb().getY(), "Y de bomba incorrecta #" + finalIdx),
                            () -> assertTrue(alien.isVisible(), "El alien #" + finalIdx + " debe iniciar visible")
                    );
                    index++;
                }
            }
        }
    }

}
