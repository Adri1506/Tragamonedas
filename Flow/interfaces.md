# Interfaces entre Componentes - Slot Machine V2

## Visión General

Este documento define las interfaces entre los componentes del sistema Slot Machine V2. Las interfaces establecen contratos claros entre capas, facilitando testing, mantenimiento y extensibilidad.

---

## Principios de Diseño de Interfaces

### 1. Separación de Responsabilidades
Cada interfaz tiene una responsabilidad única y bien definida.

### 2. Acoplamiento Débil
Las dependencias son hacia abstracciones, no hacia implementaciones concretas.

### 3. Cohesión Alta
Los métodos de una interfaz están relacionados entre sí.

### 4. Estabilidad
Las interfaces no cambian frecuentemente; los cambios se manejan con versionado.

---

## Interfaces de Dominio

### Symbol (Enum)

**Propósito:** Definir todos los símbolos disponibles

```java
public enum Symbol {
    SYMBOL_1(1, "Símbolo 1"),
    SYMBOL_2(2, "Símbolo 2"),
    // ... más símbolos
    WILD(0, "WILD");
    
    private final int id;
    private final String displayName;
    
    // Métodos
    public int getId();
    public String getDisplayName();
    public boolean isWild();
    public boolean isNormalSymbol();
    public static Symbol fromId(int id);
}
```

**Responsabilidades:**
- Identificar tipos de símbolo
- Proporcionar información de visualización
- Facilitar serialización/deserialización

**Dependencias:** Ninguna

---

### ReelInterface

**Propósito:** Abstracción para carriles

```java
public interface ReelInterface {
    // Métodos principales
    void spin(int movements);
    List<Symbol> getVisibleSymbols();
    Symbol getSymbolAtPosition(int position);
    
    // Getters
    int getReelNumber();
    int getCurrentPosition();
    List<Symbol> getAllSymbols();
}
```

**Implementación:** Reel.java

**Responsabilidades:**
- Almacenar 44 posiciones de símbolos
- Calcular posición final después de giros
- Proporcionar símbolos visibles

**Dependencias:** Symbol

---

### PaylineInterface

**Propósito:** Abstracción para líneas de juego

```java
public interface PaylineInterface {
    // Métodos principales
    Symbol[] extractSymbols(Symbol[][] visibleMatrix);
    
    // Getters
    String getName();
    int[] getRowPositions();
    
    // Constantes estáticas
    PaylineInterface SUPERIOR = ...;
    PaylineInterface CENTRAL = ...;
    PaylineInterface INFERIOR = ...;
    
    static List<PaylineInterface> getAllPaylines();
}
```

**Implementación:** Payline.java

**Responsabilidades:**
- Definir ruta de línea de juego
- Extraer símbolos de matriz visible
- Proporcior líneas predefinidas

**Dependencias:** Symbol

---

### BetInterface

**Propósito:** Abstracción para apuestas

```java
public interface BetInterface {
    // Métodos principales
    long getTotalBet();
    long calculatePrize(long multiplier);
    
    // Getters
    long getBetPerLine();
    int getActiveLines();
    
    // Setters con validación
    void setBetPerLine(long betPerLine);
    void setActiveLines(int activeLines);
    
    // Métodos estáticos
    static long[] getAvailableBetValues();
    static int[] getAvailableActiveLines();
    static BetInterface createDefault();
}
```

**Implementación:** Bet.java

**Responsabilidades:**
- Almacenar estado de apuesta
- Validar valores
- Calcular costos y premios

**Dependencias:** Ninguna

---

## Interfaces de Resultado

### SpinResultInterface

**Propósito:** Abstracción para resultados de giro

```java
public interface SpinResultInterface {
    // Métodos principales
    long getTotalPrize();
    boolean hasPrizes();
    Symbol getSymbolAt(int row, int col);
    
    // Getters
    Symbol[][] getVisibleMatrix();
    int[] getReelMovements();
    List<PrizeInterface> getPrizes();
    boolean isBonusTriggered();
    int getWildCount();
}
```

**Implementación:** SpinResult.java

