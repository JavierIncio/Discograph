# AGENTS.md — Memoria de Discograph

Este archivo es la memoria de trabajo del proyecto. Se carga al inicio de cada
sesión para retomar el desarrollo sin perder contexto. **Mantenerlo breve:
detalles técnicos extensos van en `docs/`, no aquí.**

## Protocolo de trabajo (prioridad alta)

- **El usuario implementa; el agente guía.** No crear, editar ni borrar
  archivos del proyecto salvo que el usuario lo pida explícitamente.
- Guiar **paso a paso**: para cada paso dar rutas exactas, contenido completo de
  los archivos, comandos y un criterio de verificación.
- **Esperar la salida del usuario antes de continuar.** Un paso = una unidad
  verificable. Si falla, parar, diagnosticar y corregir antes de avanzar.
- **Verificar supuestos contra el repo** antes de escribir rutas, versiones o
  APIs (Spring Boot 4 reubicó paquetes; Angular 22 usa archivos `app.ts`).
- Responder en **español**. Código e identificadores en inglés.
- Commits en **Conventional Commits** (`feat:`, `fix:`, `docs:`, `test:`,
  `chore:`), mensaje en inglés.
- No delegar implementación a subagentes.
- Al cerrar una fase: marcar checkboxes del README, actualizar esta memoria
  (estado y próximo paso) y proponer commits lógicos.

Antes de retomar, comprobar: `git status`, `git log --oneline -5`, Docker en
marcha y tests verdes.

## Snapshot

- **Repositorio:** D:\_REPOSITORIOS\Discograph, rama main.
- **Producto:** archivo musical personal (no streaming ni red social). Monolito modular Spring Boot + Angular + PostgreSQL.
- **Último commit:** 8d457a9 feat(frontend): add genre CRUD pages.
  (Actualizar este hash al final de cada sesión.)
- **Estado Fase 2 (completa):** artistas y álbumes con CRUD + listado/búsqueda/paginación + formularios/detalle completos. Discografía de artista en detalle (GET /api/artists/{id}/albums) y roles multiartista en formulario de álbum.
- **Estado Fase 3 (base completa):** backend de label y elease con CRUD + validación + tests. Frontend: ediciones en detalle de álbum y CRUD de sellos en UI (/labels). Tests backend tras Fase 4.1: **51 verdes**.
- **Estado Fase 4 (en curso):** backend de géneros completo (GET/POST/PUT/DELETE, duplicado case-insensitive → 409, parentGenreId existente y no self, borrado → 409 si hay álbumes) + frontend CRUD de géneros (/genres). La clasificación de álbumes por género ya funciona en el formulario de álbum (selector plano).
- **Pendiente de Fase 4:** crear colecciones; añadir/retirar/ordenar álbumes en colecciones; filtros combinados (faltan ormat, labelId, collectionId en listado de álbums).
- **Próximo paso:** 1) commitear esta actualización (docs: track genre CRUD progress). 2) Backend de colecciones: modelo JPA Collection/CollectionAlbum, repositorio, DTOs, servicio y controlador (GET/POST /api/collections, GET/PUT/DELETE /api/collections/{id}, gestión de álbumes) + tests. Después frontend /collections.
- Árbol limpio tras el commit de memoria. Los checkboxes del roadmap están en README.md §11.
## Stack y versiones verificadas

| Pieza              | Versión / nota                                                                  |
| ------------------ | ------------------------------------------------------------------------------- |
| JDK                | 25 instalado; compila con `--release 21` (`java.version=21`)                    |
| Spring Boot        | **4.2.0** (start.spring.io)                                                     |
| Spring Web         | starter `spring-boot-starter-webmvc` (nombre de Boot 4, no `-web`)              |
| Flyway             | `spring-boot-starter-flyway` + `flyway-database-postgresql`                     |
| OpenAPI            | `springdoc-openapi-starter-webmvc-ui` **3.2.1** (línea para Boot 4)             |
| Testcontainers     | **2.0.5**, paquete nuevo `org.testcontainers.postgresql.PostgreSQLContainer`    |
| Angular            | 22.3.x, CLI 22.3.1                                                              |
| TypeScript / tests | TS 6.0.x, Vitest 5 + jsdom                                                      |
| Tailwind           | **v4**: `.postcssrc.json` con `@tailwindcss/postcss` + `@import "tailwindcss";` |
| Node / npm         | 24.21 / 11.19                                                                   |
| Docker             | Desktop 29, Compose v5                                                          |

### Gotchas de Spring Boot 4

- `AutoConfigureMockMvc` vive en
  `org.springframework.boot.webmvc.test.autoconfigure`.
- `ServiceConnection` sigue en
  `org.springframework.boot.testcontainers.service.connection`.
- Los starters de test son por tecnología
  (`spring-boot-starter-webmvc-test`, `-data-jpa-test`, etc.).
- `spring-boot-starter-test` ya incluye `json-path`, `jsonassert`, Mockito,
  AssertJ y Hamcrest; no añadirlos por separado.
