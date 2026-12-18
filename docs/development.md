# Desarrollo local — Discograph

Guía para levantar y verificar el proyecto en local. La visión funcional está
en el [README](../README.md), el modelo en [domain-model.md](domain-model.md) y
el contrato HTTP en [api-contract.md](api-contract.md).

## Requisitos

| Herramienta    | Versión probada                             |
| -------------- | ------------------------------------------- |
| JDK            | 25 (el proyecto compila con `--release 21`) |
| Maven          | wrapper incluido (`mvnw` / `mvnw.cmd`)      |
| Node.js        | 24.21                                       |
| npm            | 11.19                                       |
| Docker Desktop | 29 con Compose v5                           |

## Estructura del repositorio

```text
Discograph/
├── backend/                                API Spring Boot (monolito modular)
│   └── src/main/resources/db/migration/    Migraciones Flyway
├── frontend/                               Aplicación Angular (standalone + signals)
│   └── src/app/
│       ├── core/                           Servicios base (ping)
│       ├── features/                       artists, albums, labels, releases, genres, collections
│       └── shared/                         Helpers compartidos (api-error)
├── docs/                                   Modelo, contrato, desarrollo y seed
├── docker-compose.yml                      PostgreSQL de desarrollo
└── README.md
```

## Arranque rápido

**Terminal 1 — base de datos**

```cmd
docker compose up -d
docker compose ps
```

**Terminal 2 — backend** (puerto 8080)

```cmd
cd backend
.\mvnw.cmd spring-boot:run
```

**Terminal 3 — frontend** (puerto 4200)

```cmd
cd frontend
npm install # solo la primera vez
npm start
```

## URLs

| Servicio     | URL                                   |
| ------------ | ------------------------------------- |
| Frontend     | http://localhost:4200                 |
| API          | http://localhost:8080/api             |
| Health       | http://localhost:8080/actuator/health |
| Swagger UI   | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs     |
| PostgreSQL   | localhost:5432 (BD discograph)        |

El dev server de Angular reenvía `/api` al backend mediante `frontend/proxy.conf.json`; por eso no hace falta configurar CORS en desarrollo.

## Configuración

Valores por defecto en `backend/src/main/resources/application.yml`, sobrescribibles por variables de entorno:

| Variable    | Valor por defecto                           |
| ----------- | ------------------------------------------- |
| DB_URL      | jdbc:postgresql://localhost:5432/discograph |
| DB_USER     | discograph                                  |
| DB_PASSWORD | discograph                                  |
| SERVER_PORT | 8080                                        |

Las credenciales del compose son solo para desarrollo local.

## Base de datos

- El esquema lo gestiona Flyway; Hibernate está en ddl-auto: validate y nunca crea tablas.
- `V1__initial_schema.sql` ya está aplicada: no se modifica. Cualquier cambio de esquema se añade como `V2_descripcion.sql`, `V3__...`, etc.
- Consola SQL:

  > **_docker compose exec postgres psql -U discograph -d discograph_**

- Migraciones aplicadas:
  ```cmd
    docker compose exec postgres psql -U discograph -d discograph -c "select installed_rank, version, description, success from flyway_schema_history;"
    docker compose exec postgres psql -U discograph -d discograph -c "\dt"
  ```
- Para borrar los datos locales y empezar de cero:

  ```cmd
      docker compose down -v
  ```

### Datos de demostración

El repo incluye `docs/seed-dev-data.sql`. **Borra los datos actuales** y deja un
escenario pequeño y completo: 2 artistas (Pink Floyd, David Gilmour), 3 géneros
jerárquicos, 1 sello (Harvest), 2 álbumes con 5 pistas y créditos multiartista,
2 ediciones (VINYL/CD) y 1 colección (“Favoritos”) con un álbum.

Para cargarlo con Docker en marcha:

```cmd
    Get-Content -Raw docs/seed-dev-data.sql | docker compose exec -T postgres psql -U discograph -d discograph -v ON*ERROR_STOP=1
```

Comprobación rápida:

