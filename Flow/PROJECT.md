# SLOT MACHINE V2 - ESPECIFICACIÓN DEFINITIVA

# Descripción General

Slot Machine V2 es una tragamonedas de 5 carriles desarrollada bajo una arquitectura desacoplada de la interfaz gráfica.

La lógica del juego debe funcionar completamente en consola antes de implementar JavaFX.

---

# Estructura de la Máquina

## Carriles

La máquina posee:

* 5 carriles verticales.

Cada carril contiene:

* 44 posiciones.

Los símbolos pueden repetirse dentro del carril.

Cada carril posee su propio orden de símbolos.

---

## Área Visible

Aunque cada carril posee 44 posiciones:

Solo se muestran:

* 3 símbolos por carril.

Resultado visible:

```text
3 filas × 5 columnas
```

Ejemplo:

```text
LEON     TIGRE    MONO     OSO      LEON
OSO      LEON     MONO     TIGRE    LEON
JIRAFA   OSO      LEON     MONO     TIGRE
```

---

# Sistema de Giro

Cada carril gira independientemente.

Para cada giro se genera una cantidad aleatoria de movimientos.

Ejemplo:

```text
Carril 1 = 84 movimientos
Carril 2 = 117 movimientos
Carril 3 = 92 movimientos
Carril 4 = 136 movimientos
Carril 5 = 71 movimientos
```

La posición final se obtiene mediante:

```text
offsetFinal = movimientos % 44
```

---

# Líneas de Juego

Inicialmente existen 3 líneas.

## Línea Superior

```text
[0][0] [0][1] [0][2] [0][3] [0][4]
```

## Línea Central

```text
[1][0] [1][1] [1][2] [1][3] [1][4]
```

## Línea Inferior

```text
[2][0] [2][1] [2][2] [2][3] [2][4]
```

---

# Sistema de Apuestas

## Apuesta Base

```text
10 créditos
```

## Doblado de Apuesta

El jugador puede doblar la apuesta hasta 5 veces.

Valores disponibles:

```text
10
20
40
80
160
320
```

---

# Líneas Activas

El jugador puede activar:

```text
1 línea
2 líneas
3 líneas
```

Costo del giro:

```text
Apuesta por línea × Líneas activas
```

Ejemplo:

```text
20 créditos por línea
3 líneas activas

Costo total = 60 créditos
```

---

# Símbolos

## Símbolos Normales

```text
1
2
3
4
5
6
7
8
9
10
11
12
```

## Símbolo Especial

```text
WILD
```

---

# Distribución Oficial por Carril

Cada carril contiene 44 posiciones.

Distribución:

```text
Símbolo 1  = 6

Símbolo 2  = 5
Símbolo 3  = 5

Símbolo 4  = 4
Símbolo 5  = 4
Símbolo 6  = 4

Símbolo 7  = 3
Símbolo 8  = 3
Símbolo 12 = 3

Símbolo 9  = 2

Símbolo 11 = 1

Símbolo 10 = 1

WILD = 3
```

Total:

```text
44 posiciones
```

---

# WILD

## Función Principal

El WILD es un comodín.

Puede reemplazar cualquier símbolo normal para completar combinaciones.

Ejemplo:

```text
LEON LEON WILD LEON LEON
```

Resultado:

```text
5 LEONES
```

---

## Activador de Bonus

Si aparecen:

```text
3 o más WILD visibles
```

se activa el Bonus Game.

No importa la cantidad de líneas activas.

Se revisa toda la matriz visible.

---

# PAYTABLE OFICIAL

## Símbolo 1

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x25    |
| 5        | x100   |

---

## Símbolo 2

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x25    |
| 5        | x100   |

---

## Símbolo 3

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x25    |
| 5        | x100   |

---

## Símbolo 4

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x40    |
| 5        | x150   |

---

## Símbolo 5

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x40    |
| 5        | x150   |

---

## Símbolo 6

| Aciertos | Premio |
| -------- | ------ |
| 3        | x5     |
| 4        | x40    |
| 5        | x150   |

---

## Símbolo 7

