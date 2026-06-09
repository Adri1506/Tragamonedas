# Sprint Plan - Slot Machine V2

## Visión General

Plan de sprints para el desarrollo de Slot Machine V2. Cada sprint tiene duración de 1 semana (40 horas laborales).

---

## Sprint 1: Infraestructura y Dominio Base

**Duración:** 1 semana
**Objetivo:** Proyecto configurado y entidades base implementadas

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-001 | Configurar proyecto Maven | 4 | - |
| TASK-002 | Crear Symbol enum | 3 | TASK-001 |
| TASK-005 | Crear Bet class | 4 | TASK-001 |
| TASK-015 | Tests de Symbol | 2 | TASK-002 |
| TASK-018 | Tests de Bet | 2 | TASK-005 |

**Total horas:** 15
**Entregable:** Proyecto funcional con Symbol y Bet implementados

### Criterios de Aceptación
- [ ] Proyecto compila con Maven
- [ ] Symbol enum completo con 13 valores
- [ ] Bet class con validación
- [ ] Tests unitarios pasan

---

## Sprint 2: Carriles y Líneas

**Duración:** 1 semana
**Objetivo:** Reel y Payline implementados con tests

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-003 | Crear Reel class | 6 | TASK-002 |
| TASK-004 | Crear Payline class | 4 | TASK-002 |
| TASK-016 | Tests de Reel | 3 | TASK-003 |
| TASK-017 | Tests de Payline | 2 | TASK-004 |

**Total horas:** 15
**Entregable:** Reel y Payline funcionales con tests

### Criterios de Aceptación
- [ ] Reel gira correctamente (44 posiciones)
- [ ] Payline extrae símbolos de matriz
- [ ] Tests de cobertura > 90%

---

## Sprint 3: Cálculo de Premios

**Duración:** 1 semana
**Objetivo:** PrizeCalculator con paytable completa

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-006 | Crear Prize inner class | 3 | TASK-002 |
| TASK-007 | Crear SpinResult class | 5 | TASK-006 |
| TASK-010 | Crear PrizeCalculator class | 8 | TASK-002, TASK-004, TASK-005, TASK-006 |
| TASK-019 | Tests de PrizeCalculator | 6 | TASK-010 |

**Total horas:** 22
**Entregable:** PrizeCalculator con paytable completa y tests

### Criterios de Aceptación
- [ ] Paytable de 12 símbolos implementada
- [ ] Cálculo por líneas funciona
- [ ] Cálculo scatter funciona
- [ ] WILD manejado correctamente

---

## Sprint 4: Bonus Game

**Duración:** 1 semana
**Objetivo:** BonusGame y BonusManager implementados

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-009 | Crear BonusResult class | 4 | TASK-002 |
| TASK-008 | Crear BonusGame class | 8 | TASK-002, TASK-010 |
| TASK-011 | Crear BonusManager class | 6 | TASK-008, TASK-009 |
| TASK-020 | Tests de BonusGame | 4 | TASK-008 |

**Total horas:** 22
**Entregable:** BonusGame con máquina de estados funcional

### Criterios de Aceptación
- [ ] 4 estados implementados
- [ ] Transiciones válidas funcionan
- [ ] Re-trigger implementado
- [ ] Tests de cada transición pasan

---

## Sprint 5: Motor Principal

**Duración:** 1 semana
**Objetivo:** SlotMachine y GameService implementados

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-012 | Crear SlotMachine class | 8 | TASK-003, TASK-010, TASK-011 |
| TASK-013 | Crear GameService class | 6 | TASK-012, TASK-011 |
| TASK-021 | Tests de integración | 6 | TASK-012, TASK-013 |

**Total horas:** 20
**Entregable:** Motor de juego completo con orquestación

### Criterios de Aceptación
- [ ] SlotMachine coordina 5 carriles
- [ ] GameService gestiona créditos
- [ ] Flujos completos funcionan
- [ ] Tests de integración pasan

---

## Sprint 6: Interfaz de Consola

**Duración:** 1 semana
**Objetivo:** ConsoleUI funcional para probar el motor

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-014 | Crear ConsoleUI class | 8 | TASK-013 |

**Total horas:** 8
**Entregable:** Interfaz de consola completa

### Criterios de Aceptación
- [ ] Menú principal funcional
- [ ] Giros ejecutados desde consola
- [ ] Bonus manejado desde consola
- [ ] Errores manejados correctamente

---

## Sprint 7: Testing de Equilibrio

**Duración:** 1 semana
**Objetivo:** Análisis de probabilidades y RTP

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-022 | Crear simulador de giros | 6 | TASK-012 |
| TASK-023 | Calcular RTP teórico | 4 | TASK-010 |
| TASK-024 | Analizar volatilidad | 4 | TASK-022 |

**Total horas:** 14
**Entregable:** Análisis de equilibrio completo

