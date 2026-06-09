# Diseño de Clases - Slot Machine V2

## Paquetes y Estructura

```
com.tragamonedas/
├── model/
│   ├── Symbol.java
│   ├── Reel.java
│   ├── Payline.java
│   ├── Bet.java
│   ├── SpinResult.java
│   ├── BonusGame.java
│   └── BonusResult.java
├── service/
│   ├── SlotMachine.java
│   ├── PrizeCalculator.java
│   ├── BonusManager.java
│   └── GameService.java
├── console/
│   └── ConsoleUI.java
└── javafx/ (Fase 3)
    ├── MainController.java
    ├── AnimationManager.java
    ├── ReelView.java
    └── BonusView.java
```

---

## Capa de Dominio (Model)

### Symbol.java

**Propósito:** Representa un símbolo del juego

```java
public enum Symbol {
    // Símbolos normales
    SYMBOL_1(1, "Símbolo 1"),
    SYMBOL_2(2, "Símbolo 2"),
    SYMBOL_3(3, "Símbolo 3"),
    SYMBOL_4(4, "Símbolo 4"),
    SYMBOL_5(5, "Símbolo 5"),
    SYMBOL_6(6, "Símbolo 6"),
    SYMBOL_7(7, "Símbolo 7"),
    SYMBOL_8(8, "Símbolo 8"),
    SYMBOL_9(9, "Símbolo 9"),
    SYMBOL_10(10, "Símbolo 10"),
    SYMBOL_11(11, "Símbolo 11"),
    SYMBOL_12(12, "Símbolo 12"),
    
    // Símbolo especial
    WILD(0, "WILD");
    
    private final int id;
    private final String displayName;
    
    Symbol(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }
    
    // Getters
    public int getId() { return id; }
    public String getDisplayName() { return displayName; }
    
    // Métodos de utilidad
    public boolean isWild() {
        return this == WILD;
    }
    
    public boolean isNormalSymbol() {
        return !isWild();
    }
    
    public static Symbol fromId(int id) {
        for (Symbol symbol : values()) {
            if (symbol.id == id) {
                return symbol;
            }
        }
        throw new IllegalArgumentException("Invalid symbol ID: " + id);
    }
}
```

**Responsabilidades:**
- Definir todos los símbolos disponibles
- Proporcionar métodos de utilidad para identificar tipos de símbolo
- Facilitar la serialización y deserialización

**Dependencias:** Ninguna

---

### Reel.java

**Propósito:** Representa un carril con sus 44 posiciones

```java
public class Reel {
    private static final int TOTAL_POSITIONS = 44;
    private static final int VISIBLE_POSITIONS = 3;
    
    private final int reelNumber;
    private final List<Symbol> symbols;
    private int currentPosition;
    
    // Constructor
    public Reel(int reelNumber, List<Symbol> symbols) {
        if (symbols.size() != TOTAL_POSITIONS) {
            throw new IllegalArgumentException("Reel must have exactly " + TOTAL_POSITIONS + " positions");
        }
        this.reelNumber = reelNumber;
        this.symbols = new ArrayList<>(symbols);
        this.currentPosition = 0;
    }
    
    // Métodos principales
    public void spin(int movements) {
        this.currentPosition = movements % TOTAL_POSITIONS;
    }
    
    public List<Symbol> getVisibleSymbols() {
        List<Symbol> visible = new ArrayList<>();
        for (int i = 0; i < VISIBLE_POSITIONS; i++) {
            int index = (currentPosition + i) % TOTAL_POSITIONS;
            visible.add(symbols.get(index));
        }
        return visible;
    }
    
    public Symbol getSymbolAtPosition(int position) {
        if (position < 0 || position >= VISIBLE_POSITIONS) {
            throw new IllegalArgumentException("Position must be between 0 and " + (VISIBLE_POSITIONS - 1));
        }
        int index = (currentPosition + position) % TOTAL_POSITIONS;
        return symbols.get(index);
    }
    
    // Getters
    public int getReelNumber() { return reelNumber; }
    public int getCurrentPosition() { return currentPosition; }
    public List<Symbol> getAllSymbols() { return Collections.unmodifiableList(symbols); }
    
    // Métodos estáticos para crear carriles con distribución oficial
    public static Reel createStandardReel(int reelNumber) {
        List<Symbol> symbols = new ArrayList<>();
        
        // Distribución oficial por carril
        // Símbolo 1 = 6
        for (int i = 0; i < 6; i++) symbols.add(Symbol.SYMBOL_1);
        // Símbolo 2 = 5
        for (int i = 0; i < 5; i++) symbols.add(Symbol.SYMBOL_2);
        // Símbolo 3 = 5
        for (int i = 0; i < 5; i++) symbols.add(Symbol.SYMBOL_3);
        // Símbolo 4 = 4
        for (int i = 0; i < 4; i++) symbols.add(Symbol.SYMBOL_4);
        // Símbolo 5 = 4
        for (int i = 0; i < 4; i++) symbols.add(Symbol.SYMBOL_5);
        // Símbolo 6 = 4
        for (int i = 0; i < 4; i++) symbols.add(Symbol.SYMBOL_6);
        // Símbolo 7 = 3
        for (int i = 0; i < 3; i++) symbols.add(Symbol.SYMBOL_7);
        // Símbolo 8 = 3
        for (int i = 0; i < 3; i++) symbols.add(Symbol.SYMBOL_8);
        // Símbolo 12 = 3
        for (int i = 0; i < 3; i++) symbols.add(Symbol.SYMBOL_12);
        // Símbolo 9 = 2
        for (int i = 0; i < 2; i++) symbols.add(Symbol.SYMBOL_9);
        // Símbolo 11 = 1
        symbols.add(Symbol.SYMBOL_11);
        // Símbolo 10 = 1
        symbols.add(Symbol.SYMBOL_10);
        // WILD = 3
        for (int i = 0; i < 3; i++) symbols.add(Symbol.WILD);
        
        // Mezclar para crear orden único por carril
        Collections.shuffle(symbols, new Random(reelNumber));
        
        return new Reel(reelNumber, symbols);
    }
}
```

