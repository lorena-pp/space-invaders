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
    public static final int PLAYER_X = Commons.BOARD_WIDTH / 2;
    public static final int PLAYER_Y = Commons.GROUND - 10;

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

            assertSame(mockedPlayer.constructed().getFirst(), board.getPlayer());
            assertSame(mockedShot.constructed().getFirst(), board.getShot());

            List<Alien> alienList = board.getAliens();

            assertEquals(TOTAL_ALIENS, alienList.size());
            verificarFormacionAliens(alienList);
        }
    }

    @Test
    void gameInit_IT_playerReal(){
        try (MockedConstruction<Alien> ignored = mockConstruction(Alien.class);
             MockedConstruction<Shot> ignored2 = mockConstruction(Shot.class)) {

            board = new Board();
            Player player = board.getPlayer();

            assertNotNull(player);
            assertEquals(PLAYER_X, player.getX());
            assertEquals(PLAYER_Y, player.getY());
        }
    }

    @Test
    void gameInit_IT_shotReal(){
        try (MockedConstruction<Alien> ignored = mockConstruction(Alien.class);
             MockedConstruction<Player> ignored2 = mockConstruction(Player.class)) {

            board = new Board();
            Shot shot = board.getShot();

            assertNotNull(shot);
        }
    }

    @Test
    void gameInit_IT_todoReal() {
        // Sin mockConstruction: Board instancia Player, Shot y los 24 Alien (con sus Bomb) reales
        board = new Board();

        Player player = board.getPlayer();
        Shot shot = board.getShot();
        List<Alien> alienList = board.getAliens();

        assertAll("Integración completa de gameInit() con objetos reales",
                // 1. Integración Board -> Player
                () -> assertNotNull(player, "El jugador debe inicializarse"),
                () -> assertEquals(PLAYER_X, player.getX(), "X inicial del jugador incorrecta"),
                () -> assertEquals(PLAYER_Y, player.getY(), "Y inicial del jugador incorrecta"),
                () -> assertTrue(player.isVisible(), "El jugador debe iniciar visible"),

                // 2. Integración Board -> Shot
                () -> assertNotNull(shot, "El disparo debe inicializarse"),

                // 3. Integración Board -> Alien -> Bomb
                () -> assertNotNull(alienList, "La lista de aliens debe inicializarse"),
                () -> assertEquals(TOTAL_ALIENS, alienList.size(), "Número total de aliens incorrecto")
        );

        // 4. Verificación detallada de cada Alien real y su Bomb real
        verificarFormacionAliens(alienList);
    }

    private void verificarFormacionAliens(List<Alien> alienList) {
        int index = 0;
        for (int i = 0; i < Commons.ALIEN_ROWS; i++) {
            for (int j = 0; j < Commons.ALIEN_COLUMNS; j++) {
                Alien alien = alienList.get(index);
                int xEsperada = Commons.ALIEN_INIT_X + Commons.ALIEN_SEPARATOR * j;
                int yEsperada = Commons.ALIEN_INIT_Y + Commons.ALIEN_SEPARATOR * i;

                int finalIdx = index;
                assertAll("Alien #" + finalIdx + " en fila " + i + ", col " + j,
                        () -> assertEquals(xEsperada, alien.getX(), "X incorrecta en alien #" + finalIdx),
                        () -> assertEquals(yEsperada, alien.getY(), "Y incorrecta en alien #" + finalIdx),
                        () -> assertNotNull(alien.getBomb(), "La bomba no puede ser null en alien #" + finalIdx),
                        () -> assertEquals(xEsperada, alien.getBomb().getX(), "X de bomba incorrecta #" + finalIdx),
                        () -> assertEquals(yEsperada, alien.getBomb().getY(), "Y de bomba incorrecta #" + finalIdx),
                        () -> assertTrue(alien.isVisible(), "El alien #" + finalIdx + " debe iniciar visible")
                );
                index++;
            }
        }
    }

}
