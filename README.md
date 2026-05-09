# Spring AI Multiagente - Triaje de Incidencias Transversales

Proyecto de referencia en Java/Spring AI para triage automático de tickets de soporte que llegan desde varios canales.

El flujo ejecuta tres agentes especializados:

- `normalizador_ticket`
- `clasificador_ticket`
- `priorizador_enrutador_ticket`
- `manager` (orquestador)

## Requisitos

- Java 17+
- Maven 3.9+
- Ollama instalado y corriendo localmente
- Modelo disponible en Ollama, por ejemplo:

```bash
ollama pull mistral
```

## Ejecutar en modo CLI

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="portal|Usuarios no pueden autenticarse; errores 502 y timeout desde 08:10"
```

Para modo CLI, activa `triage.workflow.cli-enabled=true` (el `run.bat` ya lo configura).

## API REST

- `POST /triage`: crea un triaje nuevo.
- `GET /triage/{id}`: consulta un triaje.
- `GET /triage/pending`: cola de revision humana.
- `POST /triage/{id}/reviewed`: marca un caso como revisado.
- `GET /triage/metrics`: metricas operativas (auto-route, retrabajo, false routing, duplicados).

Ejemplo de request para `POST /triage`:

```json
{
  "ticketId": "INC-1001",
  "channel": "portal",
  "subject": "Error de login",
  "description": "Usuarios no pueden autenticarse; errores 502 y timeout desde 08:10"
}
```

## Estructura principal

- `com.soporte.triage`: API (`TriageController`), servicio de triaje y modelo de resultados.
- `com.soporte.triage.agents`: un agente por fase (normalizador, clasificador, priorizador).
- `com.soporte.triage.workflow.TriageWorkflowRunner`: modo CLI (requiere `triage.workflow.cli-enabled=true`).
- `com.soporte.triage.state`: estado compartido entre agentes (incluye salida bruta por fase).
- `com.soporte.triage.rules.TriageRoutingRules`: prioridad y enrutado deterministas (fallback).
- Tests de regresion de reglas: `src/test/resources/triage-eval/routing-dataset.json`.

## Notas

- El flujo produce:
  1. Ticket normalizado en formato común de soporte.
  2. Clasificación por dominio técnico, urgencia, impacto y tipo de problema.
  3. Priorización operativa y enrutado automático al equipo correcto.
- Cada fase devuelve `confidence` (0-1). Si cae por debajo de umbral, el caso pasa a `PENDING_REVIEW`.
- Se aplica idempotencia (`ticketId + hash(description)`) para evitar doble procesamiento.
- Reintentos con backoff exponencial y degradación controlada.
- La salida se guarda en `resultados_agente_triaxe_incidencias.md`.
