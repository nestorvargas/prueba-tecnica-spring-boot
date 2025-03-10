# Módulo 4 – Git y GitHub: Manejo de Versiones

## Escenario

Estoy en `feature/new-login` y necesito incorporar un commit específico de `main` (fix de seguridad) sin traer todos los cambios de `main`.

## Solución: `git cherry-pick`

```bash
# 1. Identificar el hash del commit específico en main
git log main --oneline

# Ejemplo de output:
# a3f8c12 fix: patch vulnerabilidad XSS en auth middleware
# 9b2e451 feat: nuevo módulo de reportes
# 7c1d890 refactor: reorganizar estructura de carpetas

# 2. Estando en mi rama feature, aplicar solo ese commit
git checkout feature/new-login
git cherry-pick a3f8c12
```

## Por qué cherry-pick y no otras opciones

| Opción | ¿Aplica? | Razón |
|--------|----------|-------|
| `git cherry-pick <hash>` | ✅ Ideal | Aplica exactamente un commit sin traer el resto del historial de `main` |
| `git merge main` | ❌ No | Traería TODOS los cambios de `main`, no solo el fix de seguridad |
| `git rebase main` | ❌ No | Rebasaría toda la rama sobre `main`, incluyendo todos sus commits |
| `git pull origin main` | ❌ No | Equivale a un merge, mismo problema que `git merge` |

## Manejo de conflictos durante el cherry-pick

```bash
# Si hay conflicto, git lo indica:
# CONFLICT (content): Merge conflict in src/auth/middleware.js

# Resolver conflictos manualmente, luego:
git add src/auth/middleware.js
git cherry-pick --continue

# Si se quiere abortar:
git cherry-pick --abort
```

## Consideración adicional

Si el fix de seguridad depende de otros commits de `main` para funcionar correctamente, se deben aplicar esos commits previos también con cherry-pick en el orden correcto:

```bash
git cherry-pick <hash-dependencia>
git cherry-pick a3f8c12
```

## Por qué cherry-pick es la herramienta correcta aquí

`cherry-pick` fue diseñado exactamente para este caso de uso: tomar **un cambio específico** de otra rama y aplicarlo en la rama actual, manteniendo el historial limpio y sin afectar el resto del trabajo en curso. Es la estrategia estándar para backporting de fixes críticos en equipos que trabajan con múltiples ramas activas en paralelo.