**Responsabilidades:**
- Almacenar resultado completo de giro
- Mantener matriz visible y movimientos
- Calcular premios totales

**Dependencias:** Symbol, PrizeInterface

---

### PrizeInterface

**Propósito:** Abstracción para premios

```java
public interface PrizeInterface {
    // Getters
    Symbol getSymbol();
    int getCount();
    long getMultiplier();
    long getAmount();
    String getLineName();
    
    // Métodos de utilidad
    boolean isLinePrize();
    boolean isScatterPrize();
}
```

**Implementación:** SpinResult.Prize (clase interna)

**Responsabilidades:**
- Representar un premio individual
- Distinguir entre premios de línea y scatter

**Dependencias:** Symbol

---

### BonusResultInterface

**Propósito:** Abstracción para resultados de bonus

```java
public interface BonusResultInterface {
    // Métodos principales
    boolean hasPrize();
    boolean isReTriggerEligible();
    
    // Getters
    Symbol[][] getVisibleMatrix();
    Symbol getBonusSymbol();
    int getBonusSymbolCount();
    long getPrize();
    boolean isReTrigger();
    int getWildCount();
}
```

**Implementación:** BonusResult.java

**Responsabilidades:**
- Almacenar resultado de tirada de bonus
- Indicar si hubo re-trigger
- Mantener conteo de símbolos

**Dependencias:** Symbol

---

## Interfaces de Estado

### BonusGameInterface

**Propósito:** Abstracción para estado del bonus

```java
public interface BonusGameInterface {
    // Enum de estados
    enum State {
        INACTIVE,
        SELECTING_SYMBOL,
        FREE_SPINS_ACTIVE,
        COMPLETED
    }
    
    // Métodos de transición
    void startBonusSelection();
    void selectBonusSymbol(Symbol symbol);
    void playFreeSpin(BonusResultInterface result);
    void forceComplete();
    void reset();
    
    // Getters
    State getState();
    Symbol getBonusSymbol();
    int getRemainingFreeSpins();
    int getTotalFreeSpins();
    long getTotalBonusPrize();
    List<BonusResultInterface> getBonusResults();
    
    // Métodos de consulta
    boolean isActive();
    boolean isSelectingSymbol();
    boolean isCompleted();
}
```

**Implementación:** BonusGame.java

**Responsabilidades:**
- Mantener máquina de estados
- Gestionar transiciones
- Almacenar estado del bonus

**Dependencias:** Symbol, BonusResultInterface

---

## Interfaces de Servicio

### SlotMachineInterface

**Propósito:** Abstracción para coordinador principal

```java
public interface SlotMachineInterface {
    // Métodos principales
    SpinResultInterface spin(BetInterface bet);
    BonusResultInterface playBonusFreeSpin(Symbol bonusSymbol);
    
    // Getters
    List<ReelInterface> getReels();
    PrizeCalculatorInterface getPrizeCalculator();
    BonusManagerInterface getBonusManager();
}
```

**Implementación:** SlotMachine.java

**Responsabilidades:**
- Coordinar giros de carriles
- Generar movimientos aleatorios
- Obtener matriz visible
- Coordinar con otros servicios

**Dependencias:** ReelInterface, PrizeCalculatorInterface, BonusManagerInterface, BetInterface, SpinResultInterface, BonusResultInterface

---

### PrizeCalculatorInterface

**Propósito:** Abstracción para cálculo de premios

```java
public interface PrizeCalculatorInterface {
    // Métodos principales
    List<PrizeInterface> calculateLinePrizes(Symbol[][] visibleMatrix, BetInterface bet);
    long calculateScatterPrize(Symbol bonusSymbol, int count, long betPerLine);
    
    // Métodos estáticos
    static Map<Integer, Long> getPaytableForSymbol(Symbol symbol);
    static boolean hasPaytable(Symbol symbol);
}
```

**Implementación:** PrizeCalculator.java

**Responsabilidades:**
- Almacenar paytable oficial
- Calcular premios por líneas
- Calcular premios scatter

