# Arquitectura - Slot Machine V2

## Visión General del Sistema

Slot Machine V2 es una tragamonedas de 5 carriles con arquitectura desacoplada de la interfaz gráfica. El sistema está diseñado para funcionar completamente en consola antes de implementar JavaFX, siguiendo principios SOLID y Clean Architecture.

### Propósito del Proyecto
- Implementar un motor de juego de tragamonedas completo y funcional
- Mantener separación clara entre lógica de negocio y presentación
- Permitir testing exhaustivo en cada capa
- Facilitar futuras extensiones (JavaFX, sonidos, persistencia)

### Características Principales
- 5 carriles × 44 posiciones cada uno
- Área visible de 3×5 (3 filas × 5 columnas)
- Sistema de apuestas con 6 niveles (10-320 créditos)
- 3 líneas de juego predefinidas
- Bonus Game con mecánica scatter y re-trigger
- 12 símbolos normales + 1 símbolo WILD

---

## Estilo Arquitectónico

### Arquitectura Seleccionada: **Layered Architecture + Clean Architecture Principles**

**Justificación:**
1. **Separación clara de responsabilidades**: Cada capa tiene un propósito único
2. **Independencia de frameworks**: La lógica de negocio no depende de JavaFX ni de la UI de consola
3. **Testeabilidad**: Cada capa puede ser probada de forma aislada
4. **Escalabilidad**: Fácil de extender con nuevas interfaces (JavaFX, web, etc.)
5. **Simplicidad**: Usa patrones probados sin complejidad innecesaria

**Razón de Simplicidad:**
- No se requiere microservicios para un juego monolítico
- No se necesita CQRS ni Event Sourcing para este dominio
- La complejidad está en la lógica de negocio, no en la infraestructura
- El sistema debe ser mantenible por un equipo pequeño

---

## Capas del Sistema

### 1. Capa de Dominio (Model)
**Responsabilidad:** Entidades y reglas de negocio puras
**Dependencias:** Ninguna externa
**Componentes:**
- Symbol: Representa un símbolo del juego
- Reel: Carril con sus 44 posiciones
- Payline: Línea de juego predefinida
- Bet: Estado de apuesta actual
- SpinResult: Resultado de un giro
- BonusGame: Estado del bonus game
- BonusResult: Resultado de una tirada de bonus

### 2. Capa de Servicios (Service)
**Responsabilidad:** Lógica de orquestación y casos de uso
**Dependencias:** Solo capa de Dominio
**Componentes:**
- SlotMachine: Coordinador principal del juego
- PrizeCalculator: Cálculo de premios según paytable
- BonusManager: Gestión del estado del bonus
- GameService: Orquestación de flujos de juego

### 3. Capa de Presentación (Console/JavaFX)
**Responsabilidad:** Interacción con el usuario
**Dependencias:** Solo capa de Servicios
**Componentes:**
- ConsoleUI: Interfaz de línea de comandos (Fase 1)
- JavaFX Components: Interfaz gráfica (Fase 3)

### 4. Capa de Infraestructura (Future)
**Responsabilidad:** Servicios externos y persistencia
**Dependencias:** Solo capa de Dominio
**Componentes:**
- Persistence: Persistencia de datos (Fase 4)
- Logging: Sistema de logging (Fase 2)
- Configuration: Configuración externa (Fase 4)

---

## Diagrama de Arquitectura

```mermaid
graph TB
    subgraph "Presentación"
        ConsoleUI[Console UI]
        JavaFX[JavaFX UI]
    end
    
    subgraph "Servicios"
        SlotMachine[SlotMachine]
        PrizeCalculator[PrizeCalculator]
        BonusManager[BonusManager]
        GameService[GameService]
    end
    
    subgraph "Dominio"
        Symbol[Symbol]
        Reel[Reel]
        Payline[Payline]
        Bet[Bet]
        SpinResult[SpinResult]
        BonusGame[BonusGame]
        BonusResult[BonusResult]
    end
    
    subgraph "Infraestructura"
        Persistence[Persistence]
        Logging[Logging]
        Configuration[Configuration]
    end
    
    ConsoleUI --> SlotMachine
    JavaFX --> SlotMachine
    SlotMachine --> PrizeCalculator
    SlotMachine --> BonusManager
    SlotMachine --> GameService
    PrizeCalculator --> Symbol
    BonusManager --> BonusGame
    GameService --> SpinResult
    Persistence --> Dominio
    Logging --> Dominio
    Configuration --> Dominio
```

---

## Flujo de Datos

### Flujo de Solicitud (Request Flow)
```
Usuario → ConsoleUI/JavaFX → GameService → SlotMachine → PrizeCalculator/BonusManager → Dominio
```

### Flujo de Respuesta (Response Flow)
```
Dominio → PrizeCalculator/BonusManager → SlotMachine → GameService → ConsoleUI/JavaFX → Usuario
```

### Flujo de Persistencia (Persistence Flow)
```
Dominio → Persistence → Database/Files
```

