# Validation Notes - Slot Machine V2

## Context Status: ✅ CONTEXT_VALID

El contexto proporcionado en PROJECT.md es suficiente para iniciar el diseño de la arquitectura y el motor del juego.

---

## Requisitos Identificados

### Requisitos Funcionales

1. **Motor de Juego Base**
   - Sistema de 5 carriles con 44 posiciones cada uno
   - Área visible de 3x5 (3 filas, 5 columnas)
   - Sistema de giro independiente por carril
   - Cálculo de posición final: `offsetFinal = movimientos % 44`

2. **Sistema de Apuestas**
   - Apuesta base: 10 créditos
   - Doblado de apuesta hasta 5 veces (10, 20, 40, 80, 160, 320)
   - Selección de líneas activas: 1, 2 o 3
   - Costo total: Apuesta por línea × Líneas activas

3. **Sistema de Premios**
   - 12 símbolos normales + 1 símbolo especial (WILD)
   - Paytable oficial con multiplicadores específicos por símbolo
   - Fórmula: Premio = Apuesta × Multiplicador

4. **Sistema WILD**
   - Comodín que reemplaza cualquier símbolo normal
   - Activa Bonus Game con 3 o más WILD visibles
   - Revisa toda la matriz visible (no depende de líneas activas)

5. **Bonus Game**
   - Activación: 3 o más WILD visibles
   - Selección de símbolo bonus mediante marco luminoso
   - 10 Free Spins iniciales
   - Mecánica especial: símbolo bonus combina en cualquier posición visible
   - WILD no cuenta como símbolo bonus durante el bonus
   - Re-Trigger: +10 Free Spins si aparecen 3+ WILD durante bonus

### Requisitos No Funcionales

1. **Arquitectura Desacoplada**
   - Lógica del juego debe funcionar en consola antes de JavaFX
   - Separación clara entre motor y presentación
   - JavaFX solo representa visualmente el estado del motor

2. **Fases de Desarrollo**
   - Fase 1: Motor completo en consola
   - Fase 2: Pruebas de equilibrio
   - Fase 3: Implementación JavaFX
   - Fase 4: Animaciones, efectos, sonidos, persistencia

---

## Distribución de Símbolos por Carril (44 posiciones)

| Símbolo | Cantidad | Probabilidad |
|---------|----------|--------------|
| 1       | 6        | 13.64%       |
| 2       | 5        | 11.36%       |
| 3       | 5        | 11.36%       |
| 4       | 4        | 9.09%        |
| 5       | 4        | 9.09%        |
| 6       | 4        | 9.09%        |
| 7       | 3        | 6.82%        |
| 8       | 3        | 6.82%        |
| 12      | 3        | 6.82%        |
| 9       | 2        | 4.55%        |
| 11      | 1        | 2.27%        |
| 10      | 1        | 2.27%        |
| WILD    | 3        | 6.82%        |
| **Total** | **44**  | **100%**     |

---

## Paytable Resumen

| Símbolo | 2×  | 3×    | 4×     | 5×      |
|---------|-----|-------|--------|---------|
| 1-3     | -   | x5    | x25    | x100    |
| 4-6     | -   | x5    | x40    | x150    |
| 7-8, 12 | x5  | x30   | x100   | x750    |
| 9       | x5  | x40   | x400   | x2000   |
| 11      | -   | x100  | x500   | x2000   |
| 10      | x10 | x100  | x1000  | x10000  |

---

## Información Faltante / Suposiciones

### Suposiciones Explícitas

1. **Cada carril tiene su propio orden de símbolos** - No se especifica si los 5 carriles idénticos o diferentes. Se asume que pueden ser diferentes.

2. **El bonus se activa con 3+ WILD en cualquier posición visible** - Se revisa toda la matriz 3x5, no por líneas.

3. **Durante el bonus, el símbolo bonus combina scatter** - No se consideran líneas tradicionales, solo cantidad total visible.

4. **El WILD no reemplaza al símbolo bonus durante el bonus** - Explícito en el documento.

5. **Re-Trigger mantiene el mismo símbolo bonus** - No se reinicia ni se selecciona nuevo símbolo.

### Información No Especificada (Requiere Clarificación)

1. **¿Los 5 carriles tienen distribución idéntica o diferente?**
   - El documento dice "Cada carril posee su propio orden de símbolos"
   - Pero la distribución oficial parece ser la misma para todos
   - **Decisión: Asumir distribución idéntica, orden diferente**

2. **¿Qué sucede si el jugador no tiene créditos suficientes?**
   - No se especifica manejo de saldo insuficiente
   - **Decisión: Asumir que el juego bloquea apuestas que excedan el saldo**

3. **¿Hay límite máximo de créditos?**
   - No se especifica
   - **Decisión: Asumir sin límite máximo (tipo long)**

4. **¿Persistencia de datos entre sesiones?**
   - Fase 4 menciona persistencia, pero no se especifica
   - **Decisión: Fase 1-3 sin persistencia**

5. **¿Velocidad de animación del marco en bonus?**
   - No se especifica
   - **Decisión: Asumir velocidad configurable, default 100ms por posición**

---

## Validación Técnica

### Tecnologías Requeridas

- **Java** (versión no especificada, asumir 17+ LTS)
- **JavaFX** (para Fase 3+)
- **Maven o Gradle** (sistema de build no especificado)

### Arquitectura Propuesta

```
src/main/java/com/tragamonedas/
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
└── javafx/ (Fase 3+)
    ├── MainController.java
    ├── AnimationManager.java
    ├── ReelView.java
    └── BonusView.java
```

### Dependencias Críticas

1. **Generador de números aleatorios** - Necesario para giros y bonus
2. **Manejo de estado del juego** - Créditos, apuestas, bonus activo
3. **Cálculo de premios** - Según paytable oficial
4. **Sistema de líneas** - 3 líneas predefinidas

---

## Riesgos Identificados

1. **Riesgo de Complejidad del Bonus**
   - El bonus tiene múltiples reglas (selección, re-trigger, WILD especial)
   - Mitigación: Implementar y probar cada componente por separado

2. **Riesgo de Cálculo de Premios**
   - Multiplicadores variables por símbolo y cantidad
   - Mitigación: Tabla de lookup explícita, no fórmulas

3. **Riesgo de Estado del Bonus**
   - Múltiples estados (inactivo, selección, free spins, re-trigger)
   - Mitigación: Máquina de estados explícita

4. **Riesgo de Rendimiento**
   - Cálculos de probabilidad pueden ser costosos
   - Mitigación: Precálculo de distribuciones, caching

---

## Checklist de Validación

- [x] Todos los requisitos son medibles
- [x] No existen requisitos conflictivos
- [x] Los límites del alcance son explícitos
- [x] Los elementos fuera de alcance están documentados
- [x] La viabilidad técnica está confirmada
- [x] Los riesgos están identificados con mitigación
- [x] Las suposiciones son explícitas
- [x] La información desconocida está reportada

---

## Estado Final

**✅ VALIDACIÓN COMPLETA - LISTO PARA DISEÑO**

El contexto es suficiente para iniciar el diseño de la arquitectura y la implementación del motor del juego en consola.
