# Contrato de API — Discograph (MVP)

Contrato de referencia para el backend. La implementación genera además OpenAPI
con springdoc en `/v3/api-docs` y `/swagger-ui.html`; si hay discrepancia entre
este documento y el código, gana el código y este archivo se corrige.

## Convenciones

- Prefijo `/api`. JSON en **camelCase**.
- IDs numéricos (`long`).
- Fechas y timestamps en ISO-8601: `YYYY-MM-DD` para fechas, UTC para instantes.
- Enums en **MAYÚSCULAS** (`ALBUM`, `VINYL`, `PRIMARY`…). Ver el anexo.
- Peticiones y respuestas usan DTOs; nunca se exponen entidades JPA.
- `Content-Type: application/json`.
- Los `PATCH` no se usan en el MVP: `PUT` reemplaza el recurso completo.

### Paginación

Todos los listados paginados aceptan:

| Parámetro | Por defecto | Límites |
|-----------|-------------|---------|
| `page` | `0` | `>= 0` |
| `size` | `20` | `1..100` |
| `sort` | propio de cada recurso | campo, dirección (`asc`/`desc`); se puede repetir |

Respuesta estándar:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0
}
```

La ordenación solo acepta campos de una lista blanca (ver cada recurso). Un
campo desconocido devuelve `400`.

### Errores

Formato RFC 7807 (`ProblemDetail`) ampliado con `errors` para validaciones:

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "Uno o más campos no son válidos",
  "instance": "/api/albums",
  "errors": [
    { "field": "title", "message": "must not be blank" },
    { "field": "tracks[0].trackNumber", "message": "must be greater than or equal to 1" }
  ]
}
```

| Código | Uso |
|--------|-----|
| `400` | Validación de entrada, parámetros o `sort` inválidos |
| `404` | Recurso inexistente |
| `409` | Conflicto de unicidad o borrado bloqueado por dependencias |

---

## Artistas

### `GET /api/artists`

Filtros: `search` (nombre o `sortName`, `ILIKE`), `artistType`.
Ordenación permitida: `name`, `sortName`, `beginDate`.
Devuelve `PageResponse<ArtistSummary>`.

### `GET /api/artists/{id}`

```json
{
  "id": 1,
  "name": "Pink Floyd",
  "sortName": "Pink Floyd",
  "artistType": "GROUP",
  "beginDate": "1965-01-01",
  "endDate": null,
  "countryCode": "GB",
  "biography": "Banda británica de rock progresivo.",
  "imageUrl": "https://example.com/pink-floyd.jpg",
  "externalIds": { "musicbrainz": "83d91898-7763-47d7-b03b-b92132375c47" }
}
```

### `POST /api/artists` · `PUT /api/artists/{id}`

```json
{
  "name": "Pink Floyd",
  "sortName": "Pink Floyd",
  "artistType": "GROUP",
  "beginDate": "1965-01-01",
  "endDate": null,
  "countryCode": "GB",
  "biography": "Banda británica de rock progresivo.",
  "imageUrl": "https://example.com/pink-floyd.jpg",
  "externalIds": { "musicbrainz": "83d91898-7763-47d7-b03b-b92132375c47" }
}
```

- `name` obligatorio (máx. 255). El resto opcional.
- `POST` devuelve `201` con `Location: /api/artists/{id}`.
- `PUT` es reemplazo completo y devuelve `200`.

### `DELETE /api/artists/{id}`

- `204` si se elimina.
- `409` si participa en algún álbum o pista.

### `GET /api/artists/{id}/albums`

Discografía del artista, paginada. Orden por defecto: `originalReleaseDate,asc`.
Devuelve `PageResponse<AlbumSummary>`.

---

## Álbumes

### `GET /api/albums`

| Parámetro | Descripción |
|-----------|-------------|
| `search` | Título del álbum o nombre de artista (`ILIKE`) |
| `artistId` | Álbumes donde participa el artista |
| `genreId` | Álbumes del género |
| `releaseType` | Enum de tipo de lanzamiento |
| `yearFrom` / `yearTo` | Año de `originalReleaseDate` (inclusive) |
| `format` | Formato de alguna de sus ediciones |
| `labelId` | Sello de alguna de sus ediciones |
| `collectionId` | Álbumes incluidos en la colección |

Ordenación permitida: `title`, `originalReleaseDate`, `createdAt`, `updatedAt`.
Orden por defecto: `title,asc`.
Devuelve `PageResponse<AlbumSummary>`.

