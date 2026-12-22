package aceptacion;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import main.Board;
import main.Commons;
import space_invaders.sprites.Alien;
import space_invaders.sprites.Player;
import space_invaders.sprites.Shot;

import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.*;

public class PasosJuego {

    private static final int CERCA = 20;

    private Partida partida;
    private int xInicial;
    private Alien objetivo;
    private Alien.Bomb bomba;

    @Dado("que el jugador ha iniciado una partida")
    public void iniciarPartida() throws Exception {
        partida = new Partida();
        assertTrue(partida.tablero().isInGame());
    }

    // --- Mover la nave ---

    @Dado("que la nave no se encuentra en el límite {word} de la ventana")
    public void naveFueraDelLimite(String lado) {
        assertNotEquals(borde(lado), nave().getX());
    }

    @Dado("que la nave se encuentra cerca del límite {word} de la ventana")
    public void naveCercaDelLimite(String lado) {
        partida.pulsar(flecha(lado));
        partida.avanzarHasta("la nave está cerca del límite " + lado, 200,
                () -> Math.abs(nave().getX() - borde(lado)) <= CERCA);
        partida.soltar(flecha(lado));
        assertNotEquals(borde(lado), nave().getX(), "La nave aún no debe estar en el borde");
    }

    @Cuando("mantiene pulsada la flecha {word}")
    public void mantenerFlecha(String sentido) {
        xInicial = nave().getX();
        partida.pulsar(flecha(sentido));
    }

    @Entonces("la nave se desplaza hacia la {word}")
    public void naveSeDesplaza(String sentido) {
        int signo = esDerecha(sentido) ? 1 : -1;
        int anterior = xInicial;
        for (int i = 0; i < 10; i++) {
            partida.avanzar();
            assertTrue((nave().getX() - anterior) * signo > 0, "La nave debe avanzar hacia la " + sentido);
            anterior = nave().getX();
        }
    }

    @Entonces("al soltar la flecha {word} la nave se detiene")
    public void naveSeDetiene(String sentido) {
        partida.soltar(flecha(sentido));
        int x = nave().getX();
        partida.avanzar(20);
        assertEquals(x, nave().getX());
    }

    @Entonces("la nave llega al borde de la {word} y no lo sobrepasa")
    public void naveEnElBorde(String sentido) {
        int borde = borde(sentido);
        partida.avanzarHasta("la nave llega al borde", CERCA, () -> nave().getX() == borde);
        // La flecha sigue pulsada
        for (int i = 0; i < 20; i++) {
            partida.avanzar();
            assertEquals(borde, nave().getX());
        }
    }

    // --- Disparar a los alienígenas ---

    @Dado("que no hay ningún disparo visible en la pantalla")
    public void sinDisparo() {
        assertFalse(disparo().isVisible());
    }

    @Cuando("pulsa la barra espaciadora")
    public void disparar() {
        partida.pulsar(KeyEvent.VK_SPACE);
        partida.soltar(KeyEvent.VK_SPACE);
    }

    @Entonces("aparece un disparo que sube por la pantalla")
    public void disparoSube() {
        assertTrue(disparo().isVisible(), "El disparo debe verse");
        int anterior = disparo().getY();
        for (int i = 0; i < 10; i++) {
            partida.avanzar();
            assertTrue(disparo().isVisible(), "El disparo debe seguir viéndose");
            assertTrue(disparo().getY() < anterior, "El disparo debe subir");
            anterior = disparo().getY();
        }
    }

    @Dado("que ha disparado a un alienígena")
    public void dispararAlienigena() {
        partida.avanzarHasta("hay un alienígena a tiro", 100, () -> (objetivo = alienATiro()) != null);
        disparar();
        assertTrue(disparo().isVisible());
        assertTrue(objetivo.isVisible());
    }

    @Cuando("el disparo impacta con el alienígena")
    public void disparoImpacta() {
        partida.avanzarHasta("el disparo impacta", 100, () -> objetivo.isDying());
    }

    @Entonces("el alienígena desaparece")
    public void alienigenaDesaparece() {
        assertFalse(objetivo.isVisible(), "El alienígena alcanzado debe desaparecer");
        assertFalse(disparo().isVisible(), "El disparo debe desaparecer tras el impacto");
        assertEquals(Commons.NUMBER_OF_ALIENS_TO_DESTROY - 1,
                partida.tablero().getAliens().stream().filter(Alien::isVisible).count(),
                "Solo debe desaparecer un alienígena");
    }

    // --- Ser eliminado por una bomba ---

    @Dado("que algún alienígena ha lanzado una bomba")
    public void bombaLanzada() {
        partida.avanzarHasta("hay una bomba en pantalla", 1000, () -> (bomba = bombaActiva()) != null);
    }

    @Cuando("la bomba alcanza la nave")
    public void bombaAlcanzaNave() {
        // El jugador se coloca debajo de la bomba y espera a que caiga
        int centro = Commons.PLAYER_WIDTH / 2;
        int tecla = bomba.getX() > nave().getX() + centro ? KeyEvent.VK_RIGHT : KeyEvent.VK_LEFT;
        partida.pulsar(tecla);
        partida.avanzarHasta("la nave está bajo la bomba", 200, () -> nave().isDying()
                || Math.abs(bomba.getX() - nave().getX() - centro) <= centro);
        partida.soltar(tecla);
        partida.avanzarHasta("la bomba alcanza la nave", 400, () -> nave().isDying());
    }

    @Entonces("la nave es destruida")
    public void naveDestruida() {
        assertFalse(nave().isVisible());
    }

    @Entonces("la partida termina con el mensaje {string}")
    public void partidaTermina(String mensaje) {
        partida.avanzar();
        assertFalse(partida.tablero().isInGame());
        assertEquals(mensaje, partida.tablero().getMessage());
    }

    // --- Auxiliares ---

    private Player nave() {
        return partida.tablero().getPlayer();
    }

    private Shot disparo() {
        return partida.tablero().getShot();
    }

    private Alien.Bomb bombaActiva() {
        return partida.tablero().getAliens().stream()
                .map(Alien::getBomb)
                .filter(b -> !b.isDestroyed())
                .findFirst().orElse(null);
    }

    /** Alienígena de la fila inferior que estará sobre la nave cuando llegue el disparo, o null. */
    private Alien alienATiro() {
        int filaInferior = partida.tablero().getAliens().stream().mapToInt(Alien::getY).max().orElseThrow();
        int ciclos = (nave().getY() - filaInferior - Commons.ALIEN_HEIGHT) / Commons.SHOT_SPEED;
        int xDisparo = nave().getX() + Commons.PLAYER_WIDTH / 2;
        int margen = 3;
        return partida.tablero().getAliens().stream()
                .filter(a -> a.isVisible() && a.getY() == filaInferior)
                .filter(a -> {
                    int x = a.getX() + partida.tablero().getDirection() * ciclos;
                    return xDisparo >= x + margen && xDisparo <= x + Commons.ALIEN_WIDTH - margen;
                })
                .findFirst().orElse(null);
    }

    private static boolean esDerecha(String sentido) {
        return switch (sentido) {
            case "derecha", "derecho" -> true;
            case "izquierda", "izquierdo" -> false;
            default -> throw new IllegalArgumentException(sentido);
        };
    }

    private static int flecha(String sentido) {
        return esDerecha(sentido) ? KeyEvent.VK_RIGHT : KeyEvent.VK_LEFT;
    }

    private static int borde(String sentido) {
        return esDerecha(sentido) ? Board.X_MAX : Board.X_MIN;
    }
}