**Dependencias:** Symbol, PaylineInterface, BetInterface, PrizeInterface

---

### BonusManagerInterface

**Propósito:** Abstracción para gestión de bonus

```java
public interface BonusManagerInterface {
    // Métodos principales
    void startBonus(long betPerLine);
    void selectBonusSymbol(Symbol symbol);
    void processFreeSpin(BonusResultInterface result);
    void forceComplete();
    void reset();
    
    // Getters
    BonusGameInterface.State getState();
    Symbol getBonusSymbol();
    int getRemainingFreeSpins();
    long getTotalBonusPrize();
    long getCurrentBet();
    
    // Métodos de consulta
    boolean isActive();
    boolean isSelectingSymbol();
    boolean isCompleted();
}
```

**Implementación:** BonusManager.java

**Responsabilidades:**
- Gestionar máquina de estados del bonus
- Coordinar selección de símbolo
- Procesar tiradas gratis

**Dependencies:** BonusGameInterface, Symbol, BonusResultInterface

---

### GameServiceInterface

**Propósito:** Abstracción para orquestación de juego

```java
public interface GameServiceInterface {
    // Métodos principales
    SpinResultInterface executeSpin();
    BonusResultInterface executeBonusFreeSpin();
    void selectBonusSymbol(Symbol symbol);
    
    // Métodos de configuración
    void setBetPerLine(long betPerLine);
    void setActiveLines(int activeLines);
    void addCredits(long amount);
    
    // Getters
    long getCredits();
    BetInterface getCurrentBet();
    BonusManagerInterface getBonusManager();
    SlotMachineInterface getSlotMachine();
    
    // Métodos de consulta
    boolean canSpin();
    boolean canAffordCurrentBet();
    
    // Reset
    void reset(long initialCredits);
}
```

**Implementación:** GameService.java

**Responsabilidades:**
- Orquestar flujos completos de juego
- Gestionar créditos del jugador
- Validar condiciones antes de ejecutar

**Dependencias:** SlotMachineInterface, BonusManagerInterface, BetInterface, SpinResultInterface, BonusResultInterface

---

## Interfaces de Presentación

### ConsoleUIInterface

**Propósito:** Abstracción para interfaz de consola

```java
public interface ConsoleUIInterface {
    // Métodos principales
    void start();
    void executeSpin();
    void configureBet();
    void showCredits();
    void showPaytable();
    
    // Métodos de utilidad
    void printVisibleMatrix(Symbol[][] matrix);
    void handleBonusSelection();
}
```

**Implementación:** ConsoleUI.java

**Responsabilidades:**
- Mostrar menú y opciones
- Capturar entrada del usuario
- Mostrar resultados del juego
- Manejar flujos de bonus

**Dependencias:** GameServiceInterface, Symbol, SpinResultInterface, BonusResultInterface

---

## Diagrama de Dependencias de Interfaces

