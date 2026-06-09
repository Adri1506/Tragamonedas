# Design Bundle - Slot Machine V2

## System Overview

### Project Purpose
Slot Machine V2 es una tragamonedas de 5 carriles desarrollada bajo una arquitectura desacoplada de la interfaz gráfica. La lógica del juego debe funcionar completamente en consola antes de implementar JavaFX.

### Major Features
- **5 carriles × 44 posiciones** cada uno
- **Área visible de 3×5** (3 filas × 5 columnas)
- **Sistema de apuestas** con 6 niveles (10-320 créditos)
- **3 líneas de juego** predefinidas (superior, central, inferior)
- **Bonus Game** con mecánica scatter y re-trigger
- **12 símbolos normales** + **1 símbolo WILD**

### Technology Overview
- **Java 17+ LTS** como versión mínima
- **JavaFX 17+** para interfaz gráfica (Fase 3)
- **JUnit 5 + Mockito** para testing
- **Maven** como sistema de build (recomendado)

---

## Architectural Style

### Selected Style: **Layered Architecture + Clean Architecture Principles**

### Justification
1. **Separación clara de responsabilidades**: Cada capa tiene un propósito único
2. **Independencia de frameworks**: La lógica de negocio no depende de JavaFX ni de la UI de consola
3. **Testeabilidad**: Cada capa puede ser probada de forma aislada
4. **Escalabilidad**: Fácil de extender con nuevas interfaces (JavaFX, web, etc.)
5. **Simplicidad**: Usa patrones probados sin complejidad innecesaria

### Simplicity Rationale
- No se requiere microservicios para un juego monolítico
- No se necesita CQRS ni Event Sourcing para este dominio
- La complejidad está en la lógica de negocio, no en la infraestructura
- El sistema debe ser mantenible por un equipo pequeño

---

## Modules

### Module List
1. **Model** - Entidades y reglas de negocio puras
2. **Service** - Lógica de orquestación y casos de uso
3. **Console** - Interfaz de línea de comandos
4. **JavaFX** - Interfaz gráfica (Fase 3)

### Responsibilities
- **Model**: Definir entidades, validaciones, reglas de negocio
- **Service**: Orquestar flujos, calcular premios, gestionar estado
- **Console**: Interactuar con usuario en terminal
- **JavaFX**: Interactuar con usuario gráficamente

### Dependency Direction
```
Console → Service → Model
JavaFX → Service → Model
```

### Boundaries
- Model no depende de nadie
- Service solo depende de Model
- Console y JavaFX solo dependen de Service

---

## Component Responsibilities

### Model Components

#### Symbol (Enum)
- **Owns:** Definición de todos los símbolos
- **Exposes:** Métodos de identificación (isWild, isNormalSymbol)
- **Forbids:** Lógica de presentación o servicio

#### Reel
- **Owns:** 44 posiciones de símbolos por carril
- **Exposes:** Girar, obtener símbolos visibles
- **Forbids:** Cálculo de premios, gestión de estado

#### Payline
- **Owns:** Definición de líneas de juego
- **Exposes:** Extracción de símbolos de línea
- **Forbids:** Cálculo de premios

#### Bet
- **Owns:** Estado de apuesta actual
- **Exposes:** Validación, cálculo de costo total
- **Forbids:** Persistencia, presentación

#### SpinResult
- **Owns:** Resultado de un giro
- **Exposes:** Matriz visible, premios, estado de bonus
- **Forbids:** Mutación externa

#### BonusGame
- **Owns:** Estado del bonus game (máquina de estados)
- **Exposes:** Transiciones de estado, propiedades
- **Forbids:** Lógica de cálculo de premios

#### BonusResult
- **Owns:** Resultado de una tirada de bonus
- **Exposes:** Conteo de símbolos, premio, re-trigger
- **Forbids:** Mutación externa

### Service Components

#### SlotMachine
- **Owns:** Coordinación principal del juego
- **Exposes:** Girar, jugar tirada de bonus
- **Forbids:** Lógica de presentación

#### PrizeCalculator
- **Owns:** Cálculo de premios según paytable
- **Exposes:** Calcular premios por líneas y scatter
- **Forbids:** Gestión de estado

