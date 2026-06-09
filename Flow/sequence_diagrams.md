# Diagramas de Secuencia - Slot Machine V2

## Flujo de Giro Normal

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CUI as ConsoleUI
    participant GS as GameService
    participant SM as SlotMachine
    participant PC as PrizeCalculator
    participant R as Reel
    
    Note over U,R: Flujo de giro normal
    
    U->>CUI: Selecciona "Girar"
    CUI->>GS: executeSpin()
    
    alt Créditos insuficientes
        GS-->>CUI: IllegalStateException
        CUI-->>U: Mostrar error
    else Créditos suficientes
        GS->>GS: Descontar apuesta
        GS->>SM: spin(bet)
        
        loop Para cada carril (1-5)
            SM->>R: spin(movements)
            R->>R: Calcular posición final
            R-->>SM: Posición actualizada
        end
        
        SM->>SM: Obtener matriz visible
        SM->>SM: Contar WILDs
        
        SM->>PC: calculateLinePrizes(matrix, bet)
        
        loop Para cada línea activa
            PC->>PC: Extraer símbolos de línea
            PC->>PC: Buscar en paytable
            PC-->>SM: Premio calculado
        end
        
        SM-->>GS: SpinResult
        
        GS->>GS: Sumar premios
        
        alt Bonus activado (3+ WILD)
            GS->>GS: Iniciar bonus
        end
        
        GS-->>CUI: SpinResult
        CUI-->>U: Mostrar matriz y premios
    end
```

---

## Flujo de Bonus Game

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CUI as ConsoleUI
    participant GS as GameService
    participant BM as BonusManager
    participant SM as SlotMachine
    participant PC as PrizeCalculator
    
    Note over U,PC: Flujo completo de Bonus Game
    
    U->>CUI: Selecciona "Girar"
    CUI->>GS: executeSpin()
    GS->>SM: spin(bet)
    SM-->>GS: SpinResult (bonusTriggered=true)
    GS->>BM: startBonus(betPerLine)
    BM->>BM: Estado → SELECTING_SYMBOL
    
    CUI-->>U: Mostrar "BONUS ACTIVADO"
    U->>CUI: Presiona ENTER para detener
    CUI->>GS: selectBonusSymbol(symbol)
    GS->>BM: selectBonusSymbol(symbol)
    BM->>BM: Estado → FREE_SPINS_ACTIVE
    BM->>BM: remainingFreeSpins = 10
    
    loop 10 Free Spins
        U->>CUI: Selecciona "Girar"
        CUI->>GS: executeBonusFreeSpin()
        GS->>SM: playBonusFreeSpin(bonusSymbol)
        
        SM->>SM: Generar movimientos
        loop Para cada carril (1-5)
            SM->>SM: Girar carril
        end
        
        SM->>SM: Obtener matriz visible
        SM->>SM: Contar símbolos bonus
        SM->>SM: Contar WILDs
        
        SM->>PC: calculateScatterPrize(symbol, count, bet)
        PC-->>SM: Premio scatter
        
        alt Re-Trigger (3+ WILD)
            SM->>SM: reTrigger = true
        else Sin re-trigger
            SM->>SM: reTrigger = false
        end
        
        SM-->>GS: BonusResult
        GS->>BM: processFreeSpin(result)
        
        alt Re-Trigger detectado
            BM->>BM: remainingFreeSpins += 10
            BM->>BM: totalFreeSpins += 10
        else Sin re-trigger
            BM->>BM: remainingFreeSpins -= 1
        end
        
        alt remainingFreeSpins <= 0
            BM->>BM: Estado → COMPLETED
        end
        
        GS-->>CUI: BonusResult
        CUI-->>U: Mostrar resultado
    end
    
    CUI-->>U: Mostrar "BONUS COMPLETADO"
    CUI-->>U: Mostrar premio total
```

---