**Responsabilidades:**
- Almacenar las 44 posiciones de símbolos
- Calcular posición final después de giros
- Proporcionar símbolos visibles
- Crear carriles con distribución oficial

**Dependencias:** Symbol

---

### Payline.java

**Propósito:** Representar una línea de juego predefinida

```java
public class Payline {
    private final String name;
    private final int[] rowPositions; // Posiciones de fila para cada columna
    
    // Constructor
    public Payline(String name, int[] rowPositions) {
        if (rowPositions.length != 5) {
            throw new IllegalArgumentException("Payline must have exactly 5 positions (one per reel)");
        }
        this.name = name;
        this.rowPositions = rowPositions.clone();
    }
    
    // Métodos principales
    public Symbol[] extractSymbols(Symbol[][] visibleMatrix) {
        if (visibleMatrix.length != 3 || visibleMatrix[0].length != 5) {
            throw new IllegalArgumentException("Visible matrix must be 3x5");
        }
        
        Symbol[] lineSymbols = new Symbol[5];
        for (int col = 0; col < 5; col++) {
            lineSymbols[col] = visibleMatrix[rowPositions[col]][col];
        }
        return lineSymbols;
    }
    
    // Getters
    public String getName() { return name; }
    public int[] getRowPositions() { return rowPositions.clone(); }
    
    // Líneas predefinidas
    public static final Payline SUPERIOR = new Payline("Superior", new int[]{0, 0, 0, 0, 0});
    public static final Payline CENTRAL = new Payline("Central", new int[]{1, 1, 1, 1, 1});
    public static final Payline INFERIOR = new Payline("Inferior", new int[]{2, 2, 2, 2, 2});
    
    public static List<Payline> getAllPaylines() {
        return Arrays.asList(SUPERIOR, CENTRAL, INFERIOR);
    }
}
```

**Responsabilidades:**
- Definir la ruta de una línea de juego
- Extraer símbolos de la matriz visible según la línea
- Proporcionar líneas predefinidas

**Dependencias:** Symbol

---

### Bet.java

**Propósito:** Representar el estado de una apuesta

```java
public class Bet {
    private static final long BASE_BET = 10;
    private static final long[] BET_VALUES = {10, 20, 40, 80, 160, 320};
    private static final int[] ACTIVE_LINES_OPTIONS = {1, 2, 3};
    
    private long betPerLine;
    private int activeLines;
    
    // Constructor
    public Bet(long betPerLine, int activeLines) {
        if (!isValidBetValue(betPerLine)) {
            throw new IllegalArgumentException("Invalid bet value: " + betPerLine);
        }
        if (!isValidActiveLines(activeLines)) {
            throw new IllegalArgumentException("Invalid active lines: " + activeLines);
        }
        this.betPerLine = betPerLine;
        this.activeLines = activeLines;
    }
    
    // Métodos principales
    public long getTotalBet() {
        return betPerLine * activeLines;
    }
    
    public long calculatePrize(long multiplier) {
        return betPerLine * multiplier;
    }
    
    // Getters
    public long getBetPerLine() { return betPerLine; }
    public int getActiveLines() { return activeLines; }
    
    // Setters con validación
    public void setBetPerLine(long betPerLine) {
        if (!isValidBetValue(betPerLine)) {
            throw new IllegalArgumentException("Invalid bet value: " + betPerLine);
        }
        this.betPerLine = betPerLine;
    }
    
    public void setActiveLines(int activeLines) {
        if (!isValidActiveLines(activeLines)) {
            throw new IllegalArgumentException("Invalid active lines: " + activeLines);
        }
        this.activeLines = activeLines;
    }
    
    // Métodos de validación
    private boolean isValidBetValue(long value) {
        for (long validValue : BET_VALUES) {
            if (value == validValue) return true;
        }
        return false;
    }
    
    private boolean isValidActiveLines(int lines) {
        for (int validLines : ACTIVE_LINES_OPTIONS) {
            if (lines == validLines) return true;
        }
        return false;
    }
    
    // Métodos estáticos de utilidad
    public static long[] getAvailableBetValues() {
        return BET_VALUES.clone();
    }
    
    public static int[] getAvailableActiveLines() {
        return ACTIVE_LINES_OPTIONS.clone();
    }
    
    public static Bet createDefault() {
        return new Bet(BASE_BET, 1);
    }
}
```

**Responsabilidades:**
- Almacenar estado de apuesta actual
- Validar valores de apuesta
- Calcular costo total y premios
- Proporcionar valores disponibles

**Dependencias:** Ninguna

---

### SpinResult.java

**Propósito:** Representar el resultado de un giro