#### BonusManager
- **Owns:** Gestión del estado del bonus
- **Exposes:** Transiciones de bonus, información de estado
- **Forbids:** Cálculo de premios

#### GameService
- **Owns:** Orquestación de flujos de juego
- **Exposes:** Ejecutar giros, configurar apuesta
- **Forbids:** Lógica de presentación

### Console Components

#### ConsoleUI
- **Owns:** Interacción con usuario en terminal
- **Exposes:** Menú, visualización de resultados
- **Forbids:** Lógica de negocio

---

## Data Flow

### Request Flow
```
Usuario → ConsoleUI/JavaFX → GameService → SlotMachine → PrizeCalculator/BonusManager → Model
```

### Response Flow
```
Model → PrizeCalculator/BonusManager → SlotMachine → GameService → ConsoleUI/JavaFX → Usuario
```

### Persistence Flow (Fase 4)
```
Model → Persistence → Database/Files
```

### Integration Flow
```
ConsoleUI/JavaFX → (Eventos) → GameService → (Servicios) → Model
```

---

## Integration Strategy

### External Service Integration
- **Persistencia (Fase 4):** Archivos JSON para configuración y estado
- **Logging (Fase 2):** SLF4J + Logback para trazabilidad
- **Configuración (Fase 4):** Archivos JSON externos

### API Interaction Patterns
- **Patrón Façade:** SlotMachine expone interfaz simple para operaciones complejas
- **Patrón Strategy:** PrizeCalculator usa estrategias diferentes para líneas vs scatter
- **Patrón State:** BonusManager maneja estados del bonus game

### Authentication Integration Points
- No requerido para MVP (usuario único local)

### Messaging Patterns
- No requerido para MVP (comunicación síncrona)

---

## Dependency Rules

### Allowed Dependencies
- Model: Sin dependencias externas
- Service: Solo depende de Model
- Console/JavaFX: Solo depende de Service

### Forbidden Dependencies
- Model no debe depender de Console/JavaFX
- Model no debe depender de Service
- Console/JavaFX no debe contener lógica de negocio

### Direction Rules
- Todas las dependencias apuntan hacia el dominio (inward dependency rule)
- Las capas externas dependen de capas internas
- Nunca al revés

---

## Architectural Risks

### Coupling Risks
1. **Riesgo:** Presentación acoplada a lógica de negocio
   - **Mitigación:** Interfaces claras entre capas, inyección de dependencias

2. **Riesgo:** Servicios acoplados entre sí
   - **Mitigación:** Cada servicio tiene responsabilidad única, comunicación a través de dominio

### Dependency Risks
1. **Riesgo:** Dependencias circulares entre módulos
   - **Mitigación:** Regla estricta de dirección de dependencias

2. **Riesgo:** Acoplamiento a frameworks específicos
   - **Mitigación:** Abstracciones en capa de dominio

### Maintenance Risks
1. **Riesgo:** Código difícil de mantener y extender
   - **Mitigación:** Principios SOLID, tests exhaustivos, documentación

2. **Riesgo:** Complejidad creciente sin control
   - **Mitigación:** Revisión periódica de arquitectura, refactorización continua

### Scalability Risks
1. **Riesgo:** Rendimiento insuficiente para cálculos complejos
   - **Mitigación:** Precálculo de distribuciones, caching, profiling

2. **Riesgo:** Dificultad para agregar nuevas funcionalidades
   - **Mitigación:** Diseño modular, interfaces estables

---

## Scalability Considerations

### Expected Growth
- **Fase 1:** Motor en consola (MVP)
- **Fase 2:** Pruebas de equilibrio y ajustes
- **Fase 3:** Interfaz gráfica JavaFX
- **Fase 4:** Animaciones, sonidos, persistencia

### Architectural Limitations
1. **Monolito:** Sistema diseñado como monolito, no como microservicios
2. **Sincrónico:** Comunicación síncrona entre capas
3. **Single-user:** Diseñado para usuario único local

### Scalability Risks
1. **Rendimiento:** Cálculos de probabilidad pueden ser costosos
   - **Mitigación:** Precálculo, caching, optimización de algoritmos

2. **Complejidad:** Bonus game con múltiples reglas
   - **Mitigación:** Máquina de estados explícita, tests exhaustivos

