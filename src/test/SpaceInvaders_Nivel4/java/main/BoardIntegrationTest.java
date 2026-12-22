package main;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import space_invaders.sprites.Alien;
import space_invaders.sprites.Player;
import space_invaders.sprites.Shot;

import java.awt.event.KeyEvent;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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

    public static final int X_MIN = Commons.BORDER_LEFT;
    public static final int X_MAX = Commons.BOARD_WIDTH - Commons.BORDER_RIGHT;
    public static final int Y_MIN = 0;
    public static final int Y_MAX = Commons.BOARD_HEIGHT;

    // A un solo ciclo de la zona de invasion y del suelo, respectivamente
    public static final int ALIEN_Y_INVASION = Commons.GROUND - Commons.ALIEN_HEIGHT - Commons.GO_DOWN;
    public static final int BOMB_Y_SUELO = Commons.GROUND - Commons.BOMB_HEIGHT - Commons.BOMB_SPEED;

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

    // update_aliens() -> Alien.act(): <AA1, AA3, AA5, AA6> (msg3, msg4 / ret4, ret3)
    @Test
    void update_IT_path1_alienReal() throws Exception {
        Alien alien = new Alien(ALIEN_X, ALIEN_Y);
        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), List.of(alien), DIRECCION_IZQ ,0);

        ejecutarUpdate(board);

        assertEquals(ALIEN_X + DIRECCION_IZQ, alien.getX());
        assertEquals(ALIEN_Y, alien.getY()); // UA4 y UA7 no se ejecutan (el alien no baja)
        assertEquals(DIRECCION_IZQ, board.getDirection());
        assertTrue(board.isInGame()); // UA11 no se ejecuta
    }

    // update() -> update_bomb(): <UB1..UB4, UB6..UB10, UB14, UB15> (msg5 / ret5)
    @Test
    void update_IT_path1_bombReal() throws Exception {
        Alien alien = crearAlienConBombaActiva();
        Alien.Bomb bomb = alien.getBomb();

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(PLAYER_X_FINAL);
        when(player.getY()).thenReturn(PLAYER_Y);
        when(player.isVisible()).thenReturn(true);

        board = crearBoardUpdate(player, mock(Shot.class), List.of(alien), DIRECCION_IZQ ,0);

        ejecutarUpdate(board);

        verify(player).setDying(true); // UB9
        assertTrue(bomb.isDestroyed());
        assertEquals(BOMB_Y, bomb.getY()); // UB11 no se ejecuta
    }

    @Test
    void update_IT_path1_todoReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        Shot shot = crearShotSinColision();
        Alien alien = crearAlienConBombaActiva();
        board = crearBoardUpdate(player, shot, List.of(alien), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertAll("MM-Path 1 de update() con objetos reales",
                // msg1 / ret1: Player.act()
                () -> assertEquals(PLAYER_X_FINAL, player.getX(), "El jugador debe avanzar"),

                // msg2 / ret2: update_shots()
                () -> assertEquals(SHOT_Y_FINAL, shot.getY(), "El disparo debe subir"),
                () -> assertTrue(shot.isVisible(), "El disparo no debe desaparecer"),
                () -> assertFalse(alien.isDying(), "El alien no debe ser alcanzado"),
                () -> assertEquals(0, board.getDeaths(), "No debe contarse ninguna muerte"),

                // msg3, msg4 / ret4, ret3: update_aliens() -> Alien.act()
                () -> assertEquals(ALIEN_X + DIRECCION_IZQ, alien.getX(), "El alien debe avanzar"),
                () -> assertEquals(ALIEN_Y, alien.getY(), "El alien no debe descender"),
                () -> assertEquals(DIRECCION_IZQ, board.getDirection(), "No debe cambiar la dirección"),

                // msg5 / ret5: update_bomb(). Depende de que msg1 haya movido antes al jugador
                () -> assertTrue(player.isDying(), "La bomba debe alcanzar al jugador"),
                () -> assertTrue(alien.getBomb().isDestroyed(), "La bomba debe destruirse"),
                () -> assertEquals(BOMB_Y, alien.getBomb().getY(), "La bomba no debe seguir cayendo"),

                // <U7>: la partida no termina en update()
                () -> assertTrue(board.isInGame(), "La partida debe seguir activa")
        );
    }

    @Test
    void update_IT_path2_playerReal() throws Exception {
        Player player = new Player();
        player.setX(X_MIN+1);
        player.keyPressed(new KeyEvent(new java.awt.Container(), KeyEvent.KEY_PRESSED,
                0, 0, KeyEvent.VK_LEFT, KeyEvent.CHAR_UNDEFINED));

        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(),1,0);

        ejecutarUpdate(board);

        assertEquals(X_MIN, player.getX(), "El jugador se ha movido en la coordenada X");
        assertEquals(PLAYER_Y, player.getY(), "El jugador se ha movido en la coordenada Y");
    }

    @Test
    void update_IT_path2_shotReal() throws Exception {
        Shot shot = crearShotSinColision();
        shot.die();

        board = crearBoardUpdate(mock(Player.class), shot, new ArrayList<>(),1,0);

        ejecutarUpdate(board);

        assertEquals(SHOT_Y, shot.getY(), "El disparo se ha movido");
        assertFalse(shot.isVisible(), "El disparo es visible");
    }

    @Test
    void update_IT_path2_aliensReal() throws Exception {
        Alien alien = new Alien(X_MAX, ALIEN_Y);
        ArrayList<Alien> aliens = new ArrayList<>();
        aliens.add(alien);

        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), aliens,1,0);

        ejecutarUpdate(board);

        assertEquals(-1, board.getDirection(), "La direccion no ha cambiado");
        assertEquals(X_MAX + board.getDirection(), alien.getX(), "El alien no se ha movido en la direccion que debería");
        assertEquals(ALIEN_Y + Commons.GO_DOWN, alien.getY(), "El alien no ha bajado");
        assertTrue(alien.isVisible(), "El alien no es visible");
    }

    @Test
    void update_IT_path2_bombReal() throws Exception {
        Alien alien = new Alien(X_MAX, ALIEN_Y);
        ArrayList<Alien> aliens = new ArrayList<>();
        aliens.add(alien);
        Alien.Bomb bomb = alien.getBomb();

        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), aliens,1,0);

        ejecutarUpdateConLanzamiento(board);

        assertFalse(bomb.isDestroyed(), "La bomba está destruida");
        assertTrue(bomb.isVisible(), "La bomba no es visible");
        assertEquals(X_MAX + board.getDirection(), bomb.getX(), "La bomba se ha movido en la coordenada X");
        assertEquals(ALIEN_Y + Commons.GO_DOWN + Commons.BOMB_SPEED, bomb.getY(), "La bomba no ha bajado");
    }

    private static void ejecutarUpdateConLanzamiento(Board board) throws Exception {
        try (MockedConstruction<Random> ignored = mockConstruction(Random.class,
                (m, c) -> when(m.nextInt(15)).thenReturn(Commons.CHANCE))) {
            ejecutarUpdate(board);
        }
    }

    @Test
    void update_IT_path2_todoReal() throws Exception {
        Player player = new Player();
        player.setX(X_MIN+1);
        player.keyPressed(new KeyEvent(new java.awt.Container(), KeyEvent.KEY_PRESSED,
                0, 0, KeyEvent.VK_LEFT, KeyEvent.CHAR_UNDEFINED));
        Shot shot = crearShotSinColision();
        shot.die();
        Alien alien = new Alien(X_MAX, ALIEN_Y);
        ArrayList<Alien> aliens = new ArrayList<>();
        aliens.add(alien);
        Alien.Bomb bomb = alien.getBomb();

        board = crearBoardUpdate(player,shot, aliens,1,0);

        ejecutarUpdateConLanzamiento(board);

        assertAll("MM-Path 2 de update() con objetos reales",
                () -> assertEquals(X_MIN, player.getX(), "El jugador se ha movido en la coordenada X"),
                () -> assertEquals(PLAYER_Y, player.getY(), "El jugador se ha movido en la coordenada Y"),
                () -> assertEquals(SHOT_Y, shot.getY(), "El disparo se ha movido"),
                () -> assertFalse(shot.isVisible(), "El disparo es visible"),
                () -> assertEquals(-1, board.getDirection(), "La direccion no ha cambiado"),
                () -> assertEquals(X_MAX + board.getDirection(), alien.getX(), "El alien no se ha movido en la direccion que debería"),
                () -> assertEquals(ALIEN_Y + Commons.GO_DOWN, alien.getY(), "El alien no ha bajado"),
                () -> assertTrue(alien.isVisible(), "El alien no es visible"),
                () -> assertFalse(bomb.isDestroyed(), "La bomba está destruida"),
                () -> assertTrue(bomb.isVisible(), "La bomba no es visible"),
                () -> assertEquals(X_MAX + board.getDirection(), bomb.getX(), "La bomba se ha movido en la coordenada X"),
                () -> assertEquals(ALIEN_Y + Commons.GO_DOWN + Commons.BOMB_SPEED, bomb.getY(), "La bomba no ha bajado")
        );
    }


    // msg1 -> msg2 -> msg4 (dentro de msg3) -> msg5
    @Test
    void update_IT_ordenDeLlamadas() throws Exception {
        Player player = mock(Player.class);
        Shot shot = mock(Shot.class);
        Alien alien = mock(Alien.class);
        when(alien.isVisible()).thenReturn(true);
        when(alien.getX()).thenReturn(ALIEN_X);
        when(alien.getBomb()).thenReturn(mock(Alien.Bomb.class));

        board = crearBoardUpdate(player, shot, List.of(alien), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        InOrder orden = inOrder(player, shot, alien);
        orden.verify(player).act(); // msg1: Player.act()
        orden.verify(shot).isVisible(); // msg2: update_shots()
        orden.verify(alien).act(DIRECCION_IZQ); // msg3 -> msg4: update_aliens() -> Alien.act()
        orden.verify(alien).getBomb(); // msg5: update_bomb()
    }

    @Test
    void update_IT_path3_playerReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        player.setX(X_MAX);

        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertEquals(X_MAX, player.getX(), "El jugador ha sobrepasado el límite derecho");
        assertEquals(PLAYER_Y, player.getY(), "El jugador se ha movido en la coordenada Y");
    }

    @Test
    void update_IT_path3_shotReal() throws Exception {
        Shot shot = crearShotSinColision();
        Alien alien = mock(Alien.class);
        when(alien.isVisible()).thenReturn(true);
        when(alien.getX()).thenReturn(SHOT_X);
        when(alien.getY()).thenReturn(SHOT_Y);
        when(alien.getBomb()).thenReturn(mock(Alien.Bomb.class));

        board = crearBoardUpdate(mock(Player.class), shot, List.of(alien), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        verify(alien).setDying(true);
        assertEquals(1, board.getDeaths(), "No se ha contado la muerte del alien");
        assertFalse(shot.isVisible(), "El disparo es visible");
        assertEquals(SHOT_Y_FINAL, shot.getY(), "El disparo no ha subido");
    }

    @Test
    void update_IT_path3_aliensReal() throws Exception {
        Alien alien = new Alien(X_MIN, ALIEN_Y_INVASION);

        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), List.of(alien), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertEquals(1, board.getDirection(), "La direccion no ha cambiado");
        assertEquals(X_MIN + 1, alien.getX(), "El alien no se ha movido en la direccion que debería");
        assertEquals(ALIEN_Y_INVASION + Commons.GO_DOWN, alien.getY(), "El alien no ha bajado");
        assertFalse(board.isInGame(), "La partida no ha terminado");
        assertEquals("Invasion!", board.getMessage(), "El mensaje de fin de partida es incorrecto");
    }

    @Test
    void update_IT_path3_bombReal() throws Exception {
        Alien alien = new Alien(X_MIN, ALIEN_Y_INVASION);
        Alien.Bomb bomb = alien.getBomb();
        bomb.setY(BOMB_Y_SUELO);
        bomb.setDestroyed(false);

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(X_MAX);
        when(player.getY()).thenReturn(PLAYER_Y);
        when(player.isVisible()).thenReturn(true);

        board = crearBoardUpdate(player, mock(Shot.class), List.of(alien), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertTrue(bomb.isDestroyed(), "La bomba no se ha destruido");
        assertEquals(X_MIN, bomb.getX(), "La bomba se ha movido en la coordenada X");
        assertEquals(BOMB_Y_SUELO + Commons.BOMB_SPEED, bomb.getY(), "La bomba no ha llegado al suelo");
        verify(player, never()).setDying(true); // La bomba no alcanza al jugador
    }

    @Test
    void update_IT_path3_todoReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        player.setX(X_MAX);
        Shot shot = crearShotSinColision();
        Alien alienAlcanzado = new Alien(SHOT_X, SHOT_Y);
        Alien alienInvasor = new Alien(X_MIN, ALIEN_Y_INVASION);
        Alien.Bomb bomb = alienInvasor.getBomb();
        bomb.setY(BOMB_Y_SUELO);
        bomb.setDestroyed(false);

        board = crearBoardUpdate(player, shot, List.of(alienAlcanzado, alienInvasor), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertAll("MM-Path 3 de update() con objetos reales",
                // msg1 / ret1: Player.act()
                () -> assertEquals(X_MAX, player.getX(), "El jugador no debe sobrepasar el límite derecho"),
                () -> assertEquals(PLAYER_Y, player.getY(), "El jugador no debe moverse en la coordenada Y"),

                // msg2 / ret2: update_shots()
                () -> assertTrue(alienAlcanzado.isDying(), "El alien debe ser alcanzado"),
                () -> assertFalse(alienInvasor.isDying(), "El otro alien no debe ser alcanzado"),
                () -> assertEquals(1, board.getDeaths(), "Debe contarse una muerte"),
                () -> assertFalse(shot.isVisible(), "El disparo debe desaparecer"),
                () -> assertEquals(SHOT_Y_FINAL, shot.getY(), "El disparo debe subir"),

                // msg3, msg4 / ret4, ret3: update_aliens() -> Alien.act()
                () -> assertEquals(1, board.getDirection(), "Debe invertirse la dirección"),
                () -> assertEquals(X_MIN + 1, alienInvasor.getX(), "El alien debe avanzar hacia la derecha"),
                () -> assertEquals(ALIEN_Y_INVASION + Commons.GO_DOWN, alienInvasor.getY(), "El alien debe descender"),
                () -> assertEquals(SHOT_Y + Commons.GO_DOWN, alienAlcanzado.getY(), "Deben descender todos los aliens"),

                // msg5 / ret5: update_bomb()
                () -> assertTrue(bomb.isDestroyed(), "La bomba debe destruirse"),
                () -> assertEquals(BOMB_Y_SUELO + Commons.BOMB_SPEED, bomb.getY(), "La bomba debe llegar al suelo"),
                () -> assertFalse(player.isDying(), "La bomba no debe alcanzar al jugador"),

                // La partida termina por invasión
                () -> assertFalse(board.isInGame(), "La partida debe terminar"),
                () -> assertEquals("Invasion!", board.getMessage(), "El mensaje debe ser el de invasión")
        );
    }

    @Test
    void update_IT_path4_playerReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();

        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(), DIRECCION_IZQ, 0);

        ejecutarUpdate(board);

        assertEquals(PLAYER_X_FINAL, player.getX(), "El jugador no ha avanzado");
        assertEquals(PLAYER_Y, player.getY(), "El jugador se ha movido en la coordenada Y");
    }

    @Test
    void update_IT_path4_shotReal() throws Exception {
        Shot shot = crearShotSinColision();
        shot.setY(Commons.SHOT_SPEED);
        Alien alien = mock(Alien.class);
        when(alien.isVisible()).thenReturn(false);
        when(alien.getX()).thenReturn(SHOT_X);
        when(alien.getY()).thenReturn(Commons.SHOT_SPEED);
        when(alien.getBomb()).thenReturn(mock(Alien.Bomb.class));

        board = crearBoardUpdate(mock(Player.class), shot, List.of(alien), DIRECCION_IZQ, 1);

        ejecutarUpdate(board);

        verify(alien, never()).setDying(true); // El disparo ignora al alien
        assertEquals(1, board.getDeaths(), "Se ha contado otra muerte");
        assertFalse(shot.isVisible(), "El disparo es visible");
        assertEquals(Commons.SHOT_SPEED, shot.getY(), "El disparo se ha movido");
    }

    @Test
    void update_IT_path4_aliensReal() throws Exception {
        Alien alien = new Alien(ALIEN_X, ALIEN_Y);
        alien.die();

        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), List.of(alien), DIRECCION_IZQ, 1);

        ejecutarUpdate(board);

        assertEquals(DIRECCION_IZQ, board.getDirection(), "La direccion ha cambiado");
        assertEquals(ALIEN_X, alien.getX(), "El alien se ha movido en la coordenada X");
        assertEquals(ALIEN_Y, alien.getY(), "El alien ha bajado");
        assertFalse(alien.isVisible(), "El alien es visible");
        assertTrue(board.isInGame(), "La partida ha terminado");
    }

    @Test
    void update_IT_path4_bombReal() throws Exception {
        Alien alien = crearAlienConBombaActiva();
        alien.die();
        Alien.Bomb bomb = alien.getBomb();

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(PLAYER_X_FINAL);
        when(player.getY()).thenReturn(PLAYER_Y);
        when(player.isVisible()).thenReturn(true);

        board = crearBoardUpdate(player, mock(Shot.class), List.of(alien), DIRECCION_IZQ, 1);

        ejecutarUpdate(board);

        verify(player).setDying(true); // La bomba alcanza al jugador
        assertTrue(bomb.isDestroyed(), "La bomba no se ha destruido");
        assertEquals(BOMB_X, bomb.getX(), "La bomba se ha movido en la coordenada X");
        assertEquals(BOMB_Y, bomb.getY(), "La bomba ha seguido cayendo");
    }

    @Test
    void update_IT_path4_todoReal() throws Exception {
        Player player = crearPlayerHaciaDerecha();
        Shot shot = crearShotSinColision();
        shot.setY(Commons.SHOT_SPEED);
        Alien alien = crearAlienConBombaActiva();
        alien.setX(SHOT_X);
        alien.setY(Commons.SHOT_SPEED);
        alien.die();
        Alien.Bomb bomb = alien.getBomb();

        board = crearBoardUpdate(player, shot, List.of(alien), DIRECCION_IZQ, 1);

        ejecutarUpdate(board);

        assertAll("MM-Path 4 de update() con objetos reales",
                // msg1 / ret1: Player.act()
                () -> assertEquals(PLAYER_X_FINAL, player.getX(), "El jugador debe avanzar"),
                () -> assertEquals(PLAYER_Y, player.getY(), "El jugador no debe moverse en la coordenada Y"),

                // msg2 / ret2: update_shots()
                () -> assertFalse(alien.isDying(), "El disparo debe ignorar al alien"),
                () -> assertEquals(1, board.getDeaths(), "No debe contarse otra muerte"),
                () -> assertFalse(shot.isVisible(), "El disparo debe desaparecer"),
                () -> assertEquals(Commons.SHOT_SPEED, shot.getY(), "El disparo no debe seguir subiendo"),

                // msg3 / ret3: update_aliens(). No se llama a Alien.act()
                () -> assertEquals(DIRECCION_IZQ, board.getDirection(), "No debe cambiar la dirección"),
                () -> assertEquals(SHOT_X, alien.getX(), "El alien no debe avanzar"),
                () -> assertEquals(Commons.SHOT_SPEED, alien.getY(), "El alien no debe descender"),
                () -> assertFalse(alien.isVisible(), "El alien debe seguir sin ser visible"),

                // msg4 / ret4: update_bomb(). Depende de que msg1 haya movido antes al jugador
                () -> assertTrue(player.isDying(), "La bomba debe alcanzar al jugador"),
                () -> assertTrue(bomb.isDestroyed(), "La bomba debe destruirse"),
                () -> assertEquals(BOMB_Y, bomb.getY(), "La bomba no debe seguir cayendo"),

                // <U7>: la partida no termina en update()
                () -> assertTrue(board.isInGame(), "La partida debe seguir activa")
        );
    }

    // update() -> Player.act(): <PA1, PA2, PA4, PA6> (msg1 / ret1)
    @Test
    void update_IT_path5_playerReal() throws Exception {
        Player player = new Player();
        player.setX(PLAYER_X + PLAYER_DX);
        board = crearBoardUpdate(player, mock(Shot.class), new ArrayList<>(), DIRECCION_IZQ,0);
        board.setDeaths(24);

        ejecutarUpdate(board);

        assertEquals(PLAYER_X + PLAYER_DX, player.getX());
        assertEquals(PLAYER_Y, player.getY());
    }

    // update() -> update_shots(): <US1, US10, [US2, US3, US4]*, US2, US6, US8, US9> (msg2 / ret2)
    @Test
    void update_IT_path5_shotReal() throws Exception {
        Shot shot = crearShotSinColision();
        Alien alien = mock(Alien.class);
        when(alien.isVisible()).thenReturn(true);
        when(alien.getX()).thenReturn(ALIEN_X);
        when(alien.getY()).thenReturn(ALIEN_Y);
        when(alien.getBomb()).thenReturn(mock(Alien.Bomb.class));
        board = crearBoardUpdate(mock(Player.class), shot, List.of(alien), DIRECCION_IZQ,0);
        board.setDeaths(24);

        ejecutarUpdate(board);

        assertEquals(SHOT_Y_FINAL, shot.getY());
        assertTrue(shot.isVisible());
        verify(alien, never()).setDying(true); // US5 no se ejecuta
    }

    // update_aliens() -> Alien.act(): <AA1, AA3, AA5, AA6> (msg3, msg4 / ret4, ret3)
    @Test
    void update_IT_path5_alienReal() throws Exception {
        Alien alien = new Alien(ALIEN_X, ALIEN_Y);
        board = crearBoardUpdate(mock(Player.class), mock(Shot.class), List.of(alien), DIRECCION_IZQ ,0);
        board.setDeaths(24);

        ejecutarUpdate(board);

        assertEquals(ALIEN_X + DIRECCION_IZQ, alien.getX());
        assertEquals(ALIEN_Y, alien.getY()); // UA4 y UA7 no se ejecutan (el alien no baja)
        assertEquals(DIRECCION_IZQ, board.getDirection());
    }

    // update() -> update_bomb(): <UB1..UB4, UB6..UB10, UB14, UB15> (msg5 / ret5)
    @Test
    void update_IT_path5_bombReal() throws Exception {
        Alien alien = crearAlienConBombaActiva();
        Alien.Bomb bomb = alien.getBomb();

        Player player = mock(Player.class);
        when(player.getX()).thenReturn(PLAYER_X_FINAL);
        when(player.getY()).thenReturn(PLAYER_Y);
        when(player.isVisible()).thenReturn(true);

        board = crearBoardUpdate(player, mock(Shot.class), List.of(alien), DIRECCION_IZQ ,0);
        board.setDeaths(24);

        ejecutarUpdate(board);

        verify(player).setDying(true); // UB9
        assertTrue(bomb.isDestroyed());
        assertEquals(BOMB_Y, bomb.getY()); // UB11 no se ejecuta
    }

    @Test
    void update_IT_path5_todoReal() throws Exception {
        Player player = new Player();
        player.setX(PLAYER_X + PLAYER_DX);
        Shot shot = crearShotSinColision();
        Alien alien = crearAlienConBombaActiva();
        board = crearBoardUpdate(player, shot, List.of(alien), DIRECCION_IZQ, 0);
        board.setDeaths(24);

        ejecutarUpdate(board);

        assertAll("MM-Path 1 de update() con objetos reales",
                // msg1 / ret1: Player.act()
                () -> assertEquals(PLAYER_X_FINAL, player.getX(), "El jugador no debe avanzar"),

                // msg2 / ret2: update_shots()
                () -> assertEquals(SHOT_Y_FINAL, shot.getY(), "El disparo debe subir"),
                () -> assertTrue(shot.isVisible(), "El disparo no debe desaparecer"),
                () -> assertFalse(alien.isDying(), "El alien no debe ser alcanzado"),

                // msg3, msg4 / ret4, ret3: update_aliens() -> Alien.act()
                () -> assertEquals(ALIEN_X + DIRECCION_IZQ, alien.getX(), "El alien debe avanzar"),
                () -> assertEquals(ALIEN_Y, alien.getY(), "El alien no debe descender"),
                () -> assertEquals(DIRECCION_IZQ, board.getDirection(), "No debe cambiar la dirección"),

                // msg5 / ret5: update_bomb(). Depende de que msg1 haya movido antes al jugador
                () -> assertTrue(player.isDying(), "La bomba debe alcanzar al jugador"),
                () -> assertTrue(alien.getBomb().isDestroyed(), "La bomba debe destruirse"),
                () -> assertEquals(BOMB_Y, alien.getBomb().getY(), "La bomba no debe seguir cayendo"),

                // <U7>: la partida no termina en update()
                () -> assertEquals("Game won!", board.getMessage(), "El mensaje no es Game won!"),
                () -> assertFalse(board.isInGame(), "La partida debe terminar")
        );
    }
}