```java
public class SpinResult {
    private final Symbol[][] visibleMatrix;
    private final int[] reelMovements;
    private final List<Prize> prizes;
    private final boolean bonusTriggered;
    private final int wildCount;
    
    // Constructor
    public SpinResult(Symbol[][] visibleMatrix, int[] reelMovements, 
                     List<Prize> prizes, boolean bonusTriggered, int wildCount) {
        this.visibleMatrix = visibleMatrix.clone();
        this.reelMovements = reelMovements.clone();
        this.prizes = new ArrayList<>(prizes);
        this.bonusTriggered = bonusTriggered;
        this.wildCount = wildCount;
    }
    
    // Getters
    public Symbol[][] getVisibleMatrix() { return visibleMatrix.clone(); }
    public int[] getReelMovements() { return reelMovements.clone(); }
    public List<Prize> getPrizes() { return Collections.unmodifiableList(prizes); }
    public boolean isBonusTriggered() { return bonusTriggered; }
    public int getWildCount() { return wildCount; }
    
    // Métodos de utilidad
    public long getTotalPrize() {
        return prizes.stream().mapToLong(Prize::getAmount).sum();
    }
    
    public boolean hasPrizes() {
        return !prizes.isEmpty();
    }
    
    public Symbol getSymbolAt(int row, int col) {
        return visibleMatrix[row][col];
    }
    
    // Clase interna para representar un premio
    public static class Prize {
        private final Symbol symbol;
        private final int count;
        private final long multiplier;
        private final long amount;
        private final String lineName; // null para scatter
        
        public Prize(Symbol symbol, int count, long multiplier, long amount, String lineName) {
            this.symbol = symbol;
            this.count = count;
            this.multiplier = multiplier;
            this.amount = amount;
            this.lineName = lineName;
        }
        
        // Getters
        public Symbol getSymbol() { return symbol; }
        public int getCount() { return count; }
        public long getMultiplier() { return multiplier; }
        public long getAmount() { return amount; }
        public String getLineName() { return lineName; }
        public boolean isLinePrize() { return lineName != null; }
        public boolean isScatterPrize() { return lineName == null; }
    }
}
```

**Responsabilidades:**
- Almacenar resultado completo de un giro
- Mantener matriz visible y movimientos de carriles
- Calcular premios totales
- Indicar si se activó bonus

**Dependencias:** Symbol, Prize (clase interna)

---

### BonusGame.java

**Propósito:** Representar el estado del bonus game

```java
public class BonusGame {
    public enum State {
        INACTIVE,
        SELECTING_SYMBOL,
        FREE_SPINS_ACTIVE,
        COMPLETED
    }
    
    private State state;
    private Symbol bonusSymbol;
    private int remainingFreeSpins;
    private int totalFreeSpins;
    private long totalBonusPrize;
    private final List<BonusResult> bonusResults;
    
    // Constructor
    public BonusGame() {
        this.state = State.INACTIVE;
        this.bonusSymbol = null;
        this.remainingFreeSpins = 0;
        this.totalFreeSpins = 0;
        this.totalBonusPrize = 0;
        this.bonusResults = new ArrayList<>();
    }
    
    // Métodos principales
    public void startBonusSelection() {
        if (state != State.INACTIVE) {
            throw new IllegalStateException("Cannot start bonus selection from state: " + state);
        }
        this.state = State.SELECTING_SYMBOL;
    }
    
    public void selectBonusSymbol(Symbol symbol) {
        if (state != State.SELECTING_SYMBOL) {
            throw new IllegalStateException("Cannot select bonus symbol from state: " + state);
        }
        this.bonusSymbol = symbol;
        this.state = State.FREE_SPINS_ACTIVE;
        this.remainingFreeSpins = 10;
        this.totalFreeSpins = 10;
    }
    
    public void playFreeSpin(BonusResult result) {
        if (state != State.FREE_SPINS_ACTIVE) {
            throw new IllegalStateException("Cannot play free spin from state: " + state);
        }
        
        bonusResults.add(result);
        totalBonusPrize += result.getPrize();
        
        if (result.isReTrigger()) {
            remainingFreeSpins += 10;
            totalFreeSpins += 10;
        } else {
            remainingFreeSpins--;
        }
        
        if (remainingFreeSpins <= 0) {
            state = State.COMPLETED;
        }
    }
    
    public void forceComplete() {
        this.state = State.COMPLETED;
        this.remainingFreeSpins = 0;
    }
    
    // Getters
    public State getState() { return state; }
    public Symbol getBonusSymbol() { return bonusSymbol; }
    public int getRemainingFreeSpins() { return remainingFreeSpins; }
    public int getTotalFreeSpins() { return totalFreeSpins; }
    public long getTotalBonusPrize() { return totalBonusPrize; }
    public List<BonusResult> getBonusResults() { return Collections.unmodifiableList(bonusResults); }
    
    // Métodos de validación
    public boolean isActive() {
        return state == State.FREE_SPINS_ACTIVE;
    }
    
    public boolean isSelectingSymbol() {
        return state == State.SELECTING_SYMBOL;
    }
    
    public boolean isCompleted() {
        return state == State.COMPLETED;
    }
    
    // Reset para nuevo bonus
    public void reset() {
        this.state = State.INACTIVE;
        this.bonusSymbol = null;
        this.remainingFreeSpins = 0;
        this.totalFreeSpins = 0;
        this.totalBonusPrize = 0;
        this.bonusResults.clear();
    }
}
```

**Responsabilidades:**
- Mantener estado del bonus game (máquina de estados)
- Gestionar selección de símbolo bonus
- Controlar tiradas gratis y re-triggers
- Acumular premios del bonus

**Dependencias:** Symbol, BonusResult

---

### BonusResult.java

**Propósito:** Representar el resultado de una tirada de bonus

```java
public class BonusResult {
    private final Symbol[][] visibleMatrix;
    private final Symbol bonusSymbol;
    private final int bonusSymbolCount;
    private final long prize;
    private final boolean reTrigger;
    private final int wildCount;
    
    // Constructor
    public BonusResult(Symbol[][] visibleMatrix, Symbol bonusSymbol, 
                      int bonusSymbolCount, long prize, boolean reTrigger, int wildCount) {
        this.visibleMatrix = visibleMatrix.clone();
        this.bonusSymbol = bonusSymbol;
        this.bonusSymbolCount = bonusSymbolCount;
        this.prize = prize;
        this.reTrigger = reTrigger;
        this.wildCount = wildCount;
    }
    
    // Getters
    public Symbol[][] getVisibleMatrix() { return visibleMatrix.clone(); }
    public Symbol getBonusSymbol() { return bonusSymbol; }
    public int getBonusSymbolCount() { return bonusSymbolCount; }
    public long getPrize() { return prize; }
    public boolean isReTrigger() { return reTrigger; }
    public int getWildCount() { return wildCount; }
    
    // Métodos de utilidad
    public boolean hasPrize() {
        return prize > 0;
    }
    
    public boolean isReTriggerEligible() {
        return wildCount >= 3;
    }
}
```

