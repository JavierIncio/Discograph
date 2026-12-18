# Discograph --- Archivo personal de música

![Catálogo de álbumes de Discograph](docs/screenshots/03-albumes-filtros.png)

## 1. Visión del proyecto

**Discograph** es una aplicación web para catalogar, organizar y explorar una colección musical personal. Permite registrar artistas, álbumes, ediciones, pistas y sellos discográficos, además de clasificar la colección y descubrir relaciones entre sus elementos.

No pretende ser un servicio de streaming ni una red social musical. Su objetivo es ofrecer un archivo propio, estructurado y consultable, tanto si el usuario colecciona vinilos y CD como si simplemente quiere documentar la música que escucha.

La idea diferencial es tratar la música como una colección de entidades relacionadas, no como una lista plana de álbumes favoritos.

### Objetivos

- Mantener un catálogo personal de álbumes y ediciones.
- Registrar artistas, colaboraciones, sellos, géneros y pistas.
- Distinguir una obra o álbum de sus distintas ediciones físicas o digitales.
- Organizar la colección mediante listas, etiquetas y estados.
- Consultar estadísticas y explorar relaciones.
- Facilitar la incorporación de discos mediante búsqueda externa, sin depender de ella para el funcionamiento básico.

### Fuera del alcance

Discograph no incluirá inicialmente:

- Reproducción o alojamiento de música.
- Streaming, recomendaciones algorítmicas o playlists colaborativas.
- Seguimiento de actividad de amigos.
- Marketplace de compraventa.
- Gestión avanzada de inventario o valoración económica de coleccionables.

---

## 2. Alcance funcional

El proyecto se puede desarrollar en dos niveles. El primero debe ser un producto completo y utilizable; el segundo añade profundidad y diferenciación.

### MVP

1.  Crear y gestionar artistas.
2.  Crear y gestionar álbumes.
3.  Registrar ediciones de álbumes.
4.  Añadir pistas a un álbum.
5.  Asociar artistas a álbumes y pistas con un rol.
6.  Clasificar álbumes por género.
7.  Gestionar sellos discográficos.
8.  Organizar la colección en listas personales.
9.  Buscar y filtrar el catálogo.
10. Consultar páginas de detalle de artistas, álbumes y ediciones.

### Después del MVP

- Integración con MusicBrainz para buscar y precargar metadatos.
- Importación y exportación de la colección.
- Estadísticas y gráficos.
- Historial de adquisiciones y préstamos.
- Valoración personal y reseñas.
- Comparación entre ediciones.
- Relaciones avanzadas entre artistas.
- Discografías y cronologías.
- Autenticación multiusuario, si el proyecto evoluciona más allá de un archivo personal.

---

## 3. Modelo conceptual

Una decisión importante es distinguir **álbum**, **edición** y **pista**.

- **Álbum:** representa la obra o lanzamiento conceptual, por ejemplo, _The Dark Side of the Moon_.
- **Edición:** representa una publicación concreta de ese álbum: vinilo de 1973, reedición en CD, edición remasterizada, etc.
- **Pista:** representa una grabación incluida en el listado de canciones de un álbum o edición.

Esta separación evita duplicar el álbum cada vez que se registra una edición diferente.

### Entidades principales

#### Artist

Representa un artista, grupo, compositor, intérprete u otra entidad musical.

Campos orientativos:

- `id`
- `name`
- `sortName`
- `artistType` --- persona, grupo, orquesta, otro
- `beginDate`
- `endDate`
- `countryCode`
- `biography`
- `imageUrl`
- `externalIds`

#### Album

Representa un álbum o lanzamiento musical.

Campos orientativos:

- `id`
- `title`
- `releaseType` --- album, EP, single, compilation, live, soundtrack, otro
- `originalReleaseDate`
- `description`
- `coverImageUrl`
- `primaryArtistId` (si se decide mantener un artista principal)
- `createdAt`
- `updatedAt`

La relación con artistas debe permitir colaboraciones y álbumes con varios participantes. Por ello, no conviene depender exclusivamente de `primaryArtistId`.

#### AlbumArtist

Entidad intermedia entre álbum y artista.

Campos:

- `albumId`
- `artistId`
- `role` --- primary, featured, composer, conductor, orchestra, remixer, other
- `displayOrder`

Permite que un álbum tenga varios artistas y que un artista participe con distintos roles.

#### Track

Representa una pista dentro del listado de un álbum.

Campos:

