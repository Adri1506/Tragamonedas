# Scope Document - Slot Machine V2

## Visión General

Slot Machine V2 es una tragamonedas de 5 carriles desarrollada bajo una arquitectura desacoplada de la interfaz gráfica. La lógica del juego debe funcionar completamente en consola antes de implementar JavaFX.

---

## Alcance del MVP (Fase 1)

### Incluido en MVP

#### 1. Motor de Juego Base
- Sistema de 5 carriles con 44 posiciones cada uno
- Área visible de 3x5 (3 filas, 5 columnas)
- Sistema de giro independiente por carril
- Cálculo de posición final: `offsetFinal = movimientos % 44`

#### 2. Sistema de Apuestas
- Apuesta base: 10 créditos
- Doblado de apuesta hasta 5 veces (10, 20, 40, 80, 160, 320)
- Selección de líneas activas: 1, 2 o 3
- Costo total: Apuesta por línea × Líneas activas

#### 3. Sistema de Símbolos
- 12 símbolos normales (1-12)
- 1 símbolo especial (WILD)
- Distribución oficial por carril (44 posiciones)

#### 4. Líneas de Juego
- 3 líneas predefinidas (superior, central, inferior)
- Validación de combinaciones por línea

#### 5. Paytable
- Multiplicadores oficiales por símbolo
- Cálculo de premios: Premio = Apuesta × Multiplicador

#### 6. WILD
- Comodín que reemplaza cualquier símbolo normal
- Activación de Bonus Game con 3+ WILD visibles

#### 7. Bonus Game
- Activación con 3+ WILD en matriz visible
- Selección de símbolo bonus mediante marco luminoso
- 10 Free Spins iniciales
- Mecánica scatter (símbolo bonus combina en cualquier posición)
- WILD no cuenta como símbolo bonus
- Re-Trigger: +10 Free Spins

#### 8. Interfaz de Consola
- Visualización de matriz 3x5
- Menú de opciones (apuesta, líneas, girar)
- Feedback de resultados
- Manejo de créditos

---

### Excluido del MVP (Fase 2-4)

#### Fase 2: Pruebas de Equilibrio
- Análisis de probabilidades
- Ajuste de distribución de símbolos
- Verificación de RTP (Return to Player)

#### Fase 3: JavaFX
- Interfaz gráfica completa
- Animaciones de carriles
- Efectos visuales
- Diseño responsivo

#### Fase 4: Funcionalidades Avanzadas
- Animaciones complejas
- Efectos de sonido
- Persistencia de datos
- Historial de giros
- Estadísticas de jugador

---

## Límites del Alcance

### Límites Técnicos
- **NO** se implementará persistencia en MVP
- **NO** se implementarán animaciones en MVP
- **NO** se implementará sonido en MVP
- **NO** se implementará multiplexor en MVP

### Límites de Negocio
- **NO** se implementará sistema de bonificaciones externas
- **NO** se implementará sistema de jackpots
- **NO** se implementará modo multi-jugador
- **NO** se implementará sistema de torneos

### Límites de Usuario
- **NO** habrá autenticación de usuario
- **NO** habrá perfiles de jugador
- **NO** habrá sistema de logros

---

## Supuestos Explícitos

### Supuestos Técnicos
1. **Java 17+ LTS** como versión mínima
2. **JavaFX 17+** para interfaz gráfica
3. **Maven o Gradle** como sistema de build
4. **JUnit 5 + Mockito** para testing

### Supuestos de Negocio
1. **Distribución idéntica** en todos los carriles
2. **Sin límite máximo** de créditos (tipo long)
3. **Bloqueo de apuestas** que excedan saldo
4. **Velocidad del marco** en bonus: 100ms por posición

### Supuestos de Usuario
1. **Usuario único** jugando localmente
2. **Sin persistencia** entre sesiones (Fase 1-3)
3. **Interfaz de consola** como forma principal de interacción

---

## Criterios de Aceptación del MVP

### Motor de Juego
- [ ] 5 carriles implementados con 44 posiciones cada uno
- [ ] Área visible de 3x5 funcionando correctamente
- [ ] Giros independientes por carril
- [ ] Cálculo de posición final correcto

### Sistema de Apuestas
- [ ] Apuesta base de 10 créditos
- [ ] Doblado de apuesta funcionando
- [ ] Selección de líneas activas
- [ ] Cálculo de costo total correcto

### Símbolos y Distribución
- [ ] 13 símbolos implementados (12 normales + WILD)
- [ ] Distribución oficial respetada
- [ ] Probabilidades correctas

### Líneas y Premios
- [ ] 3 líneas predefinidas
- [ ] Cálculo de premios según paytable
- [ ] WILD funcionando como comodín

### Bonus Game
- [ ] Activación con 3+ WILD
- [ ] Selección de símbolo bonus
- [ ] 10 Free Spins funcionando
- [ ] Mecánica scatter funcionando
- [ ] Re-Trigger funcionando

### Interfaz de Consola
- [ ] Visualización de matriz clara
- [ ] Menú de opciones funcional
- [ ] Feedback de resultados
- [ ] Manejo de créditos

---

## Riesgos del Alcance

### Riesgo 1: Complejidad del Bonus
- **Descripción**: El bonus tiene múltiples reglas que pueden generar bugs
- **Impacto**: Alto
- **Mitigación**: Implementar y probar cada componente por separado

### Riesgo 2: Cálculo de Premios
- **Descripción**: Multiplicadores variables por símbolo y cantidad
- **Impacto**: Alto
- **Mitigación**: Tabla de lookup explícita, no fórmulas

### Riesgo 3: Estado del Bonus
- **Descripción**: Múltiples estados (inactivo, selección, free spins, re-trigger)
- **Impacto**: Alto
- **Mitigación**: Máquina de estados explícita

### Riesgo 4: Rendimiento
- **Descripción**: Cálculos de probabilidad pueden ser costosos
- **Impacto**: Medio
- **Mitigación**: Precálculo de distribuciones, caching

---

## Métricas de Éxito

### Métricas Técnicas
- **Cobertura de tests**: > 80%
- **Tiempo de ejecución**: < 100ms por giro
- **Complejidad ciclomática**: < 10 por método

### Métricas de Negocio
- **RTP teórico**: ~95-96%
- **Volatilidad**: Media-Alta
- **Frecuencia de bonus**: ~1 en 150-200 giros

### Métricas de Usuario
- **Usabilidad de consola**: Claro y fácil de usar
- **Feedback**: Inmediato y comprensible
- **Errores**: Mensajes claros y acciones correctivas

---

## Timeline Estimada

### Fase 1: Motor en Consola
- **Duración**: 2-3 semanas
- **Entregables**: Motor completo funcionando en consola

### Fase 2: Pruebas de Equilibrio
- **Duración**: 1 semana
- **Entregables**: Análisis de probabilidades y ajustes

### Fase 3: JavaFX
- **Duración**: 3-4 semanas
- **Entregables**: Interfaz gráfica completa

### Fase 4: Funcionalidades Avanzadas
- **Duración**: 2-3 semanas
- **Entregables**: Animaciones, sonidos, persistencia

---

## Decisiones Pendientes

1. **Sistema de build**: Maven o Gradle
2. **Configuración**: JSON o YAML
3. **Logging**: Log4j o SLF4J
4. **Serialización**: Jackson o Gson

---

## Aprobación

Este documento de alcance está listo para revisión y aprobación por parte del stakeholder.

**Próximos pasos**:
1. Aprobar alcance del MVP
2. Definir sistema de build
3. Iniciar diseño de arquitectura
4. Comenzar implementación de Fase 1