3. **Mantenimiento:** Código complejo difícil de mantener
   - **Mitigación:** Separación clara de responsabilidades, documentación

---

## UI Specification

### Navigation Structure
```
Main Menu
├── Spin (execute spin)
├── Configure Bet
│   ├── Bet per line
│   └── Active lines
├── Show Credits
├── Show Paytable
└── Exit
```

### User Flows

#### Normal Spin Flow
1. User selects "Spin"
2. System validates credits
3. System executes spin
4. System displays matrix
5. System displays prizes (if any)
6. System checks bonus trigger
7. If bonus triggered, start bonus selection

#### Bonus Flow
1. System freezes matrix
2. Frame moves randomly
3. User presses "STOP"
4. System selects random symbol
5. System starts 10 free spins
6. User spins repeatedly
7. System calculates scatter prizes
8. If re-trigger, add 10 spins
9. When spins = 0, bonus completes
10. System displays total bonus prize

### Screen Definitions

#### Main Screen
- **Purpose:** Primary game interface
- **Components:** Menu, credits display, bet display, matrix display
- **Actions:** Spin, configure bet, view credits, view paytable, exit
- **States:** Normal, bonus active

#### Spin Screen
- **Purpose:** Display spin results
- **Components:** Matrix, prizes list, total prize
- **Actions:** Continue (return to main)
- **States:** Loading, result displayed

#### Bonus Selection Screen
- **Purpose:** Select bonus symbol
- **Components:** Frozen matrix, moving frame, stop button
- **Actions:** Stop frame
- **States:** Frame moving, symbol selected

#### Bonus Free Spins Screen
- **Purpose:** Display bonus progress
- **Components:** Matrix, remaining spins, bonus prize, symbol info
- **Actions:** Spin
- **States:** Spinning, result displayed, re-trigger, completed

### Reusable Components
- **MatrixDisplay:** Shows 3×5 symbol grid
- **CreditsDisplay:** Shows current credits
- **BetDisplay:** Shows current bet configuration
- **PrizeDisplay:** Shows prize details
- **MenuComponent:** Navigation menu

### Form Behavior
- **Validation:** Real-time validation for bet changes
- **Errors:** Clear error messages for invalid actions
- **Success:** Confirmation messages for successful actions
- **Loading:** Loading indicators for long operations

### Responsive Rules
- **Mobile:** Single column, scrollable matrix
- **Tablet:** Two columns, larger matrix
- **Desktop:** Full layout with side panels

### Accessibility Requirements
- **Keyboard:** Full keyboard navigation
- **Screen Reader:** Semantic HTML, ARIA labels
- **Contrast:** High contrast colors
- **Font Size:** Scalable text

---

## API Contract

### Endpoints (Internal Service Calls)

#### GameService
- **executeSpin()**: Execute normal spin
- **executeBonusFreeSpin()**: Execute bonus free spin
- **selectBonusSymbol(symbol)**: Select bonus symbol
- **setBetPerLine(value)**: Set bet per line
- **setActiveLines(lines)**: Set active lines
- **getCredits()**: Get current credits
- **canSpin()**: Check if can spin

#### SlotMachine
- **spin(bet)**: Execute spin with bet
- **playBonusFreeSpin(symbol)**: Play bonus free spin

#### PrizeCalculator
- **calculateLinePrizes(matrix, bet)**: Calculate line prizes
- **calculateScatterPrize(symbol, count, bet)**: Calculate scatter prize

#### BonusManager
- **startBonus(betPerLine)**: Start bonus
- **selectBonusSymbol(symbol)**: Select bonus symbol
- **processFreeSpin(result)**: Process free spin result

### Request Schemas

```java
// Bet
class BetRequest {
    long betPerLine;  // 10, 20, 40, 80, 160, 320
    int activeLines;  // 1, 2, 3
}

// Bonus Selection
class BonusSelectionRequest {
    Symbol symbol;  // Not WILD
}
```

### Response Schemas