- `id`
- `albumId`
- `title`
- `trackNumber`
- `discNumber`
- `durationSeconds`
- `isrc` (opcional)

Para el MVP, las pistas pueden pertenecer directamente al álbum. Si en el futuro se necesita representar una misma grabación reutilizada en diferentes ediciones, se puede introducir una entidad `Recording` independiente.

#### TrackArtist

Relación entre pista y artista.

Campos:

- `trackId`
- `artistId`
- `role`
- `displayOrder`

Es útil para distinguir intérpretes invitados, compositores, productores o remezcladores.

#### Release

Representa una edición concreta del álbum.

Campos orientativos:

- `id`
- `albumId`
- `releaseDate`
- `countryCode`
- `format` --- vinyl, CD, cassette, digital, other
- `editionDescription`
- `catalogNumber`
- `barcode`
- `labelId`
- `mediaCount`
- `notes`
- `externalReleaseId`

Ejemplos de diferencias entre ediciones:

- País de publicación.
- Año o fecha de publicación.
- Formato físico o digital.
- Sello y número de catálogo.
- Remasterización o edición especial.
- Número de discos.

No es necesario registrar todos estos datos para cada edición. Muchos campos pueden ser opcionales.

#### Label

Representa un sello discográfico.

Campos:

- `id`
- `name`
- `countryCode`
- `website`
- `description`

Un sello puede publicar muchas ediciones. Una edición puede tener uno o varios sellos en casos de copublicación; para el MVP se puede empezar con una relación muchos-a-uno y ampliarla si aparece la necesidad.

#### Genre

Género o clasificación musical.

Campos:

- `id`
- `name`
- `description`
- `parentGenreId` (opcional, para jerarquías futuras)

La relación entre álbum y género es muchos a muchos. Evitaría imponer una taxonomía musical compleja en la primera versión: el usuario debería poder crear sus propios géneros o utilizar una lista inicial editable.

#### Collection

Lista o agrupación personal de álbumes.

Campos:

- `id`
- `name`
- `description`
- `coverImageUrl`
- `createdAt`
- `updatedAt`

Ejemplos: "Jazz para descubrir", "Discos favoritos", "Música electrónica", "Pendientes de escuchar".

#### CollectionAlbum

Entidad intermedia entre colección y álbum.

Campos:

- `collectionId`
- `albumId`
- `addedAt`
- `position`
- `notes`

Si se quiere permitir que un mismo álbum aparezca varias veces en una lista con notas distintas, habría que definir una regla explícita. Para el MVP, una sola aparición por colección es suficiente.

#### OwnedRelease

Representa una edición que el usuario posee físicamente o ha añadido a su colección personal.

Campos:

- `id`
- `releaseId`
- `ownershipStatus` --- owned, wanted, previously_owned
- `acquiredAt`
- `acquisitionPrice`
- `conditionMedia`
- `conditionSleeve`
- `notes`

Esta entidad permite distinguir "quiero escuchar este álbum" de "tengo esta edición". Si el MVP se plantea como catálogo musical sin inventario físico, puede posponerse y mantener únicamente las colecciones.

---

## 4. Relaciones del dominio

Relaciones principales:

- Un artista puede participar en muchos álbumes.
- Un álbum puede tener uno o varios artistas.
- Un álbum puede tener varias ediciones.
- Un álbum contiene varias pistas.
- Una pista puede tener varios artistas.
- Una edición pertenece a un álbum.
- Una edición puede estar publicada por uno o varios sellos.
- Un sello puede publicar muchas ediciones.
- Un álbum puede pertenecer a varios géneros.
- Una colección puede contener muchos álbumes.
- Un álbum puede estar en varias colecciones.
- El usuario puede poseer varias ediciones de un mismo álbum.

### Recomendación de modelado para el MVP

No es necesario implementar desde el principio todas las entidades descritas. Una primera versión razonable incluiría:

- `Artist`
- `Album`
- `AlbumArtist`
- `Track`
- `Release`
- `Label`
- `Genre`
- `AlbumGenre`
- `Collection`
- `CollectionAlbum`

`OwnedRelease`, relaciones complejas entre artistas y una entidad `Recording` pueden añadirse después.

---

## 5. Funcionalidades y flujos de usuario

### 5.1. Añadir un álbum

Flujo básico:

1.  El usuario abre el formulario de nuevo álbum.
2.  Introduce título, tipo de lanzamiento y fecha original.
3.  Selecciona o crea el artista.
4.  Añade géneros.
5.  Registra el listado de pistas.
6.  Guarda el álbum.
7.  Opcionalmente, registra una edición concreta.

