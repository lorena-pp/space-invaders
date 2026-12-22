# language: es
Característica: Mover la nave
  Como jugador
  Quiero mover la nave de izquierda a derecha
  Para esquivar las bombas y apuntar a los alienígenas

  Antecedentes:
    Dado que el jugador ha iniciado una partida

  @PA-01
  Escenario: PA-01 - La nave se mueve hacia la izquierda
    Dado que la nave no se encuentra en el límite izquierdo de la ventana
    Cuando mantiene pulsada la flecha izquierda
    Entonces la nave se desplaza hacia la izquierda
    Y al soltar la flecha izquierda la nave se detiene

  @PA-02
  Escenario: PA-02 - La nave se mueve hacia la derecha
    Dado que la nave no se encuentra en el límite derecho de la ventana
    Cuando mantiene pulsada la flecha derecha
    Entonces la nave se desplaza hacia la derecha
    Y al soltar la flecha derecha la nave se detiene

  @PA-03
  Escenario: PA-03 - La nave no sobrepasa el límite izquierdo
    Dado que la nave se encuentra cerca del límite izquierdo de la ventana
    Cuando mantiene pulsada la flecha izquierda
    Entonces la nave llega al borde de la izquierda y no lo sobrepasa

  @PA-04
  Escenario: PA-04 - La nave no sobrepasa el límite derecho
    Dado que la nave se encuentra cerca del límite derecho de la ventana
    Cuando mantiene pulsada la flecha derecha
    Entonces la nave llega al borde de la derecha y no lo sobrepasa