- Boot 4.2 usa **Hibernate 7.4.15** y **Jackson 3** (`tools.jackson`). El mapeo
  nativo de `JSONB` es `@JdbcTypeCode(SqlTypes.JSON)` sobre
  `Map<String, String>`.
- Las columnas `CHAR(n)` (p. ej. `country_code`) necesitan
  `@JdbcTypeCode(SqlTypes.CHAR)`; un `String` sin anotar se valida como
  `VARCHAR` y `ddl-auto: validate` falla.
- El binder de Spring parte por comas los valores de `List<String>` **y**
  `String[]`: `?sort=name,asc` llega como `["name", "asc"]`. Para paginación
  usar el argumento `Pageable` (su resolver lee los parámetros en crudo; ya
  activo vía `DataWebAutoConfiguration`) y validar tamaño y lista blanca de
  `sort` en `PageRequests`.

### Gotcha de npm 11.19 (allowlist de scripts)

- npm bloquea `postinstall`/`install` de dependencias no aprobadas.
- La allowlist está en `frontend/package.json` → `allowScripts` con versiones
  exactas (`esbuild`, `@parcel/watcher`, `lmdb`, `msgpackr-extract`).
- Si una dependencia nueva necesita scripts:
  `npm install-scripts ls` → `npm install-scripts approve <pkg>` →
  `npm rebuild`.
- `--allow-scripts` falla en instalaciones de proyecto; `ng new` puede fallar
  con `EALLOWSCRIPTS` (usar `--skip-install` y luego `npm install`).
- Nunca usar `--dangerously-allow-all-scripts`.
- No tocar la configuración global `~/.npmrc`; el `package.json` del proyecto
  tiene prioridad.

### Gotcha Angular standalone

- Los pipes/directivas usados en plantilla deben importarse en `imports` del
  componente (`KeyValuePipe` para `| keyvalue`, `RouterLink` para enlaces, etc.).

## Arquitectura

### Backend (`backend/`)

```text
src/main/java/com/discograph/
├── DiscographApplication.java
├── artist/                model/, repository/, dto/, service/, controller/
├── shared/exception/      excepciones + GlobalExceptionHandler (RFC 7807)
├── shared/web/            PingController, PageResponse, PageRequests
└── shared/future: config/
src/main/resources/
├── application.yml
└── db/migration/V1__initial_schema.sql
```

Módulos: `artist` (backend completo) y, pendientes, `album`, `release`,
`track`, `label`, `genre`, `collection` (cada uno con `controller`, `service`,
`repository`, `dto`, `model`). Reglas: DTOs separados de entidades JPA; un
controlador **no** accede a repositorios de otro módulo; `ddl-auto: validate`,
`open-in-view: false`, timestamps UTC.

### Frontend (`frontend/`)

- Angular standalone + signals + Reactive Forms + Router.
- `src/app/core/api/ping.service.ts` es el primer servicio; `provideHttpClient()`
  en `app.config.ts`.
- Proxy de desarrollo en `proxy.conf.json` (`/api` → `localhost:8080`).
- Feature `artist`: `features/artists/` con `artist.model.ts`, `artist.service.ts`,
  `artists-page` (listado/búsqueda), `artist-form-page` (alta/edición) y
  `artist-detail-page` (detalle/borrado). Rutas: `/artists`, `/artists/new`,
  `/artists/:id`, `/artists/:id/edit`.
- Pendiente: `features/album`, `shared/ui`.

### Infraestructura

- `docker-compose.yml` solo PostgreSQL `postgres:17-alpine`, BD/usuario/clave
  `discograph`, volumen `discograph-pgdata`, healthcheck.