## Flujo de Selección de Símbolo Bonus

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CUI as ConsoleUI
    participant GS as GameService
    participant BM as BonusManager
    
    Note over U,BM: Selección de símbolo bonus
    
    U->>CUI: Presiona ENTER para detener
    CUI->>CUI: Seleccionar símbolo aleatorio
    CUI->>GS: selectBonusSymbol(symbol)
    GS->>BM: selectBonusSymbol(symbol)
    
    alt Estado no válido
        BM-->>GS: IllegalStateException
        GS-->>CUI: Error
        CUI-->>U: Mostrar error
    else Estado válido
        BM->>BM: bonusSymbol = symbol
        BM->>BM: Estado → FREE_SPINS_ACTIVE
        BM->>BM: remainingFreeSpins = 10
        BM->>BM: totalFreeSpins = 10
        BM-->>GS: OK
        GS-->>CUI: OK
        CUI-->>U: Mostrar símbolo seleccionado
        CUI-->>U: Mostrar "Comienzan 10 Free Spins"
    end
```

---

## Flujo de Re-Trigger

```mermaid
sequenceDiagram
    participant GS as GameService
    participant SM as SlotMachine
    participant BM as BonusManager
    participant PC as PrizeCalculator
    
    Note over GS,BM: Re-Trigger durante bonus
    
    GS->>SM: playBonusFreeSpin(bonusSymbol)
    
    SM->>SM: Generar movimientos
    loop Para cada carril (1-5)
        SM->>SM: Girar carril
    end
    
    SM->>SM: Obtener matriz visible
    
    alt 3+ WILD detectados
        SM->>SM: wildCount >= 3
        SM->>SM: reTrigger = true
        SM->>SM: Contar símbolos bonus
        SM->>PC: calculateScatterPrize(symbol, count, bet)
        PC-->>SM: Premio scatter
        
        SM-->>GS: BonusResult(reTrigger=true)
        GS->>BM: processFreeSpin(result)
        
        BM->>BM: bonusResults.add(result)
        BM->>BM: totalBonusPrize += prize
        BM->>BM: remainingFreeSpins += 10
        BM->>BM: totalFreeSpins += 10
        
        BM-->>GS: OK
        GS-->>CUI: BonusResult
        CUI-->>U: Mostrar "RE-TRIGGER (+10 Free Spins)"
    else Menos de 3 WILD
        SM->>SM: reTrigger = false
        SM->>SM: Contar símbolos bonus
        SM->>PC: calculateScatterPrize(symbol, count, bet)
        PC-->>SM: Premio scatter
        
        SM-->>GS: BonusResult(reTrigger=false)
        GS->>BM: processFreeSpin(result)
        
        BM->>BM: bonusResults.add(result)
        BM->>BM: totalBonusPrize += prize
        BM->>BM: remainingFreeSpins -= 1
        
        alt remainingFreeSpins <= 0
            BM->>BM: Estado → COMPLETED
        end
        
        BM-->>GS: OK
        GS-->>CUI: BonusResult
        CUI-->>U: Mostrar resultado
    end
```

---

## Flujo de Configuración de Apuesta

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CUI as ConsoleUI
    participant GS as GameService
    participant B as Bet
    
    Note over U,B: Configuración de apuesta
    
    U->>CUI: Selecciona "Configurar apuesta"
    CUI-->>U: Mostrar opciones de apuesta
    
    U->>CUI: Seleccionar valor por línea
    CUI->>GS: setBetPerLine(value)
    GS->>B: setBetPerLine(value)
    
    alt Valor no válido
        B-->>GS: IllegalArgumentException
        GS-->>CUI: Error
        CUI-->>U: Mostrar error
    else Valor válido
        B->>B: betPerLine = value
        B-->>GS: OK
        GS-->>CUI: OK
    end
    
    CUI-->>U: Mostrar opciones de líneas
    U->>CUI: Seleccionar número de líneas
    CUI->>GS: setActiveLines(lines)
    GS->>B: setActiveLines(lines)
    
    alt Número no válido
        B-->>GS: IllegalArgumentException
        GS-->>CUI: Error
        CUI-->>U: Mostrar error
    else Número válido
        B->>B: activeLines = lines
        B-->>GS: OK
        GS-->>CUI: OK
    end
    
    CUI->>GS: getCurrentBet()
    GS->>B: getTotalBet()
    B-->>GS: totalBet
    GS-->>CUI: totalBet
    CUI-->>U: Mostrar apuesta total
```