```cmd
  docker compose exec postgres psql -U discograph -d discograph -c "SELECT 'artists' t, count(_) FROM artist UNION ALL SELECT 'albums', count(_) FROM album UNION ALL SELECT 'tracks', count(_) FROM track UNION ALL SELECT 'releases', count(_) FROM release UNION ALL SELECT 'genres', count(_) FROM genre UNION ALL SELECT 'labels', count(_) FROM label UNION ALL SELECT 'collections', count(*) FROM collection UNION ALL SELECT 'collection*album', count(\*) FROM collection_album ORDER BY 1;"
```

**Resultado esperado:** artists=2, albums=2, tracks=5, releases=2, genres=3, labels=1, collections=1, collection_album=1.

> El seed es manual y no forma parte de Flyway: así las migraciones siguen
> siendo solo esquema y los datos de ejemplo no se mezclan con la BD real.

### Recorrido de uso recomendado

1. **Artistas:** /artists → abrir Pink Floyd → revisar su discografía.
2. **Álbumes:** /albums → filtrar por formato (Vinyl), sello (Harvest) o colección (Favoritos); abrir un álbum para ver pistas, ediciones y géneros.
3. **Géneros:** /genres → crear uno con padre; intentar duplicar “rock” para ver el error de conflicto.
4. **Sellos:** /labels → CRUD de sellos.
5. **Colecciones:** /collections → abrir “Favoritos”, añadir/quitar álbumes y reordenar con “Subir/Bajar”.
6. **Navegación:** en móvil, el botón “Menú” despliega los enlaces.

## Pruebas

### Backend

Usa Testcontainers: necesita Docker en marcha; no toca la BD de desarrollo:

```cmd
cd backend
.\mvnw.cmd test
```

Un solo test:

```cmd
.\mvnw.cmd test -Dtest=PingControllerIntegrationTest
```

### Frontend:

```cmd
cd frontend
npm test -- --watch=false
```

## Scripts de instalación de npm

`npm 11.19` bloquea los scripts **_postinstall/install_** de dependencias no revisadas. La **allowlist** vive en `frontend/package.json (allowScripts)` con versiones exactas, de modo que la instalación es reproducible en cualquier máquina.

Si añades una dependencia que necesite scripts:

```cmd
cd frontend
npm install-scripts ls
npm install-scripts approve <paquete>
npm rebuild
```

No uses `--dangerously-allow-all-scripts`. Si `ng new` falla con **EALLOWSCRIPTS**, genera el proyecto con `--skip-install` e instala a mano con `npm install`; el flag `--allow-scripts` no está permitido en instalaciones locales.

## Problemas comunes

| Síntoma                                                                 | Causa / solución                                                                                      |
| ----------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| El build falla con _Connection refused_ en tests Docker Desktop parado. | Arráncalo y repite.                                                                                   |
| Port 5432 is already allocated                                          | Otro PostgreSQL local. Cambia el mapeo en docker-compose.yml (por ejemplo 5433:5432) y ajusta DB_URL. |
| Port 8080 is already in use                                             | Arranca con `$env:SERVER_PORT="8081"` y actualiza el proxy de Angular.                                |
| `4200/api` devuelve 504                                                 | El backend está caído o `proxy.conf.json` no está en architect > serve > options.                     |
| `npm install` se queja de _EALLOWSCRIPTS_                               | Ver la sección de scripts de npm.                                                                     |
| El seed dice relation "..." does not exist                              | Flyway aún no ha aplicado V1: arranca el backend una vez antes de cargar el seed.                     |

## Convenciones de desarrollo

- Commits en formato Conventional Commits (feat:, fix:, docs:, test:…).
- Backend organizado por módulos (artist, album, track, release, genre, label, collection) con controller, service, repository, dto y model.
- DTOs separados de las entidades JPA; los controladores no acceden a repositorios de otros módulos.
- Migraciones Flyway inmutables una vez aplicadas.

## Despliegue / producción

Para levantar el stack completo (PostgreSQL + API + frontend servido por nginx),
consulta [deployment.md](deployment.md). El `docker-compose.yml` de desarrollo
solo levanta la base de datos.