El formulario debe permitir guardar un álbum con información incompleta. No debería ser obligatorio conocer todos los metadatos para empezar a catalogarlo.

### 5.2. Registrar una edición

Desde la página de un álbum:

1.  Seleccionar "Añadir edición".
2.  Elegir formato.
3.  Introducir fecha, país, sello y número de catálogo, si se conocen.
4.  Añadir notas sobre la edición.
5.  Guardar.

El detalle del álbum mostrará todas sus ediciones.

### 5.3. Explorar artistas

La página de un artista mostrará:

- Nombre e imagen.
- Biografía breve.
- Tipo de artista.
- País y fechas, si se conocen.
- Álbumes en los que participa.
- Discografía ordenable por fecha.
- Otros artistas relacionados mediante colaboraciones, en una fase posterior.

### 5.4. Organizar colecciones

El usuario puede crear colecciones, añadir o retirar álbumes, cambiar el orden y escribir notas.

Las colecciones no deben confundirse con los géneros:

- El género clasifica musicalmente un álbum.
- La colección responde a una agrupación personal y subjetiva.

### 5.5. Buscar y filtrar

Filtros recomendados:

- Artista.
- Género.
- Tipo de lanzamiento.
- Año o intervalo de años.
- Formato de edición.
- Sello discográfico.
- Colección.
- Estado de propiedad, si se implementa inventario.

La búsqueda inicial puede utilizar consultas de PostgreSQL sobre títulos y nombres. No se necesita un motor externo de búsqueda.

---

## 6. Pantallas propuestas

### 1. Dashboard

Resumen de la colección:

- Número de álbumes.
- Número de artistas.
- Número de ediciones.
- Últimos álbumes añadidos.
- Colecciones recientes.
- Accesos rápidos para añadir álbum o artista.

### 2. Biblioteca

Vista principal del catálogo:

- Cuadrícula de portadas o listado.
- Búsqueda.
- Filtros.
- Ordenación.
- Paginación.

### 3. Detalle de álbum

- Portada, título y artistas.
- Fecha y tipo de lanzamiento.
- Géneros.
- Listado de pistas.
- Ediciones disponibles.
- Colecciones en las que aparece.
- Acciones para editar o añadir una edición.

### 4. Formulario de álbum

Formulario dividido en secciones:

- Información general.
- Artistas y roles.
- Géneros.
- Pistas.
- Imagen.

### 5. Detalle de artista

- Información del artista.
- Discografía.
- Álbumes relacionados.
- Participaciones y colaboraciones.

### 6. Detalle de edición

- Formato.
- Fecha y país.
- Sello.
- Número de catálogo.
- Código de barras.
- Notas y estado de conservación, si se lleva inventario.

### 7. Colecciones

- Listado de colecciones.
- Crear y editar colección.
- Vista de una colección.
- Añadir, retirar y ordenar álbumes.

### 8. Gestión de géneros y sellos

Pantallas sencillas para consultar, crear, editar y eliminar elementos de clasificación.

---

## 7. API REST inicial

Una propuesta de endpoints para el MVP:

| Método   | Endpoint                                 | Descripción              |
| -------- | ---------------------------------------- | ------------------------ |
| `GET`    | `/api/albums`                            | Listar y filtrar álbumes |
| `POST`   | `/api/albums`                            | Crear álbum              |
| `GET`    | `/api/albums/{id}`                       | Consultar álbum          |
| `PUT`    | `/api/albums/{id}`                       | Actualizar álbum         |
| `DELETE` | `/api/albums/{id}`                       | Eliminar álbum           |
| `GET`    | `/api/artists`                           | Listar y buscar artistas |
| `POST`   | `/api/artists`                           | Crear artista            |
| `GET`    | `/api/artists/{id}`                      | Consultar artista        |
| `PUT`    | `/api/artists/{id}`                      | Actualizar artista       |
| `GET`    | `/api/albums/{id}/releases`              | Consultar ediciones      |
| `POST`   | `/api/albums/{id}/releases`              | Añadir edición           |
| `GET`    | `/api/releases/{id}`                     | Consultar edición        |
| `PUT`    | `/api/releases/{id}`                     | Actualizar edición       |
| `GET`    | `/api/genres`                            | Listar géneros           |
| `POST`   | `/api/genres`                            | Crear género             |
| `GET`    | `/api/labels`                            | Listar sellos            |
| `POST`   | `/api/labels`                            | Crear sello              |
| `GET`    | `/api/collections`                       | Listar colecciones       |
| `POST`   | `/api/collections`                       | Crear colección          |
| `GET`    | `/api/collections/{id}`                  | Consultar colección      |
| `POST`   | `/api/collections/{id}/albums`           | Añadir álbum             |
| `DELETE` | `/api/collections/{id}/albums/{albumId}` | Retirar álbum            |

