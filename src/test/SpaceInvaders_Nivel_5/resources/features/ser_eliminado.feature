# language: es
Característica: Ser eliminado por una bomba
  Como jugador
  Quiero que las bombas alienígenas puedan eliminarme
  Para que la partida suponga un reto

  @PA-07
  Escenario: PA-07 - Una bomba destruye la nave
    Dado que el jugador ha iniciado una partida
    Y que algún alienígena ha lanzado una bomba
    Cuando la bomba alcanza la nave
    Entonces la nave es destruida
    Y la partida termina con el mensaje "Game Over"
