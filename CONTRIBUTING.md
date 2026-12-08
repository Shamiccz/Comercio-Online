# Guía de contribución y estrategia de branching

## Modelos de ramificación considerados (IE1)

| Modelo | Idea central | Cuándo encaja |
|---|---|---|
| **Git Flow** | `main` (producción) + `develop` (integración) + ramas `feature/*`, `release/*`, `hotfix/*` | Entregas planificadas, varios ambientes, necesidad de corregir producción sin frenar el desarrollo |
| **GitHub Flow** | Solo `main` + ramas cortas con Pull Request; cada merge se despliega | Equipos pequeños con despliegue continuo directo |
| **Trunk-based** | Todos integran a una sola rama principal en cambios muy pequeños, apoyados en feature flags | Equipos maduros con pruebas automatizadas muy sólidas |

## Estrategia adoptada

Ramas permanentes: `main` y `develop`. Ramas temporales: `feature/*` y `hotfix/*`.

> **TODO (redactar el equipo, sin IA):** ¿por qué elegimos este esquema frente a GitHub Flow o Trunk-based?
> Esta justificación técnica la evalúan en IE2 y la deben poder defender oralmente.

## Ramas y su propósito (IE5)

| Rama | Se crea desde | Se integra a | Propósito |
|---|---|---|---|
| `main` | — | — | Código estable. Solo recibe cambios por Pull Request |
| `develop` | `main` | `main` (PR) | Integración continua. Cada push dispara el pipeline y publica la imagen |
| `feature/<descripcion>` | `develop` | `develop` (PR) | Una nueva funcionalidad o mejora. Ej: `feature/ci-docker-pipeline` |
| `hotfix/<descripcion>` | `main` | `main` y `develop` (PR) | Corrección urgente. Ej: `hotfix/remove-hardcoded-jwt-secret` |

## Convención de commits

Formato: `tipo(alcance): descripción en imperativo` y un cuerpo que explique el **qué, por qué y cómo**.

Tipos: `feat`, `fix`, `ci`, `docs`, `chore`, `test`, `refactor`.

Ejemplo:

```
ci(ms-producto): agregar Dockerfile multi-etapa

Se separa compilación, pruebas y runtime para que las pruebas unitarias
corran dentro del contenedor y la imagen final solo contenga el JRE.
Se usa usuario no root por seguridad.
```

## Reglas de Pull Request

- Todo cambio llega a `develop` o `main` mediante PR, nunca con push directo a `main`.
- El PR debe describir el cambio y enlazar la rama de origen.
- Requiere al menos 1 aprobación del otro integrante y el pipeline en verde.
- Se hace merge solo cuando se cumplen las dos condiciones anteriores.

## Cómo ejecutar el proyecto

```bash
cp .env.example .env      # y completar los valores
docker compose up --build
```

## Declaración de uso de IA

> **TODO:** declarar qué herramientas de IA se usaron y para qué (redacción, apoyo en configuración, etc.), según la pauta.
