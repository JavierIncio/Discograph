# Modelo de dominio — Discograph (MVP)

Este documento fija el modelo de datos de la primera versión y justifica las decisiones que afectan al esquema. El esquema físico vive en `backend/src/main/resources/db/migration/V1__initial_schema.sql`.

## Decisiones de alcance

| #   | Decisión                                                 | Alternativa descartada      | Motivo                                                                                                                                 |
| --- | -------------------------------------------------------- | --------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | **Álbum y edición separados** (`album` / `release`)      | Unificar obra y publicación | Evita duplicar el álbum por cada reedición y permite comparar formatos.                                                                |
| 2   | **Las pistas pertenecen al álbum** (`track.album_id`)    | Pistas por edición          | Mantiene una tracklist canónica y simplifica formularios. Limitación aceptada: las reediciones no pueden tener bonus tracks distintos. |
| 3   | **Sin `primary_artist_id`**                              | Campo redundante en `album` | El artista principal se deriva de `album_artist` (`role = PRIMARY`, ordenado por `display_order`). Una sola fuente de verdad.          |
| 4   | **Sin `OwnedRelease`** en el MVP                         | Inventario físico           | El foco es el catálogo personal, no el inventario de vinilos. Se añadirá en una fase posterior si interesa.                            |
| 5   | **Un usuario, sin autenticación**                        | Login multiusuario          | El README lo pospone; añadirlo después implica `user_id` en `collection` y filtros de propiedad.                                       |
| 6   | **Sellos muchos-a-uno por edición** (`release.label_id`) | Tabla puente edición–sello  | Suficiente para el MVP; las copublicaciones se resolverán ampliando el modelo.                                                         |
| 7   | **Enums como `VARCHAR` + `CHECK`**                       | Tipos `ENUM` de PostgreSQL  | Añadir valores es una migración de datos simple y el esquema se lee mejor.                                                             |
| 8   | **IDs `bigint` identity**                                | UUID                        | Sencillo, legible y suficiente para una aplicación monousuario.                                                                        |
| 9   | **Borrado del álbum en cascada**                         | Borrado lógico              | Un álbum sin pistas, artistas ni ediciones no tiene valor. Las referencias a artistas, sellos y géneros se protegen con `RESTRICT`.    |

## Diagrama entidad-relación

```mermaid
erDiagram
    ARTIST ||--o{ ALBUM_ARTIST : participa
    ALBUM ||--o{ ALBUM_ARTIST : acredita
    ALBUM ||--o{ TRACK : contiene
    TRACK ||--o{ TRACK_ARTIST : acredita
    ARTIST ||--o{ TRACK_ARTIST : participa
    ALBUM ||--o{ RELEASE : publica
    LABEL ||--o{ RELEASE : edita
    ALBUM ||--o{ ALBUM_GENRE : clasifica
    GENRE ||--o{ ALBUM_GENRE : agrupa
    GENRE ||--o{ GENRE : jerarquia
    COLLECTION ||--o{ COLLECTION_ALBUM : agrupa
    ALBUM ||--o{ COLLECTION_ALBUM : aparece

    ARTIST {
        bigint id PK
        varchar name
        varchar sort_name
        varchar artist_type
        date begin_date
        date end_date
        char country_code
        text biography
        text image_url
        jsonb external_ids
    }
    ALBUM {
        bigint id PK
        varchar title
        varchar release_type
        date original_release_date
        text description
        text cover_image_url
    }
    ALBUM_ARTIST {
        bigint album_id PK, FK
        bigint artist_id PK, FK
        varchar role PK
        int display_order
    }
    TRACK {
        bigint id PK
        bigint album_id FK
        varchar title
        int track_number
        int disc_number
        int duration_seconds
        varchar isrc
    }
    TRACK_ARTIST {
        bigint track_id PK, FK
        bigint artist_id PK, FK
        varchar role PK
        int display_order
    }
    RELEASE {
        bigint id PK
        bigint album_id FK
        date release_date
        char country_code
        varchar format
        varchar edition_description
        varchar catalog_number
        varchar barcode
        bigint label_id FK
        int media_count
        text notes
        varchar external_release_id
    }
    LABEL {
        bigint id PK
        varchar name
        char country_code
        text website
        text description
    }
    GENRE {
        bigint id PK
        varchar name
        text description
        bigint parent_genre_id FK
    }
    ALBUM_GENRE {
        bigint album_id PK, FK
        bigint genre_id PK, FK
    }
    COLLECTION {
        bigint id PK
        varchar name
        text description
        text cover_image_url
    }
    COLLECTION_ALBUM {
        bigint collection_id PK, FK
        bigint album_id PK, FK
        timestamptz added_at
        int position
        text notes
    }
```

## Entidades y reglas

### artist