```mermaid
classDiagram
    class Symbol {
        <<enum>>
        +int id
        +String displayName
        +isWild() bool
        +isNormalSymbol() bool
    }
    
    class ReelInterface {
        <<interface>>
        +spin(int movements)
        +getVisibleSymbols() List~Symbol~
        +getSymbolAtPosition(int position) Symbol
    }
    
    class PaylineInterface {
        <<interface>>
        +extractSymbols(Symbol[][] matrix) Symbol[]
        +getName() String
        +getRowPositions() int[]
    }
    
    class BetInterface {
        <<interface>>
        +getTotalBet() long
        +calculatePrize(long multiplier) long
        +getBetPerLine() long
        +getActiveLines() int
    }
    
    class SpinResultInterface {
        <<interface>>
        +getTotalPrize() long
        +hasPrizes() bool
        +getSymbolAt(int row, int col) Symbol
        +getVisibleMatrix() Symbol[][]
        +isBonusTriggered() bool
        +getWildCount() int
    }
    
    class PrizeInterface {
        <<interface>>
        +getSymbol() Symbol
        +getCount() int
        +getMultiplier() long
        +getAmount() long
        +getLineName() String
        +isLinePrize() bool
        +isScatterPrize() bool
    }
    
    class BonusResultInterface {
        <<interface>>
        +hasPrize() bool
        +isReTriggerEligible() bool
        +getBonusSymbol() Symbol
        +getBonusSymbolCount() int
        +getPrize() long
        +isReTrigger() bool
    }
    
    class BonusGameInterface {
        <<interface>>
        +startBonusSelection()
        +selectBonusSymbol(Symbol symbol)
        +playFreeSpin(BonusResultInterface result)
        +forceComplete()
        +reset()
        +getState() State
        +getBonusSymbol() Symbol
        +getRemainingFreeSpins() int
    }
    
    class SlotMachineInterface {
        <<interface>>
        +spin(BetInterface bet) SpinResultInterface
        +playBonusFreeSpin(Symbol symbol) BonusResultInterface
        +getReels() List~ReelInterface~
    }
    
    class PrizeCalculatorInterface {
        <<interface>>
        +calculateLinePrizes(Symbol[][] matrix, BetInterface bet) List~PrizeInterface~
        +calculateScatterPrize(Symbol symbol, int count, long bet) long
    }
    
    class BonusManagerInterface {
        <<interface>>
        +startBonus(long betPerLine)
        +selectBonusSymbol(Symbol symbol)
        +processFreeSpin(BonusResultInterface result)
        +forceComplete()
        +reset()
        +getState() State
        +isActive() bool
    }
    
    class GameServiceInterface {
        <<interface>>
        +executeSpin() SpinResultInterface
        +executeBonusFreeSpin() BonusResultInterface
        +selectBonusSymbol(Symbol symbol)
        +setBetPerLine(long betPerLine)
        +setActiveLines(int activeLines)
        +getCredits() long
        +canSpin() bool
    }
    
    class ConsoleUIInterface {
        <<interface>>
        +start()
        +executeSpin()
        +configureBet()
        +showCredits()
        +showPaytable()
    }
    
    Symbol <|-- ReelInterface
    Symbol <|-- PaylineInterface
    Symbol <|-- SpinResultInterface
    Symbol <|-- PrizeInterface
    Symbol <|-- BonusResultInterface
    Symbol <|-- BonusGameInterface
    
    ReelInterface <|-- SlotMachineInterface
    PaylineInterface <|-- PrizeCalculatorInterface
    BetInterface <|-- GameServiceInterface
    SpinResultInterface <|-- SlotMachineInterface
    BonusResultInterface <|-- SlotMachineInterface
    BonusGameInterface <|-- BonusManagerInterface
    
    PrizeCalculatorInterface <|-- SlotMachineInterface
    BonusManagerInterface <|-- SlotMachineInterface
    SlotMachineInterface <|-- GameServiceInterface
    GameServiceInterface <|-- ConsoleUIInterface
```

---

## Contratos de Métodos

### SlotMachineInterface

#### spin(BetInterface bet)
**Propósito:** Ejecutar un giro normal
**Parámetros:**
- `bet`: Apuesta actual (no nula)

**Retorna:** SpinResultInterface con resultado del giro
**Excepciones:**
- `NullPointerException`: Si bet es nulo
- `IllegalStateException`: Si hay error en el estado

**Precondiciones:**
- Sistema en estado válido
- Apuesta válida

**Postcondiciones:**
- Carriles girados
- Matriz visible actualizada
- Premios calculados

#### playBonusFreeSpin(Symbol bonusSymbol)
**Propósito:** Ejecutar una tirada de bonus
**Parámetros:**
- `bonusSymbol`: Símbolo bonus seleccionado (no nulo, no WILD)

**Retorna:** BonusResultInterface con resultado
**Excepciones:**
- `NullPointerException`: Si bonusSymbol es nulo
- `IllegalArgumentException`: Si bonusSymbol es WILD
- `IllegalStateException`: Si no hay bonus activo

**Precondiciones:**
- Bonus game activo
- Símbolo bonus válido

**Postcondiciones:**
- Carriles girados
- Premio scatter calculado
- Estado de bonus actualizado

---

