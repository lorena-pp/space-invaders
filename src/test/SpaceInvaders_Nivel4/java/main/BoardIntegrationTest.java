package main;

import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import space_invaders.sprites.Alien;
import space_invaders.sprites.Player;
import space_invaders.sprites.Shot;

import java.awt.event.KeyEvent;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BoardIntegrationTest {

    public static final int FILAS = Commons.ALIEN_ROWS;
    public static final int COLUMNAS = Commons.ALIEN_COLUMNS;
    public static final int TOTAL_ALIENS = FILAS * COLUMNAS;

    public static final int FILA_MIN = 0;
    public static final int FILA_MAX = FILAS - 1;
    public static final int COL_MIN = 0;
    public static final int COL_MAX = COLUMNAS - 1;

    public static final int X_COL_MIN = Commons.ALIEN_INIT_X;
    public static final int Y_FILA_MIN = Commons.ALIEN_INIT_Y;
    public static final int SEPARACION = Commons.ALIEN_SEPARATOR;

    public static final int PLAYER_X = Commons.BOARD_WIDTH / 2;
    public static final int PLAYER_Y = Commons.GROUND - 10;

    public static final int DIRECCION_IZQ = -1;
    public static final int PLAYER_DX = 2;
    public static final int PLAYER_X_FINAL = PLAYER_X + PLAYER_DX;

    public static final int ALIEN_X = 150;
    public static final int ALIEN_Y = 100;
    public static final int SHOT_X = 100;
    public static final int SHOT_Y = 200;
    public static final int SHOT_Y_FINAL = SHOT_Y - Commons.SHOT_SPEED;

    // Solo impacta si el jugador YA se ha movido: borde derecho de su posicion final
    public static final int BOMB_X = PLAYER_X_FINAL + Commons.PLAYER_WIDTH;
    public static final int BOMB_Y = PLAYER_Y + 5;

    Board board;

    private static Board crearBoard() {
        Board board = new Board();
        board.getTimer().stop();
        return board;
    }

    // gameInit -> initAlien (-> initBomb): msg1 / ret1 y msg2 / ret2
    @Test
    void gameInit_IT_initAlienReal() {
        try (MockedConstruction<Player> mockedPlayer = mockConstruction(Player.class);
             MockedConstruction<Shot> mockedShot = mockConstruction(Shot.class)) {

            board = crearBoard();

            assertSame(mockedPlayer.constructed().getFirst(), board.getPlayer());
            assertSame(mockedShot.constructed().getFirst(), board.getShot());

            List<Alien> alienList = board.getAliens();

            assertEquals(TOTAL_ALIENS, alienList.size());
            verificarFormacionAliens(alienList);
        }
    }

    // gameInit -> initPlayer: msg3 / ret3, ruta <IP1, IP2, IP4>
    @Test
    void gameInit_IT_playerReal() {
        try (MockedConstruction<Alien> ignored = mockConstruction(Alien.class);
             MockedConstruction<Shot> ignored2 = mockConstruction(Shot.class)) {

            board = crearBoard();
            Player player = board.getPlayer();

            assertNotNull(player);
            assertEquals(PLAYER_X, player.getX());
            assertEquals(PLAYER_Y, player.getY());
        }
    }

    // gameInit -> Shot(): msg4 / ret4
    @Test
    void gameInit_IT_shotReal() {
        try (MockedConstruction<Alien> ignored = mockConstruction(Alien.class);
             MockedConstruction<Player> ignored2 = mockConstruction(Player.class)) {

            board = crearBoard();
            Shot shot = board.getShot();

            assertNotNull(shot);
        }
    }

    @Test
    void gameInit_IT_todoReal() {
        // Sin mockConstruction: Board instancia Player, Shot y los 24 Alien (con sus Bomb) reales
        board = crearBoard();

        Player player = board.getPlayer();
        Shot shot = board.getShot();
        List<Alien> alienList = board.getAliens();

        assertAll("Integración completa de gameInit() con objetos reales",
                // 1. Board -> Player: msg3 / ret3
                () -> assertNotNull(player, "El jugador debe inicializarse"),
                () -> assertEquals(PLAYER_X, player.getX(), "X inicial del jugador incorrecta"),
                () -> assertEquals(PLAYER_Y, player.getY(), "Y inicial del jugador incorrecta"),
                () -> assertTrue(player.isVisible(), "El jugador debe iniciar visible"),

                // 2. Board -> Shot: msg4 / ret4
                () -> assertNotNull(shot, "El disparo debe inicializarse"),

                // 3. Board -> Alien: msg1 / ret1
                () -> assertNotNull(alienList, "La lista de aliens debe inicializarse")
        );

        // 4. msg1 / ret1 y msg2 / ret2: cada Alien real y su Bomb real
        verificarFormacionAliens(alienList);
    }

    private void verificarFormacionAliens(List<Alien> alienList) {
        assertEquals(TOTAL_ALIENS, alienList.size(), "Número total de aliens incorrecto");

        for (int i = FILA_MIN; i <= FILA_MAX; i++) {
            for (int j = COL_MIN; j <= COL_MAX; j++) {
                int idx = i * COLUMNAS + j;
                Alien alien = alienList.get(idx);
                int xEsperada = X_COL_MIN + SEPARACION * j;
                int yEsperada = Y_FILA_MIN + SEPARACION * i;

                assertAll("Alien #" + idx + " en fila " + i + ", col " + j,
                        () -> assertEquals(xEsperada, alien.getX(), "X incorrecta en alien #" + idx),
                        () -> assertEquals(yEsperada, alien.getY(), "Y incorrecta en alien #" + idx),
                        () -> assertNotNull(alien.getBomb(), "La bomba no puede ser null en alien #" + idx),
                        () -> assertEquals(xEsperada, alien.getBomb().getX(), "X de bomba incorrecta #" + idx),
                        () -> assertEquals(yEsperada, alien.getBomb().getY(), "Y de bomba incorrecta #" + idx),
                        () -> assertTrue(alien.getBomb().isDestroyed(), "La bomba #" + idx + " debe nacer inactiva"),
                        () -> assertTrue(alien.isVisible(), "El alien #" + idx + " debe iniciar visible")
                );
            }
        }
    }

    @Test
    void gameInit_IT_ordenDeLlamadas() {
        List<String> orden = new ArrayList<>();

        try (MockedConstruction<Alien> aliens = mockConstruction(Alien.class, (m, c) -> orden.add("msg1"));
             MockedConstruction<Player> player = mockConstruction(Player.class, (m, c) -> orden.add("msg3"));
             MockedConstruction<Shot> shot = mockConstruction(Shot.class, (m, c) -> orden.add("msg4"))) {

            crearBoard();

            assertEquals(TOTAL_ALIENS + 2, orden.size()); // 24 msg1 + msg3 + msg4
            for (int i = 0; i < TOTAL_ALIENS; i++) {
                assertEquals("msg1", orden.get(i)); // [GI3, GI4, GI5]*
            }
            assertEquals("msg3", orden.get(TOTAL_ALIENS)); // new Player()
            assertEquals("msg4", orden.get(TOTAL_ALIENS + 1)); // new Shot()
        }
    }

    private static void ejecutarUpdate(Board board) throws Exception {
        Method update = Board.class.getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(board);
    }

    private static Board crearBoardUpdate(Player player, Shot shot, List<Alien> aliens, int direccion, int deaths) {
        Board board = crearBoard();
        board.setPlayer(player);
        board.setShot(shot);
        board.setAliens(aliens);
        board.setDirection(direccion);
        board.setDeaths(deaths);
        return board;
    }

    private static Player crearPlayerHaciaDerecha() {
        Player player = new Player();
        player.keyPressed(new KeyEvent(new java.awt.Container(), KeyEvent.KEY_PRESSED,
                0, 0, KeyEvent.VK_RIGHT, KeyEvent.CHAR_UNDEFINED));
        return player;
    }

    private static Shot crearShotSinColision() {
        Shot shot = new Shot();
        shot.setX(SHOT_X);
        shot.setY(SHOT_Y);
        return shot;
    }

    private static Alien crearAlienConBombaActiva() {
        Alien alien = new Alien(ALIEN_X, ALIEN_Y);
        alien.getBomb().setX(BOMB_X);
        alien.getBomb().setY(BOMB_Y);
        alien.getBomb().setDestroyed(false);
        return alien;
    }

    // update() -> Player.act(): <PA1, PA2, PA4, PA6> (msg1 / ret1)
    @Test
    void update_IT_path1_playerReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(), DIRECCION_IZQ,0);

        ejecutarUpdate(board);

        assertEquals(PLAYER_X_FINAL, player.getX());
        assertEquals(PLAYER_Y, player.getY());
    }

    // update() -> update_shots(): <US1, US10, [US2, US3, US4]*, US2, US6, US8, US9> (msg2 / ret2)
    @Test
    void update_IT_path1_shotReal() throws Exception {
        Shot shot = crearShotSinColision();
        Alien alien = mock(Alien.class);
        when(alien.isVisible()).thenReturn(true);
        when(alien.getX()).thenReturn(ALIEN_X);
        when(alien.getY()).thenReturn(ALIEN_Y);
        when(alien.getBomb()).thenReturn(mock(Alien.Bomb.class));
        board = crearBoardUpdate(mock(Player.class), shot, List.of(alien), DIRECCION_IZQ,0);

        ejecutarUpdate(board);

        assertEquals(SHOT_Y_FINAL, shot.getY());
        assertTrue(shot.isVisible());
        verify(alien, never()).setDying(true); // US5 no se ejecuta
        assertEquals(0, board.getDeaths());
    }










    @Test
    void update_IT_path2_playerReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(),0,0);

        ejecutarUpdate(board);

        assertEquals(PLAYER_X_FINAL, player.getX());
        assertEquals(PLAYER_Y, player.getY());
    }

    
}