# Módulo 5 – Evaluación de Liderazgo Técnico y Gestión

## Contexto
Equipo de 8 desarrolladores con 40% deuda técnica, 10 incidentes críticos en el último mes, presión de entrega en 3 semanas, falta de estándares, code review inconsistente, y 2 juniors con brechas técnicas.

---

## 1. Mis 5 prioridades en las primeras 2 semanas

**Semana 1:**

1. **Estabilizar producción — triaje de incidentes críticos**
   Lo primero es parar el sangrado. Reviso los 10 incidentes del último mes para identificar patrones (¿son del mismo módulo? ¿misma causa raíz?). Priorizo los 3 más impactantes para resolución inmediata asignando a los seniors más familiarizados con esos componentes. El resto entra al backlog con prioridad alta.

2. **Diagnóstico real del equipo y el código**
   Hago 1:1 con cada desarrollador (30 min c/u) para entender bloqueos, frustraciones y propuestas. Simultáneamente reviso el código de los módulos críticos para validar la deuda técnica y entender el estado real vs. el reportado.

3. **Establecer proceso mínimo de code review**
   Defino una guía simple de 1 página con las reglas del code review: quién aprueba, cuánto tarda máximo, qué se revisa obligatoriamente. Cero burocracia inicial, solo el mínimo para que funcione. Los PRs sin revisión quedan bloqueados para merge.

**Semana 2:**

4. **Negociar alcance con el negocio para las 3 semanas**
   Con el diagnóstico en mano, me reúno con stakeholders para presentar la realidad: qué se puede entregar en 3 semanas con calidad aceptable vs. qué requeriría comprometer estabilidad. Propongo un MVP reducido o un cronograma ajustado con riesgos explícitos.

5. **Plan de mentoría para los juniors**
   Asigno un senior como mentor para cada junior. Definen juntos 2-3 objetivos técnicos concretos para el mes. Los juniors trabajan en tickets de complejidad media con revisión cercana, no en los críticos.

---

## 2. Organización del equipo

```
Equipo de 8:
├── Tech Lead (yo): coordinación, arquitectura, decisiones bloqueantes
├── Célula de Estabilidad (3 personas: 2 seniors + 1 mid)
│   └── Responsable: reducir incidentes, deuda técnica crítica
└── Célula de Producto (4 personas: 1 senior + 2 mid + 1 junior con mentor)
    └── Responsable: funcionalidad de negocio para entrega en 3 semanas
```

**Principios:**
- Sprints de 1 semana durante las primeras 4 semanas (feedback rápido)
- Daily standup de 15 min (no status meeting, sino bloqueos y dependencias)
- Retro quincenal: qué funcionó, qué no, qué cambiamos
- Rotación de la célula de estabilidad cada 2-3 sprints para distribuir conocimiento

---

## 3. Métricas para evaluar el desempeño del área

**Métricas de calidad:**
- **MTTR** (Mean Time to Recovery): tiempo promedio para resolver incidentes. Meta: reducir 50% en 2 meses
- **Defect Escape Rate**: bugs encontrados en producción vs. en QA
- **Code Coverage**: porcentaje de cobertura de tests unitarios en módulos críticos

**Métricas de entrega:**
- **Lead Time**: tiempo desde que una tarea entra al backlog hasta que llega a producción
- **Cycle Time**: tiempo desde que un desarrollador inicia el trabajo hasta el merge
- **Throughput**: número de stories/PRs completados por sprint

**Métricas de equipo:**
- **PR review time**: tiempo promedio desde apertura hasta primera revisión (meta: < 24h)
- **eNPS** (Employee Net Promoter Score): encuesta mensual anónima sobre satisfacción del equipo

---

## 4. Prácticas técnicas obligatorias

1. **Code Review con al menos 1 aprobador** antes de merge a `main`
2. **Tests unitarios** para toda lógica de negocio nueva (mínimo cobertura en la funcionalidad añadida)
3. **Conventional Commits**: mensajes de commit estandarizados (`feat:`, `fix:`, `chore:`, etc.)
4. **Feature branches** + Pull Requests: prohibido push directo a `main`/`develop`
5. **No deployar viernes después de las 3pm** sin guardia disponible
6. **README actualizado** en cada servicio con instrucciones de ejecución y variables de entorno

---

## 5. Gestión de la presión del negocio sin comprometer calidad

**Principio central:** Negociar alcance, no calidad. La calidad no es negociable porque los atajos hoy se convierten en los incidentes de mañana.

**Estrategia concreta:**

1. **Hacer visible el costo real de la deuda técnica**: presento a stakeholders los 10 incidentes del mes pasado en términos de impacto de negocio (horas caídas, SLAs incumplidos, costo de atención). Esto transforma la conversación de "por qué son lentos" a "qué necesitamos para ser más rápidos de forma sostenible".

2. **Proponer opciones, no bloqueos**: en lugar de decir "no podemos en 3 semanas", propongo:
   - Opción A: MVP con 70% de la funcionalidad lista en 3 semanas con calidad
   - Opción B: 100% de la funcionalidad en 5 semanas con calidad
   - Opción C: 100% en 3 semanas asumiendo X riesgos explícitos (deuda técnica adicional)

3. **Timeboxing de deuda técnica**: reservo el 20% de la capacidad del equipo para deuda técnica en cada sprint. No es tiempo negociable con el negocio, es el costo de mantener la velocidad sostenida.

4. **Celebrar las métricas correctas**: cambiar el KPI de "features entregadas" a "features entregadas sin incidentes críticos en 30 días". Esto alinea incentivos del equipo y del negocio.