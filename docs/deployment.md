# Despliegue con Docker Compose

Describe el arranque "de producción" local:PostgreSQL + API Spring Boot +
frontend Angular servido por nginx. El `docker-compose.yml` de la raíz es solo
para desarrollo (únicamente PostgreSQL).

## Archivos

| Archivo                   | Función                                           |
| ------------------------- | ------------------------------------------------- |
| `docker-compose.prod.yml` | Orquesta los tres servicios                       |
| `backend/Dockerfile`      | Build multi-stage con Maven 3.10.2 / JRE 21       |
| `frontend/Dockerfile`     | Build multi-stage con Node 24 / nginx 1.29        |
| `frontend/nginx.conf`     | Proxy `/api` + fallback SPA (`try_files`)         |
| `.dockerignore`           | Excluye `node_modules`, `target`, cachés y `.git` |

## Variables de entorno

| Variable      | Valor por defecto | Nota                                  |
| ------------- | ----------------- | ------------------------------------- |
| `DB_PASSWORD` | (obligatoria)     | Define también la clave de PostgreSQL |
| `DB_USER`     | `discograph`      | Usuario de la BD                      |
| `DB_NAME`     | `discograph`      | Nombre de la BD                       |
| `WEB_PORT`    | `8081`            | Puerto host que sirve la web          |

En PowerShell:

```powershell
  $env:DB_PASSWORD='cambia-este-valor'
  $env:WEB_PORT='8081'
```

## Arranque

```cmd
  cd D:\_REPOSITORIOS\Discograph
  docker compose -f docker-compose.prod.yml build
  docker compose -f docker-compose.prod.yml up -d
  docker compose -f docker-compose.prod.yml ps
```

## URLs:

- **Web:** http://localhost:8081
- **API a través de nginx:** http://localhost:8081/api/ping
- **Swagger UI:** http://localhost:8081/swagger-ui.html

El backend no publica puerto en el host: solo es accesible desde la red
interna del compose y a través del proxy `/api` de nginx.

Healthcheck:

```cmd
  docker compose -f docker-compose.prod.yml exec backend curl -fsS http://localhost:8080/actuator/health
```

## Datos de demostración (opcional)

El seed manual no forma parte de Flyway, así que una BD nueva arranca vacía.
Para cargar el escenario de ejemplo:

```cmd
Get-Content -Raw docs/seed-dev-data.sql |
docker compose -f docker-compose.prod.yml exec -T postgres psql -U discograph -d discograph -v ON_ERROR_STOP=1
```

## Verificación rápida

```cmd
  curl.exe -s http://localhost:8081/api/ping
  curl.exe -s -o NUL -w "%{http_code}`n" http://localhost:8081/albums
  docker compose -f docker-compose.prod.yml logs -f backend
```

Esperado: `{"status":"OK",...}` en `/api/ping`, `200` en `/albums` (fallback SPA)
y logs sin errores de Flyway/Hibernate.

## Apagado y limpieza

```cmd
  docker compose -f docker-compose.prod.yml down # conserva datos
  docker compose -f docker-compose.prod.yml down -v # borra el volumen
```

## Problemas comunes

| Síntoma                           | Causa / solución                                                       |
| --------------------------------- | ---------------------------------------------------------------------- |
| Compose dice `Defina DB_PASSWORD` | Variable no exportada en la misma terminal.                            |
| `web` devuelve 502 en `/api`      | Backend aún arrancando; espera al healthcheck o revisa `logs backend`. |
| `EALLOWSCRIPTS` durante `npm ci`  | Revisa `allowScripts` en `frontend/package.json`.                      |
| El puerto 8081 está ocupado       | Cambia `$env:WEB_PORT` antes de `up`.                                  |
| Flyway falla al arrancar          | El volumen tiene una BD anterior; usa `down -v` para empezar limpio.   |

```

```
