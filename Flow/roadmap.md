# Roadmap - Slot Machine V2

## Visión General

Tragamonedas de 5 carriles con arquitectura desacoplada. Motor de juego en consola antes de implementar JavaFX.

---

## Fase 1: Motor en Consola (MVP)

**Duración estimada:** 2-3 semanas
**Objetivo:** Motor completo funcionando en terminal

### 1.1 Infraestructura del Proyecto
- Configurar proyecto Maven/Gradle
- Crear estructura de paquetes
- Definir dependencias (JUnit 5, Mockito)

### 1.2 Capa de Dominio
| Componente | Descripción | Dependencias |
|------------|-------------|--------------|
| Symbol | Enum de 13 símbolos (12 normales + WILD) | Ninguna |
| Reel | Carril con 44 posiciones | Symbol |
| Payline | 3 líneas predefinidas | Symbol |
| Bet | Estado de apuesta (10-320 × 1-3 líneas) | Ninguna |
| SpinResult | Resultado de giro con matriz 3×5 | Symbol |
| BonusGame | Máquina de estados del bonus | Symbol, BonusResult |
| BonusResult | Resultado de tirada bonus | Symbol |

### 1.3 Capa de Servicios
| Componente | Descripción | Dependencias |
|------------|-------------|--------------|
| PrizeCalculator | Paytable y cálculo de premios | Symbol, Payline, Bet |
| BonusManager | Gestión de estados del bonus | BonusGame |
| SlotMachine | Coordinador principal (5 carriles) | Reel, PrizeCalculator, BonusManager |
| GameService | Orquestación de flujos + créditos | SlotMachine, BonusManager |

### 1.4 Capa de Presentación
| Componente | Descripción | Dependencias |
|------------|-------------|--------------|
| ConsoleUI | Interfaz de línea de comandos | GameService |

### 1.5 Testing
| Tipo | Cobertura | Herramientas |
|------|-----------|--------------|
| Unitarios | >80% | JUnit 5 |
| Integración | Flujos completos | JUnit 5 + Mockito |
| Límites | Boundary conditions | JUnit 5 |

---

## Fase 2: Testing de Equilibrio

**Duración estimada:** 1 semana
**Objetivo:** Verificar RTP y volatilidad

### 2.1 Análisis de Probabilidades
- Calcular RTP teórico por símbolo
- Simular millones de giros
- Verificar distribución real vs teórica

### 2.2 Ajuste de Distribución
- Analizar volatilidad del juego
- Ajustar frecuencia de bonus
- Verificar rango de premios

### 2.3 Métricas de Éxito
- RTP teórico vs real: dentro de 1%
- Volatilidad en rango esperado
- Frecuencia de bonus: ~1 en 150-200 giros

---

## Fase 3: JavaFX

**Duración estimada:** 3-4 semanas
**Objetivo:** Interfaz gráfica completa

### 3.1 Configuración JavaFX
- Configurar JavaFX SDK
- Crear estructura de FXML
- Integrar con Maven/Gradle

### 3.2 Componentes Visuales
| Componente | Descripción |
|------------|-------------|
| MainController | Controlador principal |
| ReelView | Visualización de carriles |
| BonusView | Pantalla de bonus |
| AnimationManager | Gestión de animaciones |

### 3.3 Animaciones Básicas
- Animación de giros de carriles
- Efectos de premios
- Transiciones entre estados

### 3.4 Integración Motor-UI
- Binding de propiedades
- Actualización en tiempo real
- Manejo de eventos de usuario

---

## Fase 4: Funcionalidades Avanzadas

**Duración estimada:** 2-3 semanas
**Objetivo:** Experiencia completa

### 4.1 Animaciones Complejas
- Efectos de partículas
- Animaciones de bonus
- Transiciones elaboradas

### 4.2 Sonidos
- Efectos de sonido por evento
- Música de fondo
- Sonidos de premios

### 4.3 Persistencia
- Guardar/cargar estado de juego
- Historial de giros
- Estadísticas de jugador

---

## Camino Crítico

```
Infraestructura → Symbol → Reel → Payline → Bet → PrizeCalculator
                                                        ↓
                                              SlotMachine → GameService → ConsoleUI
                                                        ↓
                                              BonusGame → BonusManager
```

**Tareas en el camino crítico:**
1. Configurar proyecto
2. Implementar Symbol (enum)
3. Implementar Reel (carriles)
4. Implementar PrizeCalculator (paytable)
5. Implementar SlotMachine (coordinador)
6. Implementar GameService (orquestación)
7. Implementar ConsoleUI (interfaz)

---

## Riesgos Identificados

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|--------------|---------|------------|
| Complejidad Bonus | Alta | Alto | Implementar por separado, tests exhaustivos |
| Cálculo Premios | Media | Alto | Tabla de lookup explícita |
| Estado Bonus | Alta | Alto | Máquina de estados explícita |
| Rendimiento | Media | Medio | Precálculo, caching |

---

## Dependencias Técnicas

- **Java 17+ LTS**
- **JavaFX 17+** (Fase 3)
- **Maven 3.8+** (recomendado)
- **JUnit 5**
- **Mockito 4+**
- **SLF4J + Logback** (opcional, Fase 2)

---

## Criterios de Aceptación Global

### Motor de Juego
- [ ] 5 carriles × 44 posiciones funcionando
- [ ] Área visible 3×5 correctamente
- [ ] Giros independientes por carril
- [ ] Cálculo de posición final correcto

### Sistema de Apuestas
- [ ] Apuesta base de 10 créditos
- [ ] Doblado de apuesta (10-320)
- [ ] Selección de líneas (1-3)
- [ ] Validación de saldo

### Símbolos y Premios
- [ ] 13 símbolos implementados
- [ ] Distribución oficial respetada
- [ ] Paytable completa
- [ ] WILD como comodín

### Bonus Game
- [ ] Activación con 3+ WILD
- [ ] Selección de símbolo
- [ ] 10 Free Spins
- [ ] Mecánica scatter
- [ ] Re-Trigger (+10 spins)

### Interfaz
- [ ] Menú funcional
- [ ] Visualización de matriz
- [ ] Feedback de resultados
- [ ] Manejo de errores

---

## Estimación Total

| Fase | Duración | Complejidad |
|------|----------|-------------|
| Fase 1: Motor Consola | 2-3 semanas | Alta |
| Fase 2: Testing Equilibrio | 1 semana | Media |
| Fase 3: JavaFX | 3-4 semanas | Alta |
| Fase 4: Avanzadas | 2-3 semanas | Media |
| **Total** | **8-11 semanas** | - |

---

**Estado:** ✅ ROADMAP COMPLETO - LISTO PARA PLANIFICACIÓN DE TAREAS