### PrizeCalculatorInterface

#### calculateLinePrizes(Symbol[][] visibleMatrix, BetInterface bet)
**Propósito:** Calcular premios por líneas activas
**Parámetros:**
- `visibleMatrix`: Matriz 3×5 de símbolos (no nula)
- `bet`: Apuesta actual (no nula)

**Retorna:** Lista de premios (puede estar vacía)
**Excepciones:**
- `NullPointerException`: Si matrix o bet son nulos
- `IllegalArgumentException`: Si matrix no es 3×5

**Precondiciones:**
- Matriz válida (3×5)
- Apuesta válida

**Postcondiciones:**
- Premios calculados según paytable
- WILD manejado como comodín

#### calculateScatterPrize(Symbol bonusSymbol, int count, long betPerLine)
**Propósito:** Calcular premio scatter para bonus
**Parámetros:**
- `bonusSymbol`: Símbolo bonus (no nulo)
- `count`: Cantidad de símbolos (≥0)
- `betPerLine`: Apuesta por línea (>0)

**Retorna:** Premio calculado (0 si no hay premio)
**Excepciones:**
- `NullPointerException`: Si bonusSymbol es nulo
- `IllegalArgumentException`: Si count < 0 o betPerLine ≤ 0

**Precondiciones:**
- Símbolo válido
- Valores positivos

**Postcondiciones:**
- Premio calculado según paytable

---

### BonusManagerInterface

#### startBonus(long betPerLine)
**Propósito:** Iniciar proceso de bonus
**Parámetros:**
- `betPerLine`: Apuesta por línea para bonus (>0)

**Retorna:** void
**Excepciones:**
- `IllegalArgumentException`: Si betPerLine ≤ 0
- `IllegalStateException`: Si ya hay bonus activo

**Precondiciones:**
- No hay bonus activo
- Apuesta válida

**Postcondiciones:**
- Estado cambiado a SELECTING_SYMBOL
- Apuesta guardada

#### selectBonusSymbol(Symbol symbol)
**Propósito:** Seleccionar símbolo bonus
**Parámetros:**
- `symbol`: Símbolo seleccionado (no nulo, no WILD)

**Retorna:** void
**Excepciones:**
- `NullPointerException`: Si symbol es nulo
- `IllegalArgumentException`: Si symbol es WILD
- `IllegalStateException`: Si estado no es SELECTING_SYMBOL

**Precondiciones:**
- Estado SELECTING_SYMBOL
- Símbolo válido

**Postcondiciones:**
- Símbolo bonus establecido
- Estado cambiado a FREE_SPINS_ACTIVE
- 10 free spins inicializados

#### processFreeSpin(BonusResultInterface result)
**Propósito:** Procesar resultado de tirada de bonus
**Parámetros:**
- `result`: Resultado de la tirada (no nulo)

**Retorna:** void
**Excepciones:**
- `NullPointerException`: Si result es nulo
- `IllegalStateException`: Si estado no es FREE_SPINS_ACTIVE

**Precondiciones:**
- Estado FREE_SPINS_ACTIVE
- Resultado válido

**Postcondiciones:**
- Premio acumulado
- Free spins actualizados
- Re-trigger manejado si aplica

---

## Manejo de Errores

### Patrón de Excepciones

```java
// Excepciones específicas por dominio
public class InvalidBetException extends IllegalArgumentException {
    public InvalidBetException(long bet) {
        super("Invalid bet value: " + bet);
    }
}

public class InsufficientCreditsException extends IllegalStateException {
    public InsufficientCreditsException(long credits, long required) {
        super("Insufficient credits: " + credits + " < " + required);
    }
}

public class InvalidBonusStateException extends IllegalStateException {
    public InvalidBonusStateException(BonusGameInterface.State current, 
                                     BonusGameInterface.State expected) {
        super("Invalid bonus state: " + current + ". Expected: " + expected);
    }
}
```

### Patrón de Validación