| Aciertos | Premio |
| -------- | ------ |
| 2        | x5     |
| 3        | x30    |
| 4        | x100   |
| 5        | x750   |

---

## Símbolo 8

| Aciertos | Premio |
| -------- | ------ |
| 2        | x5     |
| 3        | x30    |
| 4        | x100   |
| 5        | x750   |

---

## Símbolo 12

| Aciertos | Premio |
| -------- | ------ |
| 2        | x5     |
| 3        | x30    |
| 4        | x100   |
| 5        | x750   |

---

## Símbolo 9

| Aciertos | Premio |
| -------- | ------ |
| 2        | x5     |
| 3        | x40    |
| 4        | x400   |
| 5        | x2000  |

---

## Símbolo 11

| Aciertos | Premio |
| -------- | ------ |
| 3        | x100   |
| 4        | x500   |
| 5        | x2000  |

---

## Símbolo 10

| Aciertos | Premio |
| -------- | ------ |
| 2        | x10    |
| 3        | x100   |
| 4        | x1000  |
| 5        | x10000 |

---

# Cálculo de Premios

Fórmula:

```text
Premio = Apuesta × Multiplicador
```

Ejemplo:

```text
Apuesta = 10

5 símbolos tipo 10

10 × 10000

Premio = 100.000 créditos
```

---

# BONUS GAME

## Activación

Se activa cuando aparecen:

```text
3 o más WILD visibles
```

en cualquier posición de la matriz.

---

# Selección del Símbolo Bonus

Al activarse el bonus:

* La matriz queda congelada.
* Aparece un marco luminoso.
* El marco se mueve aleatoriamente entre las 15 posiciones visibles.
* El jugador pulsa el botón DETENER.

El símbolo donde se encuentra el marco al detenerse se convierte en el Símbolo Bonus.

Ejemplo:

```text
Símbolo Bonus = LEON
```

---

# Tiradas Gratis

Al iniciar el bonus:

```text
10 Free Spins
```

---

# Mecánica Especial del Bonus

Durante las tiradas gratis:

El símbolo seleccionado puede combinar entre sí en cualquier posición visible.

No se consideran las líneas tradicionales.

Ejemplo:

```text
LEON   TIGRE  LEON   OSO    LEON
MONO   LEON   JIRAFA LEON   MONO
OSO    TIGRE  LEON   MONO   TIGRE
```

Cantidad:

```text
6 LEONES
```

Resultado:

```text
Premio máximo de LEON
```

---

# Regla del WILD Durante el Bonus

El WILD NO cuenta como el símbolo bonus.

Ejemplo:

```text
LEON
LEON
WILD
LEON
```

Resultado:

```text
3 LEONES
1 WILD
```

---

# Re-Trigger

Si durante los juegos gratis aparecen nuevamente:

```text
3 o más WILD
```

entonces:

```text
+10 Free Spins
```

---

# Reglas del Re-Trigger

* No se selecciona un nuevo símbolo.
* No se reinicia el bonus.
* El símbolo bonus permanece igual.

Ejemplo:

```text
Símbolo Bonus = LEON
```

Aparecen:

```text
3 WILD
```

Resultado:

```text
+10 Free Spins
```

Símbolo Bonus:

```text
LEON
```

permanece activo.

---

# Fin del Bonus

El bonus termina cuando:

```text
Free Spins = 0
```

Al finalizar:

```text
Volver al juego normal.
```

---

# Arquitectura Inicial

## Model

```text
Symbol
Reel
Payline
Bet
SpinResult
BonusGame
BonusResult
```

## Services

```text
SlotMachine
PrizeCalculator
BonusManager
GameService
```

## Consola

```text
ConsoleUI
```

## JavaFX

```text
MainController
AnimationManager
ReelView
BonusView
```

---

# Principio de Desarrollo

Fase 1:

```text
Motor completo en consola
```

Fase 2:

```text
Pruebas de equilibrio
```

Fase 3:

```text
Implementación JavaFX
```

Fase 4:

```text
Animaciones
Efectos visuales
Sonidos
Persistencia de datos
```

La lógica del juego nunca debe depender de JavaFX.

JavaFX solo debe representar visualmente el estado del motor.