---

## Flujo de Cálculo de Premios por Línea

```mermaid
sequenceDiagram
    participant SM as SlotMachine
    participant PC as PrizeCalculator
    participant P as Payline
    
    Note over SM,P: Cálculo de premios por línea
    
    SM->>PC: calculateLinePrizes(matrix, bet)
    
    loop Para cada línea activa
        PC->>P: extractSymbols(matrix)
        P->>P: Obtener símbolos de la línea
        P-->>PC: lineSymbols
        
        PC->>PC: Encontrar primer símbolo no-WILD
        
        alt Primer símbolo es WILD
            PC->>PC: Buscar primer no-WILD
        end
        
        PC->>PC: Contar símbolos coincidentes
        
        loop Para cada posición en línea
            alt Símbolo coincide o es WILD
                PC->>PC: count++
            else Símbolo no coincide
                PC->>PC: break
            end
        end
        
        alt count >= 2
            PC->>PC: Buscar en paytable
            PC->>PC: Calcular premio
            PC-->>SM: Prize
        else count < 2
            PC-->>SM: null
        end
    end
    
    SM-->>PC: List<Prize>
```

---

## Flujo de Cálculo de Premios Scatter

```mermaid
sequenceDiagram
    participant SM as SlotMachine
    participant PC as PrizeCalculator
    
    Note over SM,PC: Cálculo de premios scatter (bonus)
    
    SM->>PC: calculateScatterPrize(symbol, count, bet)
    
    alt count < 2
        PC-->>SM: 0
    else count >= 2
        PC->>PC: Buscar paytable del símbolo
        
        alt Símbolo no tiene paytable
            PC-->>SM: 0
        else Símbolo tiene paytable
            PC->>PC: Buscar multiplicador para count
            
            alt Multiplicador no existe
                PC-->>SM: 0
            else Multiplicador existe
                PC->>PC: Calcular premio
                PC->>PC: prize = bet * multiplier
                PC-->>SM: prize
            end
        end
    end
```

---

## Flujo de Validación de Saldo

```mermaid
sequenceDiagram
    participant GS as GameService
    participant B as Bet
    
    Note over GS,B: Validación de saldo antes de girar
    
    GS->>GS: executeSpin()
    GS->>B: getTotalBet()
    B-->>GS: totalBet
    
    alt credits < totalBet
        GS->>GS: Lanzar IllegalStateException
        GS-->>CUI: Error: Créditos insuficientes
    else credits >= totalBet
        GS->>GS: credits -= totalBet
        GS->>GS: Continuar con giro
    end
```

---

## Flujo de Reset de Bonus

```mermaid
sequenceDiagram
    participant GS as GameService
    participant BM as BonusManager
    participant BG as BonusGame
    
    Note over GS,BG: Reset de bonus después de completarse
    
    GS->>BM: reset()
    BM->>BG: reset()
    
    BG->>BG: state = INACTIVE
    BG->>BG: bonusSymbol = null
    BG->>BG: remainingFreeSpins = 0
    BG->>BG: totalFreeSpins = 0
    BG->>BG: totalBonusPrize = 0
    BG->>BG: bonusResults.clear()
    
    BM->>BM: currentBet = 0
    BM-->>GS: OK
```

---

## Diagrama de Estados del Bonus