```java
// Spin Result
class SpinResponse {
    Symbol[][] visibleMatrix;  // 3×5 matrix
    int[] reelMovements;       // Movements per reel
    List<PrizeResponse> prizes;
    boolean bonusTriggered;
    int wildCount;
}

// Bonus Result
class BonusResponse {
    Symbol[][] visibleMatrix;
    Symbol bonusSymbol;
    int bonusSymbolCount;
    long prize;
    boolean reTrigger;
    int wildCount;
}

// Prize
class PrizeResponse {
    Symbol symbol;
    int count;
    long multiplier;
    long amount;
    String lineName;  // null for scatter
}
```

### Error Responses

```java
// Insufficient Credits
class InsufficientCreditsError {
    String message = "Insufficient credits";
    long available;
    long required;
}

// Invalid Bet
class InvalidBetError {
    String message = "Invalid bet value";
    long value;
    List<Long> validValues;
}

// Invalid State
class InvalidStateError {
    String message = "Invalid operation for current state";
    String currentState;
    String requiredState;
}
```

### Authentication and Authorization
- No authentication required for MVP
- Single user local access
- No authorization needed

---

## Data Schema Final

### Entities

#### Symbol (Enum)
```java
enum Symbol {
    SYMBOL_1(1, "Símbolo 1"),
    SYMBOL_2(2, "Símbolo 2"),
    // ... 12 symbols
    WILD(0, "WILD");
    
    int id;
    String displayName;
}
```

#### Reel
```java
class Reel {
    int reelNumber;           // 1-5
    List<Symbol> symbols;     // 44 symbols
    int currentPosition;      // 0-43
}
```

#### Payline
```java
class Payline {
    String name;              // "Superior", "Central", "Inferior"
    int[] rowPositions;       // [0,0,0,0,0], [1,1,1,1,1], [2,2,2,2,2]
}
```

#### Bet
```java
class Bet {
    long betPerLine;          // 10, 20, 40, 80, 160, 320
    int activeLines;          // 1, 2, 3
}
```

#### SpinResult
```java
class SpinResult {
    Symbol[][] visibleMatrix; // 3×5 matrix
    int[] reelMovements;      // Movements per reel
    List<Prize> prizes;       // List of prizes
    boolean bonusTriggered;   // 3+ WILDs
    int wildCount;            // Number of WILDs
}
```

#### BonusGame
```java
class BonusGame {
    enum State {
        INACTIVE,
        SELECTING_SYMBOL,
        FREE_SPINS_ACTIVE,
        COMPLETED
    }
    
    State state;
    Symbol bonusSymbol;
    int remainingFreeSpins;
    int totalFreeSpins;
    long totalBonusPrize;
    List<BonusResult> bonusResults;
}
```

#### BonusResult
```java
class BonusResult {
    Symbol[][] visibleMatrix;
    Symbol bonusSymbol;
    int bonusSymbolCount;
    long prize;
    boolean reTrigger;
    int wildCount;
}
```

### Relationships
- **Reel** contains 44 **Symbol** instances
- **Payline** extracts symbols from visible matrix
- **Bet** used by **SlotMachine** and **PrizeCalculator**
- **SpinResult** contains multiple **Prize** instances
- **BonusGame** contains multiple **BonusResult** instances
- **BonusManager** manages **BonusGame** state

### Constraints
- **Reel:** Exactly 44 symbols per reel
- **Bet:** Only valid values (10, 20, 40, 80, 160, 320)
- **Active Lines:** Only 1, 2, or 3
- **Bonus Symbol:** Cannot be WILD
- **Free Spins:** Start at 10, increment by 10 on re-trigger

### Indexes (When Justified)
- **Symbol lookup:** Enum provides O(1) access
- **Paytable lookup:** Map provides O(1) access
- **Bonus state:** Enum provides O(1) state checks

### Migration Strategy
- **Phase 1-3:** No persistence needed
- **Phase 4:** JSON files for game state and configuration
- **Future:** Database migration if multi-user required

---

## Integration Plan

### Sync Checkpoints Between Layers
1. **Model → Service:** After entity creation/validation
2. **Service → Console/JavaFX:** After business logic execution
3. **Console/JavaFX → Service:** After user input
4. **Service → Model:** After state changes

### Dependency Order
1. **Database (Phase 4):** If persistence required
2. **Backend (Model + Service):** Core logic
3. **Frontend (Console/JavaFX):** User interface

### Blocking Issue Escalation Path
1. **Level 1:** Developer self-resolution
2. **Level 2:** Team lead consultation
3. **Level 3:** Architect decision
4. **Level 4:** Stakeholder escalation