**Responsabilidades:**
- Almacenar resultado de una tirada de bonus
- Indicar si hubo re-trigger
- Mantener conteo de símbolos bonus y wild

**Dependencias:** Symbol

---

## Capa de Servicios (Service)

### SlotMachine.java

**Propósito:** Coordinador principal del juego

```java
public class SlotMachine {
    private final List<Reel> reels;
    private final PrizeCalculator prizeCalculator;
    private final BonusManager bonusManager;
    private final Random random;
    
    // Constructor
    public SlotMachine(PrizeCalculator prizeCalculator, BonusManager bonusManager) {
        this.reels = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            this.reels.add(Reel.createStandardReel(i));
        }
        this.prizeCalculator = prizeCalculator;
        this.bonusManager = bonusManager;
        this.random = new Random();
    }
    
    // Constructor para testing con semilla fija
    public SlotMachine(PrizeCalculator prizeCalculator, BonusManager bonusManager, long seed) {
        this.reels = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            this.reels.add(Reel.createStandardReel(i));
        }
        this.prizeCalculator = prizeCalculator;
        this.bonusManager = bonusManager;
        this.random = new Random(seed);
    }
    
    // Métodos principales
    public SpinResult spin(Bet bet) {
        // 1. Generar movimientos aleatorios para cada carril
        int[] movements = generateRandomMovements();
        
        // 2. Girar cada carril
        for (int i = 0; i < 5; i++) {
            reels.get(i).spin(movements[i]);
        }
        
        // 3. Obtener matriz visible
        Symbol[][] visibleMatrix = getVisibleMatrix();
        
        // 4. Contar WILDs
        int wildCount = countWilds(visibleMatrix);
        
        // 5. Calcular premios por líneas
        List<SpinResult.Prize> linePrizes = prizeCalculator.calculateLinePrizes(
            visibleMatrix, bet);
        
        // 6. Verificar activación de bonus
        boolean bonusTriggered = wildCount >= 3;
        
        // 7. Crear resultado
        return new SpinResult(visibleMatrix, movements, linePrizes, 
                            bonusTriggered, wildCount);
    }
    
    public BonusResult playBonusFreeSpin(Symbol bonusSymbol) {
        if (!bonusManager.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }
        
        // 1. Generar movimientos aleatorios
        int[] movements = generateRandomMovements();
        
        // 2. Girar cada carril
        for (int i = 0; i < 5; i++) {
            reels.get(i).spin(movements[i]);
        }
        
        // 3. Obtener matriz visible
        Symbol[][] visibleMatrix = getVisibleMatrix();
        
        // 4. Contar símbolos bonus (excluyendo WILDs)
        int bonusSymbolCount = countBonusSymbols(visibleMatrix, bonusSymbol);
        
        // 5. Contar WILDs
        int wildCount = countWilds(visibleMatrix);
        
        // 6. Calcular premio scatter
        long prize = prizeCalculator.calculateScatterPrize(
            bonusSymbol, bonusSymbolCount, bonusManager.getCurrentBet());
        
        // 7. Verificar re-trigger
        boolean reTrigger = wildCount >= 3;
        
        // 8. Crear resultado
        BonusResult result = new BonusResult(visibleMatrix, bonusSymbol, 
                                           bonusSymbolCount, prize, reTrigger, wildCount);
        
        // 9. Actualizar estado del bonus
        bonusManager.processFreeSpin(result);
        
        return result;
    }
    
    // Métodos privados
    private int[] generateRandomMovements() {
        int[] movements = new int[5];
        for (int i = 0; i < 5; i++) {
            movements[i] = random.nextInt(1000) + 100; // Movimientos entre 100 y 1099
        }
        return movements;
    }
    
    private Symbol[][] getVisibleMatrix() {
        Symbol[][] matrix = new Symbol[3][5];
        for (int col = 0; col < 5; col++) {
            List<Symbol> visible = reels.get(col).getVisibleSymbols();
            for (int row = 0; row < 3; row++) {
                matrix[row][col] = visible.get(row);
            }
        }
        return matrix;
    }
    
    private int countWilds(Symbol[][] matrix) {
        int count = 0;
        for (Symbol[] row : matrix) {
            for (Symbol symbol : row) {
                if (symbol == Symbol.WILD) {
                    count++;
                }
            }
        }
        return count;
    }
    
    private int countBonusSymbols(Symbol[][] matrix, Symbol bonusSymbol) {
        int count = 0;
        for (Symbol[] row : matrix) {
            for (Symbol symbol : row) {
                if (symbol == bonusSymbol && symbol != Symbol.WILD) {
                    count++;
                }
            }
        }
        return count;
    }
    
    // Getters
    public List<Reel> getReels() { return Collections.unmodifiableList(reels); }
    public PrizeCalculator getPrizeCalculator() { return prizeCalculator; }
    public BonusManager getBonusManager() { return bonusManager; }
}
```

**Responsabilidades:**
- Coordinar giros de carriles
- Generar movimientos aleatorios
- Obtener matriz visible
- Coordinar con otros servicios
- Mantener estado del juego

**Dependencias:** Reel, Symbol, Bet, SpinResult, BonusResult, PrizeCalculator, BonusManager

---

### PrizeCalculator.java

**Propósito:** Calcular premios según paytable