- `name` obligatorio; `sort_name` opcional para ordenar ("Beatles, The").
- `artist_type`: `PERSON`, `GROUP`, `ORCHESTRA`, `OTHER`.
- `country_code` es ISO 3166-1 alfa-2.
- `external_ids` es un objeto JSON (por ejemplo `{"musicbrainz": "..."}`) para
  integraciones futuras sin migrar el esquema.
- Un artista no se puede borrar mientras participe en álbumes o pistas
  (`ON DELETE RESTRICT`). Primero se eliminan sus participaciones.

### album

- `title` obligatorio; el resto de campos puede quedar vacío.
- `release_type`: `ALBUM`, `EP`, `SINGLE`, `COMPILATION`, `LIVE`, `SOUNDTRACK`, `OTHER`.
- No guarda artista principal: se obtiene de `album_artist`.
- Borrar un álbum elimina en cascada sus pistas, participaciones, géneros y
  presencia en colecciones.

### album_artist

- Clave primaria compuesta `(album_id, artist_id, role)`: un artista puede
  aparecer varias veces con roles distintos, pero no repetir el mismo rol.
- `role`: `PRIMARY`, `FEATURED`, `COMPOSER`, `CONDUCTOR`, `ORCHESTRA`,
  `REMIXER`, `OTHER`. Solo un `PRIMARY` con `display_order = 0` es el principal,
  aunque el modelo tolera varios principales para colaboraciones.

### track

- `track_number` obligatorio y `>= 1`; `disc_number` por defecto `1`.
- Restricción única `(album_id, disc_number, track_number)`: no puede haber dos
  pistas en la misma posición.
- `duration_seconds` opcional y positivo.
- `isrc` opcional (12 caracteres).
- Borrar el álbum elimina sus pistas en cascada.

### track_artist

- Misma semántica de roles que `album_artist`, aplicada a créditos de pista.

### release

- `format`: `VINYL`, `CD`, `CASSETTE`, `DIGITAL`, `OTHER`.
- `media_count >= 1`, por defecto `1`.
- `label_id` opcional. Si se borra un sello, las ediciones quedan sin sello
  (`ON DELETE SET NULL`); nunca se borran ediciones en cascada.
- `catalog_number` y `barcode` son texto libre: no se validan formatos porque
  varían por sello y país.

### label

- `name` no es único: dos sellos de países distintos pueden compartir nombre.
- Se ordena y busca por `lower(name)`.

### genre

- `name` único sin distinguir mayúsculas (índice único sobre `lower(name)`).
- `parent_genre_id` opcional y autorreferente; hoy solo se usa para mostrar
  jerarquías, sin lógica de herencia.
- No se puede borrar un género en uso (`RESTRICT`).

### album_genre

- Relación muchos-a-muchos con clave primaria `(album_id, genre_id)`.

### collection

- Agrupación personal; puede tener tantas como el usuario quiera.
- Borrar una colección elimina sus vínculos, no los álbumes.

### collection_album

- Clave primaria `(collection_id, album_id)`: un álbum aparece una sola vez por
  colección.
- `position` define el orden manual; `notes` es texto libre por inclusión.
- Borrar un álbum elimina su presencia en colecciones (`CASCADE`).

## Reglas de eliminación

| Operación        | Efecto                                                                               |
| ---------------- | ------------------------------------------------------------------------------------ |
| Borrar álbum     | Cascada sobre `track`, `album_artist`, `album_genre`, `collection_album`, `release`. |
| Borrar artista   | `RESTRICT` si tiene participaciones; hay que desasociarlo antes.                     |
| Borrar pista     | Cascada sobre `track_artist`.                                                        |
| Borrar sello     | `SET NULL` en `release.label_id`.                                                    |
| Borrar género    | `RESTRICT` si está asociado a algún álbum.                                           |
| Borrar colección | Cascada sobre `collection_album`.                                                    |

## Búsqueda y rendimiento

- Búsqueda textual con `ILIKE` sobre `lower(title)` / `lower(name)`, apoyada por
  índices funcionales. No se necesita motor externo.
- Todas las claves foráneas están indexadas para que los filtros por artista,
  género, sello y colección no hagan recorridos secuenciales.
- Los listados se paginan en servidor; por defecto 20 elementos, máximo 100.

## Evolución prevista (fuera del MVP)

- **`OwnedRelease`** para inventario físico.
- **`Recording`** independiente de la pista, para reutilizar grabaciones entre
  ediciones.
- **Tracklist por edición** (`track_listing` o `track.release_id`) si las
  reediciones con bonus tracks pasan a ser importantes.
- **Sellos múltiples por edición** mediante `release_label`.
- **Autenticación**: `user_id` en `collection` y filtros por propietario.
- **Créditos detallados** (productores, ingenieros) más allá de `track_artist`.