---

## Integration Test Cases

### Frontend ↔ Backend Flow Tests
1. **Test:** User clicks spin → GameService executes → Matrix displayed
2. **Test:** User changes bet → Validation occurs → Bet updated
3. **Test:** Bonus triggered → Selection starts → Free spins begin
4. **Test:** Re-trigger occurs → Spins added → Bonus continues

### Backend ↔ Database Flow Tests (Phase 4)
1. **Test:** Save game state → Load game state → State consistent
2. **Test:** Save configuration → Load configuration → Config valid
3. **Test:** Save history → Load history → History complete

### End-to-End Error Handling Tests
1. **Test:** Insufficient credits → Error displayed → User informed
2. **Test:** Invalid bet → Validation error → User prompted
3. **Test:** Invalid bonus state → Error handled → State preserved
4. **Test:** System error → Graceful recovery → Game continues

### Performance Checkpoints at Integration Points
1. **Test:** Spin execution < 100ms
2. **Test:** Prize calculation < 50ms
3. **Test:** Bonus processing < 100ms
4. **Test:** UI response < 16ms (60 FPS)

---

## Implementation Guidelines

### Conventions
- **Naming:** PascalCase for classes, camelCase for methods/variables
- **Files:** One class per file
- **Packages:** com.tragamonedas.{layer}.{component}
- **Documentation:** Javadoc for public APIs

### Patterns to Follow
- **Single Responsibility:** Each class does one thing well
- **Dependency Injection:** Use interfaces for flexibility
- **Immutable Objects:** For results and value objects
- **Builder Pattern:** For complex object construction
- **State Pattern:** For bonus game states

### Anti-Patterns to Avoid
- **God Class:** Don't put everything in one class
- **Feature Envy:** Don't access other class's data excessively
- **Data Clumps:** Group related data into objects
- **Primitive Obsession:** Use objects instead of primitives
- **Switch Statements:** Use polymorphism instead
- **Shotgun Surgery:** One change affects many classes
- **Parallel Inheritance:** Avoid unnecessary class hierarchies

---

## Appendices

### Appendix A: Paytable Reference

| Symbol | 2× | 3× | 4× | 5× |
|--------|-----|-----|-----|-----|
| 1-3 | - | x5 | x25 | x100 |
| 4-6 | - | x5 | x40 | x150 |
| 7-8, 12 | x5 | x30 | x100 | x750 |
| 9 | x5 | x40 | x400 | x2000 |
| 11 | - | x100 | x500 | x2000 |
| 10 | x10 | x100 | x1000 | x10000 |

### Appendix B: Symbol Distribution

| Symbol | Count | Probability |
|--------|-------|-------------|
| 1 | 6 | 13.64% |
| 2 | 5 | 11.36% |
| 3 | 5 | 11.36% |
| 4 | 4 | 9.09% |
| 5 | 4 | 9.09% |
| 6 | 4 | 9.09% |
| 7 | 3 | 6.82% |
| 8 | 3 | 6.82% |
| 12 | 3 | 6.82% |
| 9 | 2 | 4.55% |
| 11 | 1 | 2.27% |
| 10 | 1 | 2.27% |
| WILD | 3 | 6.82% |
| **Total** | **44** | **100%** |

### Appendix C: Game Rules Summary

1. **Normal Play:**
   - 5 reels × 44 positions each
   - 3 visible symbols per reel (3×5 matrix)
   - 3 predefined paylines
   - Prizes based on paytable

2. **WILD Symbol:**
   - Replaces any normal symbol
   - Triggers bonus with 3+ visible

3. **Bonus Game:**
   - Triggered by 3+ WILD
   - Select bonus symbol via moving frame
   - 10 free spins
   - Scatter mechanic (any position)
   - Re-trigger: +10 spins with 3+ WILD

4. **Betting:**
   - Base bet: 10 credits
   - Double up to 5 times (10, 20, 40, 80, 160, 320)
   - 1, 2, or 3 active lines
   - Total cost = bet per line × active lines

---

**Document Version:** 1.0
**Last Updated:** 2026-06-08
**Status:** ✅ COMPLETE - READY FOR IMPLEMENTATION