```java
public class PrizeCalculator {
    // Paytable oficial
    private static final Map<Symbol, Map<Integer, Long>> PAYTABLE = new HashMap<>();
    
    static {
        // Símbolo 1
        PAYTABLE.put(Symbol.SYMBOL_1, Map.of(3, 5L, 4, 25L, 5, 100L));
        // Símbolo 2
        PAYTABLE.put(Symbol.SYMBOL_2, Map.of(3, 5L, 4, 25L, 5, 100L));
        // Símbolo 3
        PAYTABLE.put(Symbol.SYMBOL_3, Map.of(3, 5L, 4, 25L, 5, 100L));
        // Símbolo 4
        PAYTABLE.put(Symbol.SYMBOL_4, Map.of(3, 5L, 4, 40L, 5, 150L));
        // Símbolo 5
        PAYTABLE.put(Symbol.SYMBOL_5, Map.of(3, 5L, 4, 40L, 5, 150L));
        // Símbolo 6
        PAYTABLE.put(Symbol.SYMBOL_6, Map.of(3, 5L, 4, 40L, 5, 150L));
        // Símbolo 7
        PAYTABLE.put(Symbol.SYMBOL_7, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        // Símbolo 8
        PAYTABLE.put(Symbol.SYMBOL_8, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        // Símbolo 12
        PAYTABLE.put(Symbol.SYMBOL_12, Map.of(2, 5L, 3, 30L, 4, 100L, 5, 750L));
        // Símbolo 9
        PAYTABLE.put(Symbol.SYMBOL_9, Map.of(2, 5L, 3, 40L, 4, 400L, 5, 2000L));
        // Símbolo 11
        PAYTABLE.put(Symbol.SYMBOL_11, Map.of(3, 100L, 4, 500L, 5, 2000L));
        // Símbolo 10
        PAYTABLE.put(Symbol.SYMBOL_10, Map.of(2, 10L, 3, 100L, 4, 1000L, 5, 10000L));
    }
    
    // Métodos principales
    public List<SpinResult.Prize> calculateLinePrizes(Symbol[][] visibleMatrix, Bet bet) {
        List<SpinResult.Prize> prizes = new ArrayList<>();
        List<Payline> paylines = Payline.getAllPaylines();
        
        for (int i = 0; i < bet.getActiveLines(); i++) {
            Payline payline = paylines.get(i);
            Symbol[] lineSymbols = payline.extractSymbols(visibleMatrix);
            
            SpinResult.Prize prize = calculateLinePrize(lineSymbols, bet.getBetPerLine(), 
                                                       payline.getName());
            if (prize != null) {
                prizes.add(prize);
            }
        }
        
        return prizes;
    }
    
    public long calculateScatterPrize(Symbol bonusSymbol, int count, long betPerLine) {
        if (count < 2) return 0;
        
        Map<Integer, Long> symbolPaytable = PAYTABLE.get(bonusSymbol);
        if (symbolPaytable == null) return 0;
        
        Long multiplier = symbolPaytable.get(count);
        if (multiplier == null) return 0;
        
        return betPerLine * multiplier;
    }
    
    // Métodos privados
    private SpinResult.Prize calculateLinePrize(Symbol[] lineSymbols, long betPerLine, 
                                               String lineName) {
        // Encontrar la secuencia más larga desde la izquierda
        Symbol firstSymbol = lineSymbols[0];
        
        // Si el primero es WILD, buscar el primer no-WILD
        if (firstSymbol == Symbol.WILD) {
            for (Symbol symbol : lineSymbols) {
                if (symbol != Symbol.WILD) {
                    firstSymbol = symbol;
                    break;
                }
            }
            // Si todos son WILD, usar WILD como referencia
            if (firstSymbol == Symbol.WILD) {
                firstSymbol = Symbol.WILD;
            }
        }
        
        // Contar símbolos coincidentes (con WILD como comodín)
        int count = 0;
        for (Symbol symbol : lineSymbols) {
            if (symbol == firstSymbol || symbol == Symbol.WILD) {
                count++;
            } else {
                break;
            }
        }
        
        // Buscar en paytable
        if (count < 2) return null;
        
        Map<Integer, Long> symbolPaytable = PAYTABLE.get(firstSymbol);
        if (symbolPaytable == null) return null;
        
        Long multiplier = symbolPaytable.get(count);
        if (multiplier == null) return null;
        
        long prizeAmount = betPerLine * multiplier;
        
        return new SpinResult.Prize(firstSymbol, count, multiplier, prizeAmount, lineName);
    }
    
    // Métodos estáticos de utilidad
    public static Map<Integer, Long> getPaytableForSymbol(Symbol symbol) {
        return PAYTABLE.getOrDefault(symbol, Collections.emptyMap());
    }
    
    public static boolean hasPaytable(Symbol symbol) {
        return PAYTABLE.containsKey(symbol);
    }
}
```

**Responsabilidades:**
- Almacenar paytable oficial
- Calcular premios por líneas
- Calcular premios scatter (bonus)
- Validar combinaciones de símbolos

**Dependencias:** Symbol, Payline, Bet, SpinResult

---

### BonusManager.java

**Propósito:** Gestionar el estado del bonus game

