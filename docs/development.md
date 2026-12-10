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
├── backend/            API Spring Boot
│   └── src/main/resources/db/migration/   Migraciones Flyway
├── frontend/           Aplicación Angular
├── docs/               Modelo, contrato y guía de desarrollo
├── docker-compose.yml  PostgreSQL de desarrollo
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

## Convenciones de desarrollo

- Commits en formato Conventional Commits (feat:, fix:, docs:, test:…).
- Backend organizado por módulos (artist, album, track, release, genre, label, collection) con controller, service, repository, dto y model.
- DTOs separados de las entidades JPA; los controladores no acceden a repositorios de otros módulos.
- Migraciones Flyway inmutables una vez aplicadas.