### Criterios de Aceptación
- [ ] RTP teórico calculado
- [ ] RTP real medido
- [ ] Volatilidad analizada
- [ ] Reporte generado

---

## Sprint 8: Configuración JavaFX

**Duración:** 1 semana
**Objetivo:** JavaFX configurado y controlador principal

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-025 | Configurar JavaFX en proyecto | 4 | TASK-001 |
| TASK-029 | Crear AnimationManager | 6 | TASK-025 |
| TASK-026 | Crear MainController | 8 | TASK-025, TASK-013 |

**Total horas:** 18
**Entregable:** JavaFX configurado con controlador principal

### Criterios de Aceptación
- [ ] JavaFX SDK configurado
- [ ] Proyecto compila con JavaFX
- [ ] MainController funcional
- [ ] Navegación básica implementada

---

## Sprint 9: Vistas JavaFX

**Duración:** 1 semana
**Objetivo:** ReelView y BonusView implementados

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-027 | Crear ReelView | 8 | TASK-026 |
| TASK-028 | Crear BonusView | 8 | TASK-026 |

**Total horas:** 16
**Entregable:** Vistas principales de JavaFX

### Criterios de Aceptación
- [ ] Carriles visibles con animación
- [ ] Bonus view funcional
- [ ] Integración con motor

---

## Sprint 10: Funcionalidades Avanzadas

**Duración:** 1 semana
**Objetivo:** Sonidos, persistencia y animaciones complejas

### Tareas del Sprint

| ID | Tarea | Horas | Dependencias |
|----|-------|-------|--------------|
| TASK-030 | Implementar sonidos | 6 | TASK-026 |
| TASK-031 | Implementar persistencia | 8 | TASK-013 |
| TASK-032 | Crear animaciones complejas | 8 | TASK-029 |

**Total horas:** 22
**Entregable:** Producto completo con todas las funcionalidades

### Criterios de Aceptación
- [ ] Sonidos implementados
- [ ] Persistencia funcional
- [ ] Animaciones complejas

---

## Resumen de Sprints

| Sprint | Nombre | Horas | Entregable |
|--------|--------|-------|------------|
| 1 | Infraestructura y Dominio Base | 15 | Proyecto + Symbol + Bet |
| 2 | Carriles y Líneas | 15 | Reel + Payline |
| 3 | Cálculo de Premios | 22 | PrizeCalculator |
| 4 | Bonus Game | 22 | BonusGame + BonusManager |
| 5 | Motor Principal | 20 | SlotMachine + GameService |
| 6 | Interfaz de Consola | 8 | ConsoleUI |
| 7 | Testing de Equilibrio | 14 | Análisis RTP |
| 8 | Configuración JavaFX | 18 | JavaFX + MainController |
| 9 | Vistas JavaFX | 16 | ReelView + BonusView |
| 10 | Funcionalidades Avanzadas | 22 | Sonidos + Persistencia |
| **Total** | | **172** | |

---

## Dependencias entre Sprints

```
Sprint 1 (Infraestructura)
    ↓
Sprint 2 (Carriles)
    ↓
Sprint 3 (Premios)
    ↓
Sprint 4 (Bonus)
    ↓
Sprint 5 (Motor)
    ↓
Sprint 6 (Consola) ──→ Sprint 7 (Testing)
    ↓
Sprint 8 (JavaFX Config)
    ↓
Sprint 9 (Vistas)
    ↓
Sprint 10 (Avanzadas)
```

---

## Riesgos por Sprint

| Sprint | Riesgo Principal | Mitigación |
|--------|------------------|------------|
| 1 | Configuración incorrecta | Seguir documentación Maven |
| 2 | Cálculo de posiciones | Tests exhaustivos |
| 3 | Paytable incompleta | Verificar con documento oficial |
| 4 | Estados del bonus | Máquina de estados explícita |
| 5 | Integración de componentes | Tests de integración |
| 6 | Manejo de errores | Manejo robusto de excepciones |
| 7 | Precisión de RTP | Simulaciones a gran escala |
| 8 | Configuración JavaFX | Seguir guía oficial |
| 9 | Animaciones complejas | Prototipado previo |
| 10 | Integración final | Testing completo |

---

## Criterios de Aceptación Global

### Producto
- [ ] Motor de juego funcional en consola
- [ ] Interfaz gráfica funcional
- [ ] Todos los requisitos cumplidos
- [ ] Testing de equilibrio completado

### Calidad
- [ ] Cobertura de tests > 80%
- [ ] Sin errores críticos
- [ ] Rendimiento aceptable
- [ ] Código mantenible

### Documentación
- [ ] Código documentado
- [ ] README actualizado
- [ ] Guía de uso
- [ ] Reporte de testing

---

**Estado:** ✅ SPRINT PLAN COMPLETO - LISTO PARA INICIAR DESARROLLO