```java
public class BonusManager {
    private final BonusGame bonusGame;
    private long currentBet;
    
    // Constructor
    public BonusManager() {
        this.bonusGame = new BonusGame();
        this.currentBet = 0;
    }
    
    // Métodos principales
    public void startBonus(long betPerLine) {
        if (bonusGame.isActive()) {
            throw new IllegalStateException("Bonus already active");
        }
        this.currentBet = betPerLine;
        bonusGame.startBonusSelection();
    }
    
    public void selectBonusSymbol(Symbol symbol) {
        if (!bonusGame.isSelectingSymbol()) {
            throw new IllegalStateException("Not in symbol selection state");
        }
        bonusGame.selectBonusSymbol(symbol);
    }
    
    public void processFreeSpin(BonusResult result) {
        if (!bonusGame.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }
        bonusGame.playFreeSpin(result);
    }
    
    public void forceComplete() {
        bonusGame.forceComplete();
    }
    
    // Getters
    public BonusGame.State getState() {
        return bonusGame.getState();
    }
    
    public Symbol getBonusSymbol() {
        return bonusGame.getBonusSymbol();
    }
    
    public int getRemainingFreeSpins() {
        return bonusGame.getRemainingFreeSpins();
    }
    
    public long getTotalBonusPrize() {
        return bonusGame.getTotalBonusPrize();
    }
    
    public long getCurrentBet() {
        return currentBet;
    }
    
    public boolean isActive() {
        return bonusGame.isActive();
    }
    
    public boolean isSelectingSymbol() {
        return bonusGame.isSelectingSymbol();
    }
    
    public boolean isCompleted() {
        return bonusGame.isCompleted();
    }
    
    // Reset para nueva sesión
    public void reset() {
        bonusGame.reset();
        currentBet = 0;
    }
    
    // Get para testing
    public BonusGame getBonusGame() {
        return bonusGame;
    }
}
```

**Responsabilidades:**
- Gestionar máquina de estados del bonus
- Coordinar selección de símbolo
- Procesar tiradas gratis
- Mantener estado durante bonus

**Dependencias:** BonusGame, Symbol, BonusResult

---

### GameService.java

**Propósito:** Orquestar flujos de juego completos

```java
public class GameService {
    private final SlotMachine slotMachine;
    private final BonusManager bonusManager;
    private long credits;
    private Bet currentBet;
    
    // Constructor
    public GameService(SlotMachine slotMachine, BonusManager bonusManager, long initialCredits) {
        this.slotMachine = slotMachine;
        this.bonusManager = bonusManager;
        this.credits = initialCredits;
        this.currentBet = Bet.createDefault();
    }
    
    // Métodos principales
    public SpinResult executeSpin() {
        // 1. Validar saldo suficiente
        long totalBet = currentBet.getTotalBet();
        if (credits < totalBet) {
            throw new IllegalStateException("Insufficient credits");
        }
        
        // 2. Descontar apuesta
        credits -= totalBet;
        
        // 3. Ejecutar giro
        SpinResult result = slotMachine.spin(currentBet);
        
        // 4. Sumar premios
        credits += result.getTotalPrize();
        
        // 5. Verificar activación de bonus
        if (result.isBonusTriggered() && !bonusManager.isActive()) {
            bonusManager.startBonus(currentBet.getBetPerLine());
        }
        
        return result;
    }
    
    public BonusResult executeBonusFreeSpin() {
        if (!bonusManager.isActive()) {
            throw new IllegalStateException("No bonus game active");
        }
        
        // 1. Ejecutar tirada de bonus
        BonusResult result = slotMachine.playBonusFreeSpin(bonusManager.getBonusSymbol());
        
        // 2. Sumar premio
        credits += result.getPrize();
        
        return result;
    }
    
    public void selectBonusSymbol(Symbol symbol) {
        bonusManager.selectBonusSymbol(symbol);
    }
    
    // Métodos de configuración
    public void setBetPerLine(long betPerLine) {
        currentBet.setBetPerLine(betPerLine);
    }
    
    public void setActiveLines(int activeLines) {
        currentBet.setActiveLines(activeLines);
    }
    
    public void addCredits(long amount) {
        credits += amount;
    }
    
    // Getters
    public long getCredits() { return credits; }
    public Bet getCurrentBet() { return currentBet; }
    public BonusManager getBonusManager() { return bonusManager; }
    public SlotMachine getSlotMachine() { return slotMachine; }
    
    // Métodos de utilidad
    public boolean canSpin() {
        return credits >= currentBet.getTotalBet() && !bonusManager.isActive();
    }
    
    public boolean canAffordCurrentBet() {
        return credits >= currentBet.getTotalBet();
    }
    
    // Reset para nueva sesión
    public void reset(long initialCredits) {
        this.credits = initialCredits;
        this.currentBet = Bet.createDefault();
        bonusManager.reset();
    }
}
```

**Responsabilidades:**
- Orquestar flujos completos de juego
- Gestionar créditos del jugador
- Validar condiciones antes de ejecutar
- Coordinar con SlotMachine y BonusManager

**Dependencias:** SlotMachine, BonusManager, Bet, SpinResult, BonusResult

---

## Capa de Presentación (Console)

### ConsoleUI.java

**Propósito:** Interfaz de línea de comandos para el juego