Ejemplos de consultas:

```http
GET /api/albums?search=blue&page=0&size=20
GET /api/albums?artistId=42
GET /api/albums?genreId=3&releaseType=ALBUM
GET /api/albums?yearFrom=1960&yearTo=1979
GET /api/albums?format=VINYL
```

Conviene mantener los filtros como parámetros explícitos y documentarlos mediante OpenAPI.

---

## 8. Arquitectura y tecnologías

Para el alcance propuesto utilizaría un **monolito modular**. No hay una razón funcional para introducir microservicios, mensajería o infraestructura distribuida.

### Backend

- Java.
- Spring Boot.
- Spring Web.
- Spring Data JPA.
- Bean Validation.
- PostgreSQL.
- Flyway.
- Spring Boot Test y Testcontainers.

Organización orientativa:

```text
backend/
└── src/main/java/com/discograph/
    ├── album/
    │   ├── controller/
    │   ├── service/
    │   ├── repository/
    │   ├── dto/
    │   └── model/
    ├── artist/
    ├── release/
    ├── track/
    ├── label/
    ├── genre/
    ├── collection/
    └── shared/
        ├── config/
        └── exception/
```

Cada módulo mantiene sus responsabilidades. Las operaciones que involucren varios módulos deben coordinarse desde una capa de aplicación clara, evitando que los controladores accedan directamente a repositorios de otros módulos.

### Frontend

- Angular.
- TypeScript.
- Standalone Components.
- Signals.
- Reactive Forms.
- Angular Router.
- Tailwind CSS.

Componentes reutilizables posibles:

- `album-card`
- `artist-chip`
- `genre-badge`
- `track-list`
- `release-card`
- `collection-card`
- `search-filters`
- `cover-image`

### Infraestructura

- Docker Compose.
- Contenedor PostgreSQL.
- Volumen persistente para la base de datos.
- Backend y frontend ejecutables localmente o en contenedores.
- Almacenamiento local de portadas en desarrollo.

No hace falta Redis, RabbitMQ, Kafka ni Kubernetes.

---

## 9. Integración con MusicBrainz

MusicBrainz puede ser una integración interesante para una fase posterior. Su API permite consultar artistas, álbumes y lanzamientos, y puede reducir la introducción manual de metadatos.

Documentación: https://musicbrainz.org/doc/MusicBrainz_API

### Enfoque recomendado

La integración no debería convertir MusicBrainz en la fuente de verdad de la aplicación.

Flujo propuesto:

1.  El usuario busca un álbum por título o artista.
2.  El backend consulta MusicBrainz.
3.  La aplicación muestra resultados candidatos.
4.  El usuario selecciona el resultado correcto.
5.  El backend importa los metadatos disponibles.
6.  El usuario revisa y guarda la información.

Guardar los identificadores externos permite volver a consultar una referencia, pero los datos propios deben seguir siendo editables.

### Separación técnica

Definir una interfaz en el dominio o aplicación, por ejemplo:

```java
public interface MusicMetadataProvider {
    List<AlbumSearchResult> searchAlbums(String query);
    Optional<ExternalAlbumDetails> getAlbum(String externalId);
}
```

La implementación HTTP de MusicBrainz quedaría en infraestructura. De este modo, el resto de la aplicación no depende de la API externa y se pueden escribir pruebas usando un proveedor simulado.

Antes de implementar esta integración hay que revisar las condiciones de uso, límites de peticiones y política de identificación de clientes de MusicBrainz.

---

## 10. Testing y calidad

El objetivo no es acumular pruebas, sino cubrir las reglas de dominio y los flujos importantes.

### Pruebas unitarias

- Validar datos obligatorios de un álbum.
- Evitar pistas con números inválidos.
- Comprobar la asociación de artistas y roles.
- Evitar duplicados de álbum en una colección.
- Validar los datos de una edición.
- Comprobar las reglas de eliminación.

### Pruebas de integración