---

## Estrategia de Integración

### Integración con Servicios Externos
- **Persistencia (Fase 4):** Archivos JSON para configuración y estado
- **Logging (Fase 2):** SLF4J + Logback para trazabilidad
- **Configuración (Fase 4):** Archivos JSON externos

### Patrones de Interacción API
- **Patrón Façade:** SlotMachine expone una interfaz simple para operaciones complejas
- **Patrón Strategy:** PrizeCalculator usa estrategias diferentes para líneas vs scatter
- **Patrón State:** BonusManager maneja estados del bonus game

### Puntos de Integración de Autenticación
- No requerido para MVP (usuario único local)

### Patrones de Mensajería
- No requerido para MVP (comunicación síncrona)

---

## Reglas de Dependencias

### Dependencias Permitidas
- Capa de Dominio: Sin dependencias externas
- Capa de Servicios: Solo depende de Dominio
- Capa de Presentación: Solo depende de Servicios
- Capa de Infraestructura: Solo depende de Dominio

### Dependencias Prohibidas
- Dominio no debe depender de Presentación
- Dominio no debe depender de Infraestructura
- Presentación no debe contener lógica de negocio
- No deben existir dependencias circulares

### Reglas de Dirección
- Todas las dependencias apuntan hacia el dominio (inward dependency rule)
- Las capas externas dependen de capas internas
- Nunca al revés

---

## Riesgos Arquitectónicos

### Riesgos de Acoplamiento
1. **Riesgo:** Presentación acoplada a lógica de negocio
   - **Mitigación:** Interfaces claras entre capas, inyección de dependencias

2. **Riesgo:** Servicios acoplados entre sí
   - **Mitigación:** Cada servicio tiene responsabilidad única, comunicación a través de dominio

### Riesgos de Dependencias
1. **Riesgo:** Dependencias circulares entre módulos
   - **Mitigación:** Regla estricta de dirección de dependencias

2. **Riesgo:** Acoplamiento a frameworks específicos
   - **Mitigación:** Abstracciones en capa de dominio

### Riesgos de Mantenimiento
1. **Riesgo:** Código difícil de mantener y extender
   - **Mitigación:** Principios SOLID, tests exhaustivos, documentación

2. **Riesgo:** Complejidad creciente sin control
   - **Mitigación:** Revisión periódica de arquitectura, refactorización continua

### Riesgos de Escalabilidad
1. **Riesgo:** Rendimiento insuficiente para cálculos complejos
   - **Mitigación:** Precálculo de distribuciones, caching, profiling

2. **Riesgo:** Dificultad para agregar nuevas funcionalidades
   - **Mitigación:** Diseño modular, interfaces estables

---

## Consideraciones de Escalabilidad

### Crecimiento Esperado
- **Fase 1:** Motor en consola (MVP)
- **Fase 2:** Pruebas de equilibrio y ajustes
- **Fase 3:** Interfaz gráfica JavaFX
- **Fase 4:** Animaciones, sonidos, persistencia

### Limitaciones Arquitectónicas
1. **Monolito:** Sistema diseñado como monolito, no como microservicios
2. **Sincrónico:** Comunicación síncrona entre capas
3. **Single-user:** Diseñado para usuario único local

### Riesgos de Escalabilidad
1. **Rendimiento:** Cálculos de probabilidad pueden ser costosos
   - **Mitigación:** Precálculo, caching, optimización de algoritmos

2. **Complejidad:** Bonus game con múltiples reglas
   - **Mitigación:** Máquina de estados explícita, tests exhaustivos

3. **Mantenimiento:** Código complejo difícil de mantener
   - **Mitigación:** Separación clara de responsabilidades, documentación

---

## Convenciones Arquitectónicas

### Naming
- **Paquetes:** com.tragamonedas.{capa}.{componente}
- **Clases:** PascalCase, nombres descriptivos
- **Métodos:** camelCase, verbos en inglés
- **Variables:** camelCase, nombres descriptivos

### Estructura
- **Una clase por archivo**
- **Interfaces para componentes principales**
- **Builders para construcción de objetos complejos**
- **Enums para estados y constantes**

### Documentación
- **Javadoc** para clases y métodos públicos
- **Comentarios** para lógica compleja
- **README** para cada módulo

---

## Conclusión

La arquitectura seleccionada es la más simple que satisface los requisitos:
- **Suficiente** para manejar la complejidad del dominio
- **Simple** para ser mantenida por un equipo pequeño
- **Flexible** para permitir futuras extensiones
- **Testeable** en cada capa

La separación clara entre capas garantiza que:
- La lógica de negocio no depende de la presentación
- Cada componente puede ser probado de forma aislada
- Las futuras extensiones (JavaFX, persistencia) son fáciles de integrar
- El código es mantenible y extensible

**Estado:** ✅ ARQUITECTURA DISEÑADA - LISTO PARA IMPLEMENTACIÓN