```java
public class ConsoleUI {
    private final GameService gameService;
    private final Scanner scanner;
    
    // Constructor
    public ConsoleUI(GameService gameService) {
        this.gameService = gameService;
        this.scanner = new Scanner(System.in);
    }
    
    // Métodos principales
    public void start() {
        System.out.println("=== SLOT MACHINE V2 ===");
        System.out.println("Motor de juego en consola");
        System.out.println("=======================");
        
        while (true) {
            showMenu();
            int option = readOption();
            
            switch (option) {
                case 1:
                    executeSpin();
                    break;
                case 2:
                    configureBet();
                    break;
                case 3:
                    showCredits();
                    break;
                case 4:
                    showPaytable();
                    break;
                case 0:
                    System.out.println("¡Gracias por jugar!");
                    return;
                default:
                    System.out.println("Opción no válida");
            }
        }
    }
    
    // Métodos privados
    private void showMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("Créditos: " + gameService.getCredits());
        System.out.println("Apuesta actual: " + gameService.getCurrentBet().getTotalBet());
        
        if (gameService.getBonusManager().isActive()) {
            System.out.println("¡BONUS ACTIVO!");
            System.out.println("Símbolo bonus: " + gameService.getBonusManager().getBonusSymbol());
            System.out.println("Tiradas restantes: " + gameService.getBonusManager().getRemainingFreeSpins());
            System.out.println("Premio bonus: " + gameService.getBonusManager().getTotalBonusPrize());
        }
        
        System.out.println("\n1. Girar");
        System.out.println("2. Configurar apuesta");
        System.out.println("3. Ver créditos");
        System.out.println("4. Ver paytable");
        System.out.println("0. Salir");
        System.out.print("Seleccione opción: ");
    }
    
    private void executeSpin() {
        try {
            if (gameService.getBonusManager().isActive()) {
                executeBonusFreeSpin();
            } else {
                executeNormalSpin();
            }
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void executeNormalSpin() {
        if (!gameService.canSpin()) {
            System.out.println("Créditos insuficientes o bonus activo");
            return;
        }
        
        System.out.println("\n--- GIRANDO ---");
        SpinResult result = gameService.executeSpin();
        
        // Mostrar matriz
        printVisibleMatrix(result.getVisibleMatrix());
        
        // Mostrar premios
        if (result.hasPrizes()) {
            System.out.println("\n¡PREMIOS!");
            for (SpinResult.Prize prize : result.getPrizes()) {
                System.out.printf("%s: %d x %d = %d%n", 
                    prize.getLineName(), prize.getCount(), 
                    prize.getMultiplier(), prize.getAmount());
            }
            System.out.println("Total: " + result.getTotalPrize());
        } else {
            System.out.println("\nSin premios");
        }
        
        // Verificar bonus
        if (result.isBonusTriggered()) {
            System.out.println("\n¡¡¡BONUS ACTIVADO!!! (3+ WILD)");
            handleBonusSelection();
        }
        
        System.out.println("Créditos: " + gameService.getCredits());
    }
    
    private void executeBonusFreeSpin() {
        System.out.println("\n--- TIRADA DE BONUS ---");
        System.out.println("Símbolo: " + gameService.getBonusManager().getBonusSymbol());
        System.out.println("Tiradas restantes: " + gameService.getBonusManager().getRemainingFreeSpins());
        
        BonusResult result = gameService.executeBonusFreeSpin();
        
        // Mostrar matriz
        printVisibleMatrix(result.getVisibleMatrix());
        
        // Mostrar resultado
        System.out.println("\nSímbolos bonus: " + result.getBonusSymbolCount());
        if (result.hasPrize()) {
            System.out.println("Premio: " + result.getPrize());
        }
        
        if (result.isReTrigger()) {
            System.out.println("¡¡¡RE-TRIGGER!!! (+10 Free Spins)");
        }
        
        System.out.println("Premio total bonus: " + gameService.getBonusManager().getTotalBonusPrize());
    }
    
    private void handleBonusSelection() {
        System.out.println("\n--- SELECCIÓN DE SÍMBOLO BONUS ---");
        System.out.println("El marco se mueve aleatoriamente...");
        System.out.println("Presione ENTER para detener...");
        
        scanner.nextLine();
        
        // Seleccionar símbolo aleatorio de la matriz visible
        // En implementación real, esto sería interactivo con animación
        Symbol bonusSymbol = selectRandomBonusSymbol();
        gameService.selectBonusSymbol(bonusSymbol);
        
        System.out.println("Símbolo bonus seleccionado: " + bonusSymbol);
        System.out.println("¡Comienzan 10 Free Spins!");
    }
    
    private Symbol selectRandomBonusSymbol() {
        // Seleccionar símbolo aleatorio de los símbolos normales
        Symbol[] normalSymbols = Arrays.stream(Symbol.values())
            .filter(Symbol::isNormalSymbol)
            .toArray(Symbol[]::new);
        return normalSymbols[new Random().nextInt(normalSymbols.length)];
    }
    
    private void configureBet() {
        System.out.println("\n--- CONFIGURAR APUESTA ---");
        System.out.println("Apuesta por línea:");
        long[] betValues = Bet.getAvailableBetValues();
        for (int i = 0; i < betValues.length; i++) {
            System.out.printf("%d. %d créditos%n", i + 1, betValues[i]);
        }
        System.out.print("Seleccione: ");
        
        int betOption = readOption() - 1;
        if (betOption >= 0 && betOption < betValues.length) {
            gameService.setBetPerLine(betValues[betOption]);
        }
        
        System.out.println("\nLíneas activas:");
        int[] lineOptions = Bet.getAvailableActiveLines();
        for (int i = 0; i < lineOptions.length; i++) {
            System.out.printf("%d. %d líneas%n", i + 1, lineOptions[i]);
        }
        System.out.print("Seleccione: ");
        
        int lineOption = readOption() - 1;
        if (lineOption >= 0 && lineOption < lineOptions.length) {
            gameService.setActiveLines(lineOptions[lineOption]);
        }
        
        System.out.println("Apuesta total: " + gameService.getCurrentBet().getTotalBet());
    }
    
    private void showCredits() {
        System.out.println("\n--- CRÉDITOS ---");
        System.out.println("Créditos disponibles: " + gameService.getCredits());
    }
    
    private void showPaytable() {
        System.out.println("\n--- PAYTABLE ---");
        System.out.println("Símbolo | 2x    | 3x    | 4x     | 5x");
        System.out.println("--------|-------|-------|--------|--------");
        
        Symbol[] symbols = {Symbol.SYMBOL_1, Symbol.SYMBOL_2, Symbol.SYMBOL_3, 
                           Symbol.SYMBOL_4, Symbol.SYMBOL_5, Symbol.SYMBOL_6,
                           Symbol.SYMBOL_7, Symbol.SYMBOL_8, Symbol.SYMBOL_9,
                           Symbol.SYMBOL_10, Symbol.SYMBOL_11, Symbol.SYMBOL_12};
        
        for (Symbol symbol : symbols) {
            Map<Integer, Long> paytable = PrizeCalculator.getPaytableForSymbol(symbol);
            System.out.printf("%7s | %5s | %5s | %6s | %5s%n",
                symbol.getDisplayName(),
                paytable.getOrDefault(2, 0L),
                paytable.getOrDefault(3, 0L),
                paytable.getOrDefault(4, 0L),
                paytable.getOrDefault(5, 0L));
        }
    }
    
    private void printVisibleMatrix(Symbol[][] matrix) {
        System.out.println("\nMatriz visible:");
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                System.out.printf("%-8s", matrix[row][col].getDisplayName());
            }
            System.out.println();
        }
    }
    
    private int readOption() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    // Main method
    public static void main(String[] args) {
        BonusManager bonusManager = new BonusManager();
        PrizeCalculator prizeCalculator = new PrizeCalculator();
        SlotMachine slotMachine = new SlotMachine(prizeCalculator, bonusManager);
        GameService gameService = new GameService(slotMachine, bonusManager, 1000);
        
        ConsoleUI ui = new ConsoleUI(gameService);
        ui.start();
    }
}
```

