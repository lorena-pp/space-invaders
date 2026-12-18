package main;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space_invaders.sprites.Alien;
import space_invaders.sprites.Player;
import space_invaders.sprites.Shot;

import javax.swing.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BoardBlackTest {

    static Board crearBoard() throws Exception {
        AtomicReference<Board> ref = new AtomicReference<>();

        // Crear el tablero en el hilo de Swing y detener el ciclo de juego
        SwingUtilities.invokeAndWait(() -> {
            Board board = new Board();
            board.getTimer().stop();
            ref.set(board);
        });

        return ref.get();
    }

    @Nested
    public class GameInitStandardTests {

        @Test
        @DisplayName("CN-59")
        public void creacionBoard() throws Exception {
            Board board = crearBoard();
            assertNotNull(board, "El tablero debe crearse correctamente");
        }

        @Test
        @DisplayName("CN-60")
        public void BVT_gameInit_jugadorYDisparo_inicializados() throws Exception {
            Board board = crearBoard();

            boolean inicializacionCorrecta = board.getPlayer() != null && board.getShot() != null;
            assertTrue(inicializacionCorrecta, "El jugador y el disparo deben estar inicializados tras gameInit");
        }
    }

    @Nested
    public class GameInitAliensParameterizedTest {

        public static Stream<Arguments> data() {
            int ultimoIndice = (Commons.ALIEN_ROWS * Commons.ALIEN_COLUMNS) - 1;
            int maxCol = Commons.ALIEN_COLUMNS - 1;
            int maxRow = Commons.ALIEN_ROWS - 1;

            return Stream.of(
                    Arguments.of("CN-61", 0, Commons.ALIEN_INIT_X, Commons.ALIEN_INIT_Y),
                    Arguments.of("CN-62", 1, Commons.ALIEN_INIT_X + Commons.ALIEN_SEPARATOR, Commons.ALIEN_INIT_Y),
                    Arguments.of("CN-63", ultimoIndice,
                            Commons.ALIEN_INIT_X + (Commons.ALIEN_SEPARATOR * maxCol),
                            Commons.ALIEN_INIT_Y + (Commons.ALIEN_SEPARATOR * maxRow))
            );
        }

        @ParameterizedTest(name = "{0}: Alien pos {1} -> Esperado X:{2} Y:{3}")
        @MethodSource("data")
        public void BVT_gameInit_posicionAliensParametrizada(String id, int alienIndex, int expectedX, int expectedY) throws Exception {
            Board board = crearBoard();

            List<Alien> aliens = board.getAliens();
            Alien targetAlien = aliens.get(alienIndex);

            assertEquals(expectedX, targetAlien.getX(), "Cálculo incorrecto en la posición X del alien");
            assertEquals(expectedY, targetAlien.getY(), "Cálculo incorrecto en la posición Y del alien");
        }
    }

    @Nested
    public class UpdateVictoryParameterizedTest {

        public static Stream<Arguments> data() {
            return Stream.of(
                    Arguments.of("CN-64", -10, true, ""),
                    Arguments.of("CN-65", -1, true, ""),
                    Arguments.of("CN-66", 0, false, "Game won!"),
                    Arguments.of("CN-67", 1, false, "Game won!")
            );
        }

        @ParameterizedTest(name = "{0}: Offset muertes {1} -> Sigue jugando: {2}")
        @MethodSource("data")
        public void BVT_update_condicionDeVictoria(String id, int offset, boolean expectedInGame, String expectedMessage) throws Exception {
            Board board = crearBoard();

            board.setInGame(true);
            board.setMessage("");

            int targetDeaths = Commons.NUMBER_OF_ALIENS_TO_DESTROY + offset;
            board.setDeaths(Math.max(0, targetDeaths));

            Method updateMethod = Board.class.getDeclaredMethod("update");
            updateMethod.setAccessible(true);
            updateMethod.invoke(board);

            boolean actualInGame = board.isInGame();
            String actualMessage = board.getMessage();

            assertEquals(expectedInGame, actualInGame, "La bandera inGame no es la esperada");
            if (!expectedInGame) {
                assertEquals(expectedMessage, actualMessage, "El mensaje final no es correcto");
            }
        }
    }

    @Nested
    public class UpdateAliensParameterizedTest {

        public static Stream<Arguments> data() {
            int BORDER_LEFT = Commons.BORDER_LEFT;
            int BORDER_RIGHT = Commons.BORDER_RIGHT;
            int GROUND_LIMIT = Commons.GROUND - Commons.ALIEN_HEIGHT;

            return Stream.of(
                    Arguments.of("CN-68", "Nominal: Movimiento normal derecha", 100, 50, 1, 1, false, true, ""),
                    Arguments.of("CN-69", "Borde Derecho: Invierte y baja", BORDER_RIGHT, 50, 1, -1, true, true, ""),
                    Arguments.of("CN-70", "Borde Izquierdo: Invierte y baja", BORDER_LEFT, 50, -1, 1, true, true, ""),
                    Arguments.of("CN-71", "Límite Inferior: Invasión", 100, GROUND_LIMIT, 1, 1, false, false, "Invasion!")
            );
        }

        @ParameterizedTest(name = "{0}: {1}")
        @MethodSource("data")
        public void BVT_updateAliens_movimientoYLimites(String id, String testName, int startX, int startY, int initialDirection,
                                                        int expectedDirection, boolean expectDrop,
                                                        boolean expectedInGame, String expectedMessage) throws Exception {
            Board board = crearBoard();

            List<Alien> aliens = new ArrayList<>();
            Alien testAlien = new Alien(startX, startY);
            aliens.add(testAlien);

            board.setAliens(aliens);
            board.setDirection(initialDirection);
            board.setInGame(true);
            board.setMessage("");

            Method updateAliensMethod = Board.class.getDeclaredMethod("update_aliens");
            updateAliensMethod.setAccessible(true);
            updateAliensMethod.invoke(board);

            int actualDirection = board.getDirection();
            boolean actualInGame = board.isInGame();
            String actualMessage = board.getMessage();

            assertEquals(expectedDirection, actualDirection, "La dirección de la formación no es la esperada");
            assertEquals(expectedInGame, actualInGame, "La bandera inGame no es la correcta tras procesar el límite");

            if (!expectedInGame) {
                assertEquals(expectedMessage, actualMessage, "El mensaje de invasión es incorrecto");
            }

            if (expectDrop) {
                assertEquals(startY + Commons.GO_DOWN, testAlien.getY(),
                        "El alien debía bajar Commons.GO_DOWN al tocar el borde");
            }
        }
    }

    @Nested
    public class UpdateBombParameterizedTest {

        public static Stream<Arguments> data() {
            int GROUND_LIMIT = Commons.GROUND - Commons.BOMB_HEIGHT;
            int P_X = 150;
            int P_Y = GROUND_LIMIT - 30;

            return Stream.of(
                    // REGLA 1 (Nominal): La bomba cae libremente sin chocar.
                    Arguments.of("CN-72", "Regla 1: Bomba libre desciende", 50, P_Y - 50, P_X, P_Y, false, false, true),

                    // REGLA 2 (Borde Suelo): La bomba toca exactamente el límite inferior.
                    Arguments.of("CN-73", "Regla 2: Bomba choca con el suelo", 50, GROUND_LIMIT, P_X, P_Y, true, false, false),

                    // REGLA 3 (Borde Player): La bomba solapa con la posición del jugador.
                    Arguments.of("CN-74", "Regla 3: Bomba impacta al jugador", P_X, P_Y, P_X, P_Y, false, true, false)
            );
        }

        @ParameterizedTest(name = "{0}: {1}")
        @MethodSource("data")
        public void updateBombColisiones(String id, String testName, int bombStartX, int bombStartY, int playerX, int playerY,
                                         boolean expectedBombDestroyed, boolean expectedPlayerDying, boolean expectMoveDown) throws Exception {
            Board board = crearBoard();

            Player player = new Player();
            player.setX(playerX);
            player.setY(playerY);
            player.setDying(false);
            board.setPlayer(player);

            Alien alien = new Alien(bombStartX, bombStartY);
            Alien.Bomb bomb = alien.getBomb();
            bomb.setX(bombStartX);
            bomb.setY(bombStartY);
            bomb.setDestroyed(false);

            List<Alien> aliens = new ArrayList<>();
            aliens.add(alien);
            board.setAliens(aliens);

            Method updateBombMethod = Board.class.getDeclaredMethod("update_bomb");
            updateBombMethod.setAccessible(true);
            updateBombMethod.invoke(board);

            assertEquals(expectedPlayerDying, player.isDying(),
                    "La condición isDying del jugador no coincide con la regla de colisión");

            if (expectedBombDestroyed) {
                assertTrue(bomb.isDestroyed(), "La bomba debería haberse destruido al tocar el suelo (isDestroyed = true)");
            }

            if (expectMoveDown && !bomb.isDestroyed() && !player.isDying()) {
                assertEquals(bombStartY + Commons.BOMB_SPEED, bomb.getY(),
                        "La bomba no descendió la cantidad correcta (Commons.BOMB_SPEED)");
            }
        }
    }

    @Nested
    public class UpdateShotsParameterizedTest {

        public static Stream<Arguments> data() {
            int TOP_LIMIT = 0;
            int A_X = 150;
            int A_Y = 100;

            return Stream.of(
                    Arguments.of("CN-75", "Regla 1: Disparo libre asciende", A_X + 50, A_Y + 50, A_X, A_Y, true, false, false, true),

                    Arguments.of("CN-76", "Regla 2: Disparo sale del tablero", A_X, TOP_LIMIT, A_X, A_Y, false, false, false, false),

                    Arguments.of("CN-77", "Regla 3: Disparo impacta al alien", A_X, A_Y, A_X, A_Y, false, true, true, false)
            );
        }

        @ParameterizedTest(name = "{0}: {1}")
        @MethodSource("data")
        public void updateShotsColisiones(String id, String testName, int shotStartX, int shotStartY, int alienX, int alienY,
                                          boolean expectedShotVisibility, boolean expectedAlienDying,
                                          boolean expectDeathsIncrement, boolean expectMoveUp) throws Exception {
            Board board = crearBoard();

            Alien alien = new Alien(alienX, alienY);
            alien.setDying(false);

            List<Alien> aliens = new ArrayList<>();
            aliens.add(alien);
            board.setAliens(aliens);

            Shot shot = new Shot(shotStartX, shotStartY + 1);
            shot.setDying(false);
            board.setShot(shot);

            board.setDeaths(0);
            board.setInGame(true);

            Method updateShotsMethod = Board.class.getDeclaredMethod("update_shots");
            updateShotsMethod.setAccessible(true);
            updateShotsMethod.invoke(board);

            int actualDeaths = board.getDeaths();

            assertEquals(expectedAlienDying, alien.isDying(),
                    "El estado isDying del alien no coincide con la regla de colisión");

            assertEquals(expectedShotVisibility, shot.isVisible(),
                    "La visiblidad del disparo no coincide con la regla");

            if (expectDeathsIncrement) {
                assertEquals(1, actualDeaths, "El contador de muertes (deaths) no se incrementó tras el impacto");
            } else {
                assertEquals(0, actualDeaths, "El contador de muertes no debía alterarse");
            }

            if (expectMoveUp && !shot.isDying()) {
                assertEquals(shotStartY - Commons.SHOT_SPEED, shot.getY(),
                        "El disparo no ascendió la cantidad correcta (Commons.SHOT_SPEED)");
            }
        }
    }
}