```mermaid
stateDiagram-v2
    [*] --> INACTIVE
    
    INACTIVE --> SELECTING_SYMBOL : startBonus()
    
    SELECTING_SYMBOL --> FREE_SPINS_ACTIVE : selectBonusSymbol()
    SELECTING_SYMBOL --> INACTIVE : forceComplete()
    
    FREE_SPINS_ACTIVE --> FREE_SPINS_ACTIVE : playFreeSpin() [reTrigger]
    FREE_SPINS_ACTIVE --> FREE_SPINS_ACTIVE : playFreeSpin() [!reTrigger, spins > 0]
    FREE_SPINS_ACTIVE --> COMPLETED : playFreeSpin() [spins <= 0]
    FREE_SPINS_ACTIVE --> COMPLETED : forceComplete()
    
    COMPLETED --> INACTIVE : reset()
    
    note right of INACTIVE : No hay bonus activo
    note right of SELECTING_SYMBOL : Esperando selección de símbolo
    note right of FREE_SPINS_ACTIVE : Ejecutando tiradas gratis
    note right of COMPLETED : Bonus finalizado
```

---

## Flujo Completo de Sesión

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CUI as ConsoleUI
    participant GS as GameService
    participant SM as SlotMachine
    participant BM as BonusManager
    participant PC as PrizeCalculator
    
    Note over U,PC: Flujo completo de sesión
    
    U->>CUI: Iniciar juego
    CUI->>GS: Constructor(inicialCredits)
    
    loop Mientras usuario quiera jugar
        U->>CUI: Seleccionar opción
        
        alt Opción: Girar
            CUI->>GS: executeSpin()
            
            alt Bonus activo
                GS->>SM: playBonusFreeSpin(symbol)
                SM-->>GS: BonusResult
                GS-->>CUI: BonusResult
            else Juego normal
                GS->>SM: spin(bet)
                SM->>PC: calculateLinePrizes()
                PC-->>SM: prizes
                SM-->>GS: SpinResult
                
                alt Bonus triggered
                    GS->>BM: startBonus()
                end
                
                GS-->>CUI: SpinResult
            end
            
            CUI-->>U: Mostrar resultado
            
        else Opción: Configurar apuesta
            CUI->>GS: setBetPerLine()
            CUI->>GS: setActiveLines()
            CUI-->>U: Mostrar configuración
            
        else Opción: Ver créditos
            CUI->>GS: getCredits()
            GS-->>CUI: credits
            CUI-->>U: Mostrar créditos
            
        else Opción: Ver paytable
            CUI-->>U: Mostrar paytable
            
        else Opción: Salir
            CUI-->>U: Despedida
            Note over U,CUI: Fin del juego
        end
    end
```

---

## Convenciones de Diagramas

### Notación
- **Rectángulos:** Participantes/Objetos
- **Flechas sólidas:** Llamadas síncronas
- **Flechas punteadas:** Respuestas
- **Rectángulos punteados:** Activación de objeto
- **Note:** Comentarios informativos
- **alt/else:** Alternativas condicionales
- **loop:** Repetición
- **opt:** Opcional

### Colores (en implementación visual)
- **Azul:** Participantes principales
- **Verde:** Operaciones exitosas
- **Rojo:** Errores
- **Amarillo:** Estados intermedios

### Nombres
- **Participantes:** Nombres descriptivos (GameService, SlotMachine)
- **Métodos:** camelCase (executeSpin, calculatePrize)
- **Variables:** camelCase (credits, totalBet)

---

## Conclusión

Los diagramas de secuencia cubren todos los flujos principales del sistema:

1. **Giro normal** - Flujo básico de juego
2. **Bonus game** - Flujo completo de bonus
3. **Selección de símbolo** - Interacción con bonus
4. **Re-trigger** - Mecánica especial
5. **Configuración** - Cambios de apuesta
6. **Cálculo de premios** - Lógica de negocio
7. **Validación** - Reglas de negocio
8. **Reset** - Limpieza de estado

Cada diagrama documenta:
- Participantes involucrados
- Secuencia de llamadas
- Alternativas y condiciones
- Estados del sistema
- Flujos de error

**Estado:** ✅ DIAGRAMAS DE SECUENCIA COMPLETOS - LISTO PARA IMPLEMENTACIÓN