**Responsabilidades:**
- Mostrar menú y opciones
- Capturar entrada del usuario
- Mostrar resultados del juego
- Manejar flujos de bonus

**Dependencias:** GameService, Symbol, SpinResult, BonusResult

---

## Diagrama de Dependencias

```mermaid
classDiagram
    class Symbol {
        <<enum>>
        +int id
        +String displayName
        +isWild() bool
        +isNormalSymbol() bool
    }
    
    class Reel {
        +int reelNumber
        +List~Symbol~ symbols
        +int currentPosition
        +spin(int movements)
        +getVisibleSymbols() List~Symbol~
    }
    
    class Payline {
        +String name
        +int[] rowPositions
        +extractSymbols(Symbol[][] matrix) Symbol[]
    }
    
    class Bet {
        +long betPerLine
        +int activeLines
        +getTotalBet() long
        +calculatePrize(long multiplier) long
    }
    
    class SpinResult {
        +Symbol[][] visibleMatrix
        +int[] reelMovements
        +List~Prize~ prizes
        +boolean bonusTriggered
        +int wildCount
    }
    
    class BonusGame {
        <<enum>> State
        +State state
        +Symbol bonusSymbol
        +int remainingFreeSpins
        +long totalBonusPrize
    }
    
    class BonusResult {
        +Symbol[][] visibleMatrix
        +Symbol bonusSymbol
        +int bonusSymbolCount
        +long prize
        +boolean reTrigger
    }
    
    class SlotMachine {
        +List~Reel~ reels
        +PrizeCalculator prizeCalculator
        +BonusManager bonusManager
        +spin(Bet bet) SpinResult
        +playBonusFreeSpin(Symbol bonusSymbol) BonusResult
    }
    
    class PrizeCalculator {
        +Map PAYTABLE
        +calculateLinePrizes(Symbol[][] matrix, Bet bet) List~Prize~
        +calculateScatterPrize(Symbol symbol, int count, long bet) long
    }
    
    class BonusManager {
        +BonusGame bonusGame
        +long currentBet
        +startBonus(long betPerLine)
        +selectBonusSymbol(Symbol symbol)
        +processFreeSpin(BonusResult result)
    }
    
    class GameService {
        +SlotMachine slotMachine
        +BonusManager bonusManager
        +long credits
        +Bet currentBet
        +executeSpin() SpinResult
        +executeBonusFreeSpin() BonusResult
    }
    
    class ConsoleUI {
        +GameService gameService
        +Scanner scanner
        +start()
        +executeSpin()
        +configureBet()
    }
    
    Symbol <|-- Reel
    Symbol <|-- Payline
    Symbol <|-- SpinResult
    Symbol <|-- BonusGame
    Symbol <|-- BonusResult
    
    Reel <|-- SlotMachine
    Payline <|-- PrizeCalculator
    Bet <|-- GameService
    SpinResult <|-- SlotMachine
    BonusGame <|-- BonusManager
    BonusResult <|-- SlotMachine
    
    PrizeCalculator <|-- SlotMachine
    BonusManager <|-- SlotMachine
    SlotMachine <|-- GameService
    GameService <|-- ConsoleUI
```

---

## Convenciones de Diseño

### Naming
- **Clases:** PascalCase (Symbol, Reel, Payline)
- **Métodos:** camelCase (getVisibleSymbols, calculatePrize)
- **Variables:** camelCase (betPerLine, activeLines)
- **Constantes:** UPPER_SNAKE_CASE (TOTAL_POSITIONS, BASE_BET)
- **Enums:** PascalCase (State, Symbol)

### Estructura
- **Una clase por archivo**
- **Interfaces para componentes principales** (futuro)
- **Builders para construcción de objetos complejos** (futuro)
- **Enums para estados y constantes**

### Inmutabilidad
- **Objetos inmutables** para resultados (SpinResult, BonusResult)
- **Colecciones inmutables** en getters (Collections.unmodifiableList)
- **Clonación de arrays** para evitar mutación externa

### Validación
- **Validación en constructores** para objetos inválidos
- **Excepciones específicas** para diferentes errores
- **Mensajes de error claros** para debugging

---

## Conclusión

El diseño de clases sigue los principios SOLID:
- **Responsabilidad Única:** Cada clase tiene un propósito claro
- **Abierto/Cerrado:** Fácil de extender sin modificar
- **Sustitución de Liskov:** Tipos intercambiables
- **Segregación de Interfaces:** Interfaces pequeñas y específicas
- **Inversión de Dependencias:** Dependencias hacia abstracciones

**Estado:** ✅ DISEÑO DE CLASES COMPLETO - LISTO PARA IMPLEMENTACIÓN