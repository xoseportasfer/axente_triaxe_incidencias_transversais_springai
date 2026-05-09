$body = @{
  ticketId = "INC-2026-RHSSO-JWT-033"
  channel = "chat"
  subject = "API rechaza JWT emitido por RHSSO (signature invalid)"
  description = "El backend Spring Security valida Bearer JWT del realm 'corp-prod' en RHSSO 7.6. ..."
} | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/triage" -ContentType "application/json; charset=utf-8" -Body $body


triageId              : 2f759851-3a34-4206-a4d1-a318d72cd8a2
ticketId              : INC-2026-RHSSO-JWT-033
idempotencyKey        : INC-2026-RHSSO-JWT-033:79bf54289791293a4abb6d443944e630f96085629080cd8508d382a40
                        7bfc3d5
status                : AUTO_ROUTED
reviewReason          :
createdAt             : 2026-05-09T14:06:08.4482014+02:00
canalOrigen           : chat
ticketOriginal        : Asunto: API rechaza JWT emitido por RHSSO (signature invalid)
                        Descripcion: El backend Spring Security valida Bearer JWT del realm 'corp-prod'  
                        en RHSSO 7.6. ...
ticketNormalizado     : API de autenticaciÃ³n JWT emitido por RHSSO no es vÃ¡lido (firma invÃ¡lida).     
dominioTecnico        : autenticacion
                        URGENCIA: alta
                        IMPACTO: alto
                        TIPO_PROBLEMA: incidente
                        EQUIPOS_SUGERIDOS:
                        - RHSSO 7.6
                        CONFIANZA_DECISION: 1.0 (El problema es claro y no requiere mÃ¡s informaciÃ³n)   
urgencia              : alta
                        IMPACTO: alto
                        TIPO_PROBLEMA: incidente
                        CONFIANZA_DECISION: 1.0 (El problema es claro y no requiere mÃ¡s informaciÃ³n)   
impacto               : alto
                        TIPO_PROBLEMA: incidente
                        EQUIPOS_SUGERIDOS:
                        - RHSSO 7.6
                        CONFIANZA_DECISION: 1.0 (El problema es claro y no requiere mÃ¡s informaciÃ³n)   
tipoProblema          : incidente
                        EQUIPOS_SUGERIDOS:
                        - RHSSO 7.6
                        CONFIANZA_DECISION: 1.0 (El problema es claro y no requiere mÃ¡s informaciÃ³n)   
prioridadOperativa    : P4
equipoDestino         : <RHSSO 7.6>
contextoTecnicoMinimo : - Invalid signature in JWT token
sintomasClave         : {Invalid signature in JWT token}
equiposSugeridos      : {RHSSO 7.6, CONFIANZA_DECISION: 1.0 (El problema es claro y no requiere mÃ¡s     
                        informaciÃ³n)}
confidenceByPhase     : @{normalizador_ticket=0,7; clasificador_ticket=0,65;
                        priorizador_enrutador_ticket=0,7}
durationMsByPhase     : @{normalizador_ticket=35799; clasificador_ticket=30924;
                        priorizador_enrutador_ticket=47440}