```java
public class Validators {
    public static void validateNotNull(Object obj, String name) {
        if (obj == null) {
            throw new NullPointerException(name + " cannot be null");
        }
    }
    
    public static void validatePositive(long value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
    }
    
    public static void validateBetValue(long value) {
        long[] validValues = {10, 20, 40, 80, 160, 320};
        for (long valid : validValues) {
            if (value == valid) return;
        }
        throw new InvalidBetException(value);
    }
    
    public static void validateActiveLines(int lines) {
        int[] validOptions = {1, 2, 3};
        for (int valid : validOptions) {
            if (lines == valid) return;
        }
        throw new IllegalArgumentException("Invalid active lines: " + lines);
    }
}
```

---

## Testing de Interfaces

### Tests Unitarios con Mocks

```java
@Test
public void testSlotMachineSpin() {
    // Arrange
    PrizeCalculatorInterface mockCalculator = mock(PrizeCalculatorInterface.class);
    BonusManagerInterface mockBonusManager = mock(BonusManagerInterface.class);
    SlotMachineInterface slotMachine = new SlotMachine(mockCalculator, mockBonusManager);
    
    BetInterface mockBet = mock(BetInterface.class);
    when(mockBet.getBetPerLine()).thenReturn(10L);
    when(mockBet.getActiveLines()).thenReturn(1);
    
    // Act
    SpinResultInterface result = slotMachine.spin(mockBet);
    
    // Assert
    assertNotNull(result);
    assertNotNull(result.getVisibleMatrix());
    assertEquals(3, result.getVisibleMatrix().length);
    assertEquals(5, result.getVisibleMatrix()[0].length);
}

@Test
public void testPrizeCalculatorLinePrizes() {
    // Arrange
    PrizeCalculatorInterface calculator = new PrizeCalculator();
    Symbol[][] matrix = createTestMatrix();
    BetInterface mockBet = mock(BetInterface.class);
    when(mockBet.getBetPerLine()).thenReturn(10L);
    when(mockBet.getActiveLines()).thenReturn(1);
    
    // Act
    List<PrizeInterface> prizes = calculator.calculateLinePrizes(matrix, mockBet);
    
    // Assert
    assertNotNull(prizes);
    // Verificar premios según paytable
}

@Test
public void testBonusManagerStateTransitions() {
    // Arrange
    BonusManagerInterface manager = new BonusManager();
    
    // Act & Assert
    assertEquals(BonusGameInterface.State.INACTIVE, manager.getState());
    
    manager.startBonus(10L);
    assertEquals(BonusGameInterface.State.SELECTING_SYMBOL, manager.getState());
    
    manager.selectBonusSymbol(Symbol.SYMBOL_1);
    assertEquals(BonusGameInterface.State.FREE_SPINS_ACTIVE, manager.getState());
    assertEquals(Symbol.SYMBOL_1, manager.getBonusSymbol());
    assertEquals(10, manager.getRemainingFreeSpins());
}
```

---

## Convenciones de Interfaces

### Naming
- **Interfaces:** PascalCase + "Interface" (ReelInterface, BetInterface)
- **Métodos:** camelCase (getVisibleSymbols, calculatePrize)
- **Parámetros:** camelCase (visibleMatrix, betPerLine)
- **Constantes:** UPPER_SNAKE_CASE (TOTAL_POSITIONS, BASE_BET)

### Documentación
- **Javadoc** para cada interfaz y método
- **@param** para parámetros
- **@return** para valores de retorno
- **@throws** para excepciones
- **@since** para versionado

### Versionado
- **Interfaces:** Estables, cambios mínimos
- **Implementaciones:** Pueden cambiar libremente
- **Nuevos métodos:** Agregar a interfaces nuevas

---

## Conclusión

Las interfaces del sistema:

1. **Claridad:** Contratos bien definidos
2. **Estabilidad:** Interfaces estables para implementaciones flexibles
3. **Testeability:** Fácil de mockear para testing
4. **Extensibilidad:** Fácil de agregar nuevas implementaciones
5. **Mantenibilidad:** Cambios aislados por capa

**Estado:** ✅ INTERFACES DISEÑADAS - LISTAS PARA IMPLEMENTACIÓN