```json
{
  "content": [
    {
      "id": 10,
      "title": "The Dark Side of the Moon",
      "releaseType": "ALBUM",
      "originalReleaseDate": "1973-03-01",
      "coverImageUrl": "https://example.com/dsotm.jpg",
      "artists": [
        { "artistId": 1, "name": "Pink Floyd", "role": "PRIMARY", "displayOrder": 0 }
      ],
      "genres": [
        { "id": 3, "name": "Progressive Rock" }
      ]
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

### `GET /api/albums/{id}`

`AlbumDetail`: todos los campos de `AlbumSummary` más:

```json
{
  "description": "Octavo álbum de estudio de Pink Floyd.",
  "tracks": [
    {
      "id": 100,
      "title": "Speak to Me",
      "trackNumber": 1,
      "discNumber": 1,
      "durationSeconds": 90,
      "isrc": null,
      "artists": [
        { "artistId": 1, "name": "Pink Floyd", "role": "PRIMARY", "displayOrder": 0 }
      ]
    }
  ],
  "releases": [
    {
      "id": 40,
      "albumId": 10,
      "releaseDate": "1973-03-01",
      "countryCode": "GB",
      "format": "VINYL",
      "editionDescription": "Pressing original UK",
      "catalogNumber": "SHVL 804",
      "barcode": null,
      "label": { "id": 7, "name": "Harvest" },
      "mediaCount": 1,
      "notes": null,
      "externalReleaseId": null
    }
  ],
  "collections": [
    { "id": 5, "name": "Favoritos" }
  ],
  "createdAt": "2026-12-10T10:00:00Z",
  "updatedAt": "2026-12-10T10:00:00Z"
}
```

### `POST /api/albums` · `PUT /api/albums/{id}`

El álbum se escribe como **agregado**: artistas, géneros y pistas viajan en la
misma petición y se guardan en una única transacción.

```json
{
  "title": "The Dark Side of the Moon",
  "releaseType": "ALBUM",
  "originalReleaseDate": "1973-03-01",
  "description": "Octavo álbum de estudio de Pink Floyd.",
  "coverImageUrl": "https://example.com/dsotm.jpg",
  "artists": [
    { "artistId": 1, "role": "PRIMARY", "displayOrder": 0 }
  ],
  "genreIds": [3, 7],
  "tracks": [
    {
      "id": null,
      "title": "Speak to Me",
      "trackNumber": 1,
      "discNumber": 1,
      "durationSeconds": 90,
      "isrc": null,
      "artists": [
        { "artistId": 1, "role": "PRIMARY", "displayOrder": 0 }
      ]
    }
  ]
}
```

Reglas:

- `title` obligatorio (máx. 500); `releaseType` por defecto `ALBUM`.
- `genreIds` y `artists` pueden ir vacíos; las pistas también.
- Sin duplicados en `genreIds`; `artistId` debe existir.
- En pistas, `trackNumber >= 1`, `discNumber >= 1` y posición única por álbum.
- En `PUT`, las pistas con `id` existente se actualizan; sin `id` se crean; las
  que ya no aparecen se eliminan. Los IDs de artistas y géneros se reemplazan
  por completo.
- `POST` devuelve `201` y `Location`; `PUT` devuelve `200` con el detalle.

### `DELETE /api/albums/{id}`

`204`. Elimina en cascada pistas, ediciones, participaciones y presencia en
colecciones.

---

## Ediciones

### `GET /api/albums/{id}/releases`

Lista completa (sin paginar) de `ReleaseSummary`, ordenada por `releaseDate`.

### `POST /api/albums/{id}/releases`

```json
{
  "releaseDate": "1973-03-01",
  "countryCode": "GB",
  "format": "VINYL",
  "editionDescription": "Pressing original UK",
  "catalogNumber": "SHVL 804",
  "barcode": null,
  "labelId": 7,
  "mediaCount": 1,
  "notes": null,
  "externalReleaseId": null
}
```

- `format` obligatorio; `mediaCount >= 1`; el resto opcional.
- `labelId`, si viene, debe existir (`404` o `400`).
- Devuelve `201` + `Location: /api/releases/{id}`.

### `GET /api/releases/{id}` · `PUT /api/releases/{id}`

Mismo payload que la creación. `PUT` devuelve `200`.

### `DELETE /api/releases/{id}`

`204`.

---

## Sellos

### `GET /api/labels?search=&page=&size=&sort=name,asc`

Ordenación permitida: `name`.
Devuelve `PageResponse<LabelResponse>`.

### `POST /api/labels` · `GET/PUT/DELETE /api/labels/{id}`

```json
{
  "name": "Harvest Records",
  "countryCode": "GB",
  "website": "https://example.com",
  "description": "Sello británico."
}
```

- `name` obligatorio (máx. 255).
- `DELETE` devuelve `204` y deja las ediciones asociadas sin sello.

---

## Géneros

### `GET /api/genres?search=&page=&size=&sort=name,asc`

Ordenación permitida: `name`.

### `POST /api/genres` · `GET/PUT/DELETE /api/genres/{id}`

```json
{
  "name": "Progressive Rock",
  "description": "Rock progresivo.",
  "parentGenreId": null
}
```

- `name` obligatorio y único sin distinguir mayúsculas (máx. 120). Duplicado → `409`.
- `parentGenreId` debe existir y no puede ser el propio género.
- `DELETE` devuelve `204`, o `409` si el género está asociado a algún álbum.

---

## Colecciones

### `GET /api/collections?search=&page=&size=&sort=name,asc`

Ordenación permitida: `name`, `createdAt`, `updatedAt`.
Devuelve `PageResponse<CollectionSummary>`.

### `POST /api/collections` · `PUT /api/collections/{id}`

```json
{
  "name": "Favoritos",
  "description": "Discos que no me canso de escuchar.",
  "coverImageUrl": null
}
```

- `name` obligatorio (máx. 255).

### `GET /api/collections/{id}`

```json
{
  "id": 5,
  "name": "Favoritos",
  "description": "Discos que no me canso de escuchar.",
  "coverImageUrl": null,
  "createdAt": "2026-12-10T10:00:00Z",
  "updatedAt": "2026-12-10T10:00:00Z",
  "albums": [
    {
      "albumId": 10,
      "title": "The Dark Side of the Moon",
      "coverImageUrl": "https://example.com/dsotm.jpg",
      "position": 0,
      "addedAt": "2026-12-10T10:05:00Z",
      "notes": "Primera edición que compré."
    }
  ]
}
```

Los álbumes se devuelven completos ordenados por `position`. Es una lista
personal; si creciera demasiado, se movería a un subrecurso paginado.

### `POST /api/collections/{id}/albums`

```json
{ "albumId": 10, "notes": "Primera edición que compré." }
```

- `albumId` obligatorio y existente.
- Si el álbum ya está en la colección → `409`.
- Se añade al final (`position` = último + 1). Devuelve `201`.

### `PUT /api/collections/{id}/albums/{albumId}`

```json
{ "position": 3, "notes": "Edición remasterizada." }
```

Actualiza notas y posición. Devuelve `200`.

### `PUT /api/collections/{id}/albums/order`

Reordenación completa:

```json
{ "albumIds": [10, 4, 22] }
```

Debe contener exactamente los álbumes de la colección; en caso contrario `400`.
Devuelve `204`.

### `DELETE /api/collections/{id}/albums/{albumId}`

`204`.

### `DELETE /api/collections/{id}`

`204`. Elimina los vínculos, no los álbumes.

---

## Estadísticas

### `GET /api/stats/summary`

Alimenta el dashboard:

```json
{
  "albums": 120,
  "artists": 48,
  "releases": 75,
  "collections": 6,
  "labels": 31,
  "genres": 14
}
```

Los "últimos álbumes añadidos" se obtienen con
`GET /api/albums?sort=createdAt,desc&size=5`.

---

## Anexo: enums

| Enum | Valores |
|------|---------|
| `ArtistType` | `PERSON`, `GROUP`, `ORCHESTRA`, `OTHER` |
| `ReleaseType` | `ALBUM`, `EP`, `SINGLE`, `COMPILATION`, `LIVE`, `SOUNDTRACK`, `OTHER` |
| `ParticipationRole` | `PRIMARY`, `FEATURED`, `COMPOSER`, `CONDUCTOR`, `ORCHESTRA`, `REMIXER`, `OTHER` |
| `ReleaseFormat` | `VINYL`, `CD`, `CASSETTE`, `DIGITAL`, `OTHER` |

## Anexo: límites de longitud

| Campo | Máximo |
|-------|--------|
| `artist.name`, `artist.sortName`, `label.name`, `collection.name` | 255 |
| `album.title`, `track.title` | 500 |
| `genre.name` | 120 |
| `release.editionDescription` | 500 |
| `release.catalogNumber` | 100 |
| `release.barcode` | 64 |
| `track.isrc` | 12 |
| `countryCode` | 2 (ISO 3166-1 alfa-2) |