- Crear y consultar un álbum con artistas y pistas.
- Registrar varias ediciones de un mismo álbum.
- Filtrar álbumes por género y artista.
- Añadir y retirar álbumes de una colección.
- Comprobar paginación y ordenación.
- Verificar restricciones y migraciones con PostgreSQL real mediante Testcontainers.

### Calidad adicional

- Manejo uniforme de errores HTTP.
- Validación de entrada.
- DTOs separados de las entidades JPA.
- Paginación para listados.
- Documentación OpenAPI.
- Pruebas de componentes y servicios Angular.
- Diseño responsive y navegación por teclado.

---

## 11. Roadmap de desarrollo

### Fase 0 --- Análisis y diseño

- [x] Definir si el producto será un archivo musical general o un inventario de colección física.
- [x] Cerrar el alcance del MVP.
- [x] Diseñar el modelo entidad-relación.
- [x] Definir campos obligatorios y opcionales.
- [ ] Diseñar wireframes.
- [x] Especificar los primeros contratos API.

**Entregable:** especificación funcional, modelo de datos y diseño inicial.

### Fase 1 --- Base técnica

- [x] Crear proyectos Spring Boot y Angular.
- [x] Configurar PostgreSQL y Docker Compose.
- [x] Configurar Flyway.
- [x] Crear módulos y estructura inicial.
- [x] Preparar pruebas y documentación OpenAPI.

**Entregable:** aplicación ejecutable con persistencia configurada.

### Fase 2 --- Artistas y álbumes

- [x] CRUD de artistas.
- [x] CRUD de álbumes.
- [x] Relación muchos a muchos entre artistas y álbumes.
- [x] Gestión de roles.
- [x] Listado, búsqueda y paginación.
- [x] Formularios y páginas de detalle.

**Entregable:** catálogo básico de artistas y álbumes.

### Fase 3 --- Pistas, ediciones y sellos

- [x] Añadir pistas y ordenarlas.
- [x] Registrar ediciones.
- [x] Asociar sellos.
- [x] Mostrar ediciones en el detalle del álbum.
- [x] Validar relaciones y datos.
- [x] Gestión de sellos en UI (listado/CRUD dedicado).

**Entregable:** catálogo musical con información de lanzamientos.

### Fase 4 --- Géneros y colecciones

- [x] CRUD de géneros.
- [x] Clasificación de álbumes.
- [x] Crear colecciones.
- [x] Añadir, retirar y ordenar álbumes.
- [x] Filtros combinados.

**Entregable:** biblioteca personal organizada.

### Fase 5 --- Calidad y publicación

- [x] Completar pruebas unitarias y de integración.
- [x] Mejorar accesibilidad y responsive design.
- [x] Añadir datos de demostración.
- [ ] Documentar instalación y uso.
- [ ] Preparar Docker Compose de producción o despliegue.
- [ ] Publicar capturas y descripción del proyecto en el portfolio.

**Entregable:** MVP terminado y presentable.

### Fase 6 --- Mejoras opcionales

Elegir según el interés real:

- [ ] MusicBrainz.
- [ ] Importación y exportación CSV.
- [ ] Estadísticas.
- [ ] Inventario físico.
- [ ] Valoraciones y reseñas.
- [ ] Historial de adquisiciones.
- [ ] Relaciones entre artistas.
- [ ] Comparación de ediciones.

---

## 12. Riesgos y decisiones que conviene cerrar

### Álbum frente a edición

Es la decisión de modelado más importante. Si se mezclan ambos conceptos, las reediciones y formatos diferentes provocarán duplicados y consultas confusas.

**Recomendación:** mantener `Album` y `Release` separados desde el inicio, aunque el formulario permita crear ambos en un mismo flujo.

### Artistas y colaboraciones

Un álbum puede tener varios artistas y una pista puede incluir participantes diferentes de los artistas principales.

**Recomendación:** utilizar entidades intermedias con roles. No limitar el modelo a un único `artistId` en el álbum.

### Complejidad de las pistas

Una pista puede tener versiones, grabaciones, intérpretes y créditos diferentes.

**Recomendación:** en el MVP, una pista pertenece al álbum y contiene sus datos básicos. Introducir `Recording` y créditos detallados solo si el proyecto lo necesita.

### Catálogo frente a colección física

Catalogar música que interesa al usuario no es lo mismo que registrar los ejemplares que posee.

**Recomendación:** decidir si `OwnedRelease` forma parte del MVP. Si el foco es coleccionar vinilos y CD, tiene sentido incluirlo; si el foco es catalogar música en general, puede esperar.

### Metadatos externos