- Puertos: PostgreSQL 5432, backend 8080, frontend 4200.
- Config por entorno: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`.

## Modelo de datos (V1, 11 tablas)

Fuente de verdad: `docs/domain-model.md` y
`backend/src/main/resources/db/migration/V1__initial_schema.sql`.

Decisiones cerradas:

- `album` y `release` separados (obra vs edición concreta).
- Las pistas pertenecen al **álbum** (`track.album_id`); sin bonus tracks por
  edición en el MVP.
- **Sin `primary_artist_id`**: el artista principal se deriva de
  `album_artist (role=PRIMARY, display_order)`.
- **Sin `OwnedRelease`** ni inventario físico en el MVP.
- Un solo usuario, sin autenticación.
- `release.label_id` muchos-a-uno (un sello por edición en el MVP).
- Enums como `VARCHAR + CHECK`; IDs `bigint identity`.
- Únicos: `(album_id, artist_id, role)`, `(track_id, artist_id, role)`,
  `(album_id, disc_number, track_number)`, `(collection_id, album_id)`,
  `lower(genre.name)`.
- Borrado: álbum en cascada; artista/género `RESTRICT`; sello `SET NULL`;
  colección en cascada.
- `track_artist` y `album_genre` ya existen aunque la UI llegue en Fase 3/4.

## Contrato de API

Fuente de verdad: `docs/api-contract.md`.

- Base `/api`, JSON camelCase, IDs numéricos, enums en MAYÚSCULAS.
- Paginación: `page` (0), `size` (20, máx. 100), `sort` con lista blanca por
  recurso; respuesta `PageResponse<T>` propia.
- Errores RFC 7807 `ProblemDetail` + array `errors` para validaciones.
- Álbum se escribe como agregado (`artists`, `genreIds`, `tracks` en un único
  `POST/PUT` transaccional). En `PUT`, pistas con `id` se actualizan, sin `id`
  se crean y las ausentes se eliminan.
- Endpoint existente: `GET /api/ping` →
  `{ "status": "OK", "application": "discograph", "timestamp": "..." }`.
  **Ojo:** el literal es `"OK"` en mayúsculas y el test lo verifica. Si se
  cambia a `"ok"`, actualizar `PingControllerIntegrationTest`.
- Implementado: `GET/POST /api/artists` y `GET/PUT/DELETE /api/artists/{id}`
  (POST `201` + `Location`; `DELETE` `204`; `409` si hay participaciones).
  Pendiente `GET /api/artists/{id}/albums`.

## Estado de fases

- **Fase 0 — diseño: completa**, salvo `[ ] Diseñar wireframes` (pendiente;
  puede hacerse junto a la UI de Fase 2).
- **Fase 1 — base técnica: completa**:
  - Spring Boot 4 + Flyway aplicando `V1`; health `UP`.
  - Springdoc 3.2.1: `/v3/api-docs` y `/swagger-ui.html`.
  - Angular 22 + Tailwind 4 + proxy; `/api/ping` visible desde el navegador.
  - Tests: backend `2` (Testcontainers + MockMvc), frontend `2` (Vitest).
  - `docs/development.md` con arranque, BD, tests y troubleshooting.
- **Fase 2 — artistas y álbumes: en curso.**
  - `artist` completo: backend (CRUD, búsqueda, paginación, `sort` whitelist,
    RFC 7807) + frontend (listado, alta, detalle, edición, borrado). Tests
    backend 18. `GET /api/artists/{id}/albums` queda pendiente (requiere
    `album`).
  - Siguiente: backend `album` (agregado con `AlbumArtist`, `AlbumGenre`,
    `Track` + `TrackArtist`).
  - Luego: frontend `album`.
- Fases 3–6 sin empezar.

## Próximo paso acordado (Fase 2)

1. **Backend `album` — paso 3.1 (persistencia mínima)**:
   crear modelo JPA `Album` + `AlbumArtist` (+ `AlbumArtistId`), y
   `AlbumRepository`; test de integración que persista un álbum con un artista
   `PRIMARY` y verifique el roundtrip (y `ddl-auto: validate`).
   Criterio: `.\mvnw.cmd test` verde. Tras esto ampliar a `Track`/`AlbumGenre`
   y luego DTOs/servicio/controlador según `docs/api-contract.md`.
2. **Frontend `album`**: biblioteca con filtros, formulario por secciones y
   detalle.

Fuera del alcance hasta después del MVP: autenticación, `OwnedRelease`,
MusicBrainz, estadísticas, importación/exportación.

## Documentos de referencia

| Documento              | Contenido                                                  |
| ---------------------- | ---------------------------------------------------------- |
| `README.md`            | Visión, alcance, modelo conceptual, roadmap con checkboxes |
| `docs/domain-model.md` | Decisiones, ERD Mermaid, reglas y evolución                |
| `docs/api-contract.md` | Endpoints, payloads, enums y límites                       |
| `docs/development.md`  | Instalación, arranque, tests y problemas comunes           |

## Comandos habituales

```powershell
# Base de datos
docker compose up -d
docker compose down          # conserva datos
docker compose down -v       # borra datos
docker compose exec postgres psql -U discograph -d discograph

# Backend
cd backend
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package

# Frontend
cd frontend
npm start
npm test -- --watch=false
npm run build
```

## Notas de entorno

- Los archivos del repo están en **UTF-8**. En Windows PowerShell 5.1,
  `Get-Content` puede mostrar acentos corruptos (mojibake); es un problema de
  consola, no del archivo. Usar `Get-Content -Encoding UTF8` o el editor.
- Docker Desktop debe estar arrancado para tests de backend (Testcontainers) y
  para el compose.
- Credenciales locales de PostgreSQL (`discograph`/`discograph`) son solo para
  desarrollo.
- No modificar migraciones Flyway ya aplicadas; crear `V2__...` en adelante.

## Cómo actualizar esta memoria

Al final de cada sesión:

1. Actualizar **Snapshot** (hash del último commit) y **Estado de fases**.
2. Reescribir **Próximo paso acordado** con el paso inmediato y su criterio de
   verificación.
3. Añadir solo _gotchas_ nuevos que afecten a futuras sesiones; el resto va a
   `docs/`.
