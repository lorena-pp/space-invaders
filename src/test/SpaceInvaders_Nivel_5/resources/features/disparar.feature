# language: es
Característica: Disparar a los alienígenas
  Como jugador
  Quiero disparar a los alienígenas
  Para eliminarlos antes de que lleguen al suelo

  Antecedentes:
    Dado que el jugador ha iniciado una partida

  @PA-05
  Escenario: PA-05 - La nave dispara
    Dado que no hay ningún disparo visible en la pantalla
    Cuando pulsa la barra espaciadora
    Entonces aparece un disparo que sube por la pantalla

  @PA-06
  Escenario: PA-06 - Un disparo elimina a un alienígena
    Dado que ha disparado a un alienígena
    Cuando el disparo impacta con el alienígena
    Entonces el alienígena desaparece