Las bases de datos musicales pueden contener datos incompletos, duplicados o discrepantes.

**Recomendación:** permitir siempre la edición manual y no hacer que la disponibilidad de MusicBrainz sea necesaria para crear un álbum.

---

## 13. Resultado esperado para el portfolio

Una versión terminada de Discograph debería permitir demostrar:

- Diseño de un dominio relacional con entidades relacionadas.
- Modelado de relaciones muchos a muchos y roles.
- Separación entre obras y ediciones.
- Desarrollo de una API REST con Spring Boot.
- Consultas, filtros y paginación con PostgreSQL.
- Formularios y componentes reutilizables en Angular.
- Pruebas unitarias y de integración.
- Gestión de migraciones con Flyway.
- Contenerización con Docker.
- Integración con un servicio externo, si se implementa MusicBrainz.

La fortaleza del proyecto estará en la coherencia del modelo de dominio y en una experiencia de catalogación cómoda. No necesita una arquitectura distribuida ni un gran número de funcionalidades para resultar sólido.

---

## 14. Definición recomendada del MVP

Para mantener el alcance controlado, la primera entrega debería incluir:

- Biblioteca personal de álbumes.
- Artistas con posibilidad de colaboración.
- Listado de pistas.
- Ediciones diferenciadas por formato, fecha y sello.
- Géneros.
- Colecciones personales.
- Búsqueda, filtros y paginación.
- Páginas de detalle.
- Pruebas de las operaciones y reglas principales.
- Docker Compose y documentación.

Dejaría la autenticación, MusicBrainz, el inventario físico avanzado y las estadísticas para después de tener ese flujo completo.

**Criterio de finalización:** el usuario puede introducir manualmente un álbum, asociar sus artistas, pistas, género y edición, encontrarlo mediante búsqueda y filtros, y organizarlo en una colección. Todo ello debe funcionar sin depender de servicios externos.

---

## 15. Desarrollo local

Instrucciones de instalación, arranque, pruebas y convenciones en
[`docs/development.md`](docs/development.md). El despliegue con Docker Compose
de producción está en [`docs/deployment.md`](docs/deployment.md).

---

## 16. Portfolio

### Descripción corta

> Discograph es un archivo musical personal para catalogar obras, ediciones,
> pistas y créditos. Está construido como un monolito modular con Spring Boot 4
> y Angular 22 sobre PostgreSQL. El modelo distingue entre álbum (obra) y
> `release` (edición concreta), admite varios artistas por álbum y pista con
> roles, y permite organizar géneros jerárquicos y colecciones ordenables.
> La API ofrece escrituras transaccionales del agregado de álbum, paginación,
> búsqueda y filtros combinados, con errores RFC 7807. La interfaz incluye
> formularios reactivos, estados de carga y error, y diseño responsive con
> menú móvil. El esquema se versiona con Flyway y el stack se despliega con
> Docker Compose.

**Stack:** Java 21 · Spring Boot 4.2 · Angular 22 · TypeScript 6 · PostgreSQL 17 · Flyway · Docker Compose · Vitest + Testcontainers.

### Qué demuestra

- Modelado relacional: relaciones N:M con roles, jerarquías y restricciones de unicidad.
- API REST con paginación, validación, lista blanca de ordenación y errores RFC 7807.
- Frontend standalone con signals, Reactive Forms y rutas lazy.
- Pruebas backend (59 tests con Testcontainers) y frontend (Vitest + build).
- Builds multi-stage en Docker y proxy inverso con nginx (SPA + `/api`).
- Seed reproducible y documentación de desarrollo y despliegue.

### Capturas

**Listado de artistas**

![Listado de artistas](docs/screenshots/01-artistas.png)

**Detalle de artista y discografía**

![Detalle de artista](docs/screenshots/02-artista-detalle.png)

**Álbumes con filtros combinados**

![Álbumes con filtros](docs/screenshots/03-albumes-filtros.png)

**Detalle de álbum: pistas, géneros y ediciones**

![Detalle de álbum](docs/screenshots/04-album-detalle.png)

**Géneros jerárquicos**

![Géneros](docs/screenshots/05-generos.png)

**Colección con álbumes ordenables**

![Colección](docs/screenshots/06-coleccion.png)

**Vista móvil**

![Vista móvil](docs/screenshots/07-movil.png)

Para levantar el stack y reproducir las capturas, ver
[`docs/deployment.md`](docs/deployment.md) y
[`docs/development.md`](